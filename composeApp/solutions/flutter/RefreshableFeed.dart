import 'package:flutter/material.dart';

/// Given API (fake: 600 ms latency; scripted outcomes, then success).
class FakeFeedApi {
  FakeFeedApi({List<bool> outcomes = const [false], this.latency = const Duration(milliseconds: 600)})
      : _script = [...outcomes];

  final List<bool> _script;
  final Duration latency;
  int calls = 0;

  Future<List<String>> load() async {
    calls++;
    await Future<void>.delayed(latency);
    final ok = _script.isEmpty ? true : _script.removeAt(0);
    if (!ok) throw Exception('Server error (500)');
    return [for (var i = 1; i <= 5; i++) 'Post $i · version $calls'];
  }
}

/// One sealed state for the whole screen.
sealed class FeedState {
  const FeedState();
}

class FeedLoading extends FeedState {
  const FeedLoading();
}

class FeedFailed extends FeedState {
  const FeedFailed(this.message);

  final String message;
}

class FeedContent extends FeedState {
  const FeedContent(this.posts, {this.refreshing = false, this.refreshError});

  final List<String> posts;
  final bool refreshing;
  final String? refreshError;
}

/// Loading → content or error with Retry. Refresh keeps old posts visible;
/// a failed refresh keeps them and shows a small error.
class RefreshableFeed extends StatefulWidget {
  const RefreshableFeed({super.key, this.api});

  final FakeFeedApi? api;

  @override
  State<RefreshableFeed> createState() => _RefreshableFeedState();
}

class _RefreshableFeedState extends State<RefreshableFeed> {
  late final api = widget.api ?? FakeFeedApi();
  FeedState _state = const FeedLoading();

  @override
  void initState() {
    super.initState();
    _load(refresh: false);
  }

  Future<void> _load({required bool refresh}) async {
    final current = _state;
    setState(() {
      _state = refresh && current is FeedContent ? FeedContent(current.posts, refreshing: true) : const FeedLoading();
    });
    try {
      final posts = await api.load();
      if (mounted) setState(() => _state = FeedContent(posts));
    } catch (e) {
      final msg = e.toString().replaceFirst('Exception: ', '');
      if (!mounted) return;
      setState(() {
        _state = refresh && current is FeedContent
            ? FeedContent(current.posts, refreshError: "Couldn't refresh: $msg")
            : FeedFailed(msg);
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return switch (_state) {
      FeedLoading() => const Center(child: CircularProgressIndicator(key: Key('feed-loading'))),
      FeedFailed(:final message) => Column(mainAxisSize: MainAxisSize.min, children: [
          Text(message, key: const Key('feed-error')),
          FilledButton(key: const Key('feed-retry'), onPressed: () => _load(refresh: false), child: const Text('Retry')),
        ]),
      FeedContent(:final posts, :final refreshing, :final refreshError) => Column(mainAxisSize: MainAxisSize.min, children: [
          Row(children: [
            const Expanded(child: Text('Pull down to refresh')),
            if (refreshing)
              const SizedBox(width: 18, height: 18, child: CircularProgressIndicator(key: Key('feed-refreshing'))),
            OutlinedButton(
              key: const Key('feed-refresh'),
              onPressed: refreshing ? null : () => _load(refresh: true),
              child: const Text('Refresh'),
            ),
          ]),
          if (refreshError != null) Text(refreshError, key: const Key('feed-refresh-error')),
          SizedBox(
            height: 280,
            child: RefreshIndicator(
              onRefresh: () => _load(refresh: true),
              child: ListView(children: [
                for (final p in posts) ListTile(title: Text(p, key: const Key('feed-post'))),
              ]),
            ),
          ),
        ]),
    };
  }
}
