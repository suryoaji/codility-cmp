import 'package:flutter/material.dart';

/// Pages through "Item 1".."Item [total]", [pageSize] per page. Prev is
/// disabled on the first page, Next on the last; label reads "Page x of y".
class Pagination extends StatefulWidget {
  const Pagination({super.key, this.total = 23, this.pageSize = 5});

  final int total;
  final int pageSize;

  @override
  State<Pagination> createState() => _PaginationState();
}

class _PaginationState extends State<Pagination> {
  int page = 1;

  @override
  Widget build(BuildContext context) {
    final pages = (widget.total + widget.pageSize - 1) ~/ widget.pageSize;
    final first = (page - 1) * widget.pageSize + 1;
    final last = (page * widget.pageSize).clamp(0, widget.total);
    return Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.start, children: [
      for (var n = first; n <= last; n++) Text('Item $n', key: Key('page-item-$n')),
      Row(mainAxisAlignment: MainAxisAlignment.spaceBetween, children: [
        OutlinedButton(
          key: const Key('page-prev'),
          onPressed: page > 1 ? () => setState(() => page--) : null,
          child: const Text('‹ Prev'),
        ),
        Text('Page $page of $pages', key: const Key('page-label')),
        OutlinedButton(
          key: const Key('page-next'),
          onPressed: page < pages ? () => setState(() => page++) : null,
          child: const Text('Next ›'),
        ),
      ]),
    ]);
  }
}
