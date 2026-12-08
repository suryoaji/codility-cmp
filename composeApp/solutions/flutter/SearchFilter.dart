import 'package:flutter/material.dart';

const fruits = [
  'Apple', 'Apricot', 'Banana', 'Blackberry', 'Blueberry', 'Cherry',
  'Grape', 'Mango', 'Orange', 'Papaya', 'Pineapple', 'Strawberry',
];

/// Case-insensitive substring filter on the trimmed query.
List<String> filterItems(List<String> items, String query) {
  final q = query.trim().toLowerCase();
  return q.isEmpty ? items : items.where((i) => i.toLowerCase().contains(q)).toList();
}

/// Live search over a fixed list. Matches are case-insensitive on the trimmed
/// query, the matched part is bold, a counter shows "N results", and an empty
/// state names the query.
class SearchFilter extends StatefulWidget {
  const SearchFilter({super.key, this.items = fruits});

  final List<String> items;

  @override
  State<SearchFilter> createState() => _SearchFilterState();
}

class _SearchFilterState extends State<SearchFilter> {
  String query = '';

  @override
  Widget build(BuildContext context) {
    final results = filterItems(widget.items, query);
    final q = query.trim();
    return Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.start, children: [
      TextField(
        key: const Key('search-input'),
        decoration: const InputDecoration(labelText: 'Search fruit'),
        onChanged: (v) => setState(() => query = v),
      ),
      Text(results.length == 1 ? '1 result' : '${results.length} results', key: const Key('search-count')),
      if (results.isEmpty) Text('No results for “$q”', key: const Key('search-empty')),
      // Each row's key sits on a non-sibling Text, so the same key can repeat.
      for (final item in results)
        Padding(
          padding: const EdgeInsets.symmetric(vertical: 2),
          child: Text.rich(_highlight(item, q), key: const Key('search-result')),
        ),
    ]);
  }

  TextSpan _highlight(String item, String q) {
    final start = q.isEmpty ? -1 : item.toLowerCase().indexOf(q.toLowerCase());
    if (start < 0) return TextSpan(text: item);
    return TextSpan(children: [
      TextSpan(text: item.substring(0, start)),
      TextSpan(text: item.substring(start, start + q.length), style: const TextStyle(fontWeight: FontWeight.bold)),
      TextSpan(text: item.substring(start + q.length)),
    ]);
  }
}
