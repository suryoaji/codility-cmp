import 'package:flutter/material.dart';

const tabPanels = [
  ('Overview', 'A quick summary of the product.'),
  ('Specs', 'Weight 1.2 kg · Battery 18 h · 14" display.'),
  ('Reviews', '4.6 average from 312 reviews.'),
];

/// Tab bar with one panel per tab. The first tab starts selected; tapping a
/// tab selects it and shows only its panel.
class Tabs extends StatefulWidget {
  const Tabs({super.key, this.panels = tabPanels});

  final List<(String, String)> panels;

  @override
  State<Tabs> createState() => _TabsState();
}

class _TabsState extends State<Tabs> {
  int selected = 0;

  @override
  Widget build(BuildContext context) {
    return DefaultTabController(
      length: widget.panels.length,
      child: Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.start, children: [
        TabBar(
          onTap: (i) => setState(() => selected = i),
          tabs: [
            for (var i = 0; i < widget.panels.length; i++) Tab(key: Key('tab-$i'), text: widget.panels[i].$1),
          ],
        ),
        Padding(
          padding: const EdgeInsets.only(top: 16),
          child: Text(widget.panels[selected].$2, key: const Key('tab-content')),
        ),
      ]),
    );
  }
}
