import 'package:flutter/material.dart';

class Page {
  const Page(this.items, this.hasMore);

  final List<String> items;
  final bool hasMore;
}

/// Given API (fake: 95 items, 500 ms latency, page index 2 fails once).
class FakePageApi {
  FakePageApi({this.total = 95, this.latency = const Duration(milliseconds: 500), Set<int> failOnce = const {2}})
      : _failing = {...failOnce};

  final int total;
  final Duration latency;
  final Set<int> _failing;
  final requested = <int>[];

  Future<Page> page(int index, int size) async {
    requested.add(index);
    await Future<void>.delayed(latency);
    if (_failing.remove(index)) throw Exception("Couldn't load page ${index + 1}");
    final from = index * size;
    final to = from + size < total ? from + size : total;
    return Page([for (var i = from; i < to; i++) 'Item ${i + 1}'], to < total);
  }
}

/// Infinite list: loads the next page within 5 rows of the end, guards
/// against duplicate requests, shows error + Retry, ends with "No more items".
class PaginatedList extends StatefulWidget {
  const PaginatedList({super.key, this.api, this.pageSize = 20});

  final FakePageApi? api;
  final int pageSize;

  @override
  State<PaginatedList> createState() => _PaginatedListState();
}

class _PaginatedListState extends State<PaginatedList> {
  late final api = widget.api ?? FakePageApi();
  final _items = <String>[];
  var _nextPage = 0;
  var _hasMore = true;
  var _loading = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _loadMore();
  }

  Future<void> _loadMore() async {
    if (_loading || !_hasMore) return;
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final page = await api.page(_nextPage, widget.pageSize);
      if (!mounted) return;
      setState(() {
        _items.addAll(page.items);
        _hasMore = page.hasMore;
        _nextPage++;
      });
    } catch (e) {
      if (mounted) setState(() => _error = e.toString().replaceFirst('Exception: ', ''));
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Column(mainAxisSize: MainAxisSize.min, children: [
      Text('${_items.length} items loaded', key: const Key('page-count')),
      SizedBox(
        height: 320,
        child: ListView.builder(
          key: const Key('page-list'),
          itemCount: _items.length + 1,
          itemBuilder: (context, i) {
            if (i >= _items.length - 5 && _error == null) {
              WidgetsBinding.instance.addPostFrameCallback((_) => _loadMore());
            }
            if (i < _items.length) {
              return ListTile(key: Key('page-row-${i + 1}'), title: Text(_items[i]));
            }
            if (_loading) return const Center(child: CircularProgressIndicator(key: Key('page-loading')));
            if (_error != null) {
              return Row(children: [
                Expanded(child: Text(_error!, key: const Key('page-error'))),
                TextButton(key: const Key('page-retry'), onPressed: _loadMore, child: const Text('Retry')),
              ]);
            }
            if (!_hasMore) return const Text('No more items', key: Key('page-end'));
            return const SizedBox.shrink();
          },
        ),
      ),
    ]);
  }
}
