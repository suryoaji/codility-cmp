import 'dart:async';

import 'package:flutter/material.dart';

/// Given API (fake: 400 ms latency, can fail once).
class FakeSearchApi {
  FakeSearchApi({this.latency = const Duration(milliseconds: 400)});

  final Duration latency;
  final queries = <String>[];
  bool failNext = false;

  static const countries = [
    'Argentina', 'Australia', 'Austria', 'Belgium', 'Brazil', 'Canada', 'Chile', 'China', 'Denmark', 'Egypt',
    'Finland', 'France', 'Germany', 'India', 'Indonesia', 'Ireland', 'Italy', 'Japan', 'Kenya', 'Malaysia',
    'Mexico', 'Netherlands', 'Norway', 'Peru', 'Philippines', 'Portugal', 'Singapore', 'Spain', 'Sweden', 'Thailand',
  ];

  Future<List<String>> search(String query) async {
    queries.add(query);
    await Future<void>.delayed(latency);
    if (failNext) {
      failNext = false;
      throw Exception('Network error');
    }
    return countries.where((c) => c.toLowerCase().contains(query.toLowerCase())).toList();
  }
}

/// Search-as-you-type: 300 ms debounce, 2+ characters, loading / results /
/// empty / error + retry. Every request carries a generation number; a
/// response from an older generation is dropped, so stale results never win.
class DebouncedSearch extends StatefulWidget {
  const DebouncedSearch({super.key, this.api, this.debounce = const Duration(milliseconds: 300)});

  final FakeSearchApi? api;
  final Duration debounce;

  @override
  State<DebouncedSearch> createState() => _DebouncedSearchState();
}

class _DebouncedSearchState extends State<DebouncedSearch> {
  late final api = widget.api ?? FakeSearchApi();
  Timer? _debounce;
  int _generation = 0;
  String _query = '';
  bool _loading = false;
  List<String>? _results;
  String? _error;

  void _onChanged(String text) {
    _query = text.trim();
    _debounce?.cancel();
    _generation++; // invalidates any request in flight
    setState(() {
      _loading = false;
      _results = null;
      _error = null;
    });
    if (_query.length < 2) return;
    _debounce = Timer(widget.debounce, _search);
  }

  Future<void> _search() async {
    final generation = _generation;
    setState(() => _loading = true);
    try {
      final items = await api.search(_query);
      if (generation != _generation || !mounted) return; // stale
      setState(() {
        _loading = false;
        _results = items;
      });
    } catch (e) {
      if (generation != _generation || !mounted) return;
      setState(() {
        _loading = false;
        _error = e.toString().replaceFirst('Exception: ', '');
      });
    }
  }

  @override
  void dispose() {
    _debounce?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.start, children: [
      TextField(
        key: const Key('dsearch-input'),
        decoration: const InputDecoration(labelText: 'Search countries'),
        onChanged: _onChanged,
      ),
      if (_query.length < 2) const Text('Type at least 2 letters', key: Key('dsearch-hint')),
      if (_loading) const SizedBox(width: 24, height: 24, child: CircularProgressIndicator(key: Key('dsearch-loading'))),
      if (_results != null && _results!.isEmpty) Text('No matches for “$_query”', key: const Key('dsearch-empty')),
      // Same key on every row: wrap each so the keyed Texts aren't siblings.
      for (final r in _results ?? const <String>[]) Padding(padding: EdgeInsets.zero, child: Text(r, key: const Key('dsearch-result'))),
      if (_error != null)
        Row(children: [
          Expanded(child: Text(_error!, key: const Key('dsearch-error'))),
          TextButton(
            key: const Key('dsearch-retry'),
            onPressed: () {
              _generation++;
              _search();
            },
            child: const Text('Retry'),
          ),
        ]),
    ]);
  }
}
