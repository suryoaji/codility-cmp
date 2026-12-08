import 'package:flutter/material.dart';

const accordionSections = [
  ('Shipping', 'Orders ship within 2 business days. Tracking is emailed once the parcel leaves.'),
  ('Returns', 'Return unused items within 30 days for a full refund.'),
  ('Warranty', 'Hardware is covered for 12 months against manufacturing defects.'),
];

/// Accordion where at most one section is open. Tapping a closed header opens
/// it (closing any other); tapping the open header closes it.
class Accordion extends StatefulWidget {
  const Accordion({super.key, this.sections = accordionSections});

  final List<(String, String)> sections;

  @override
  State<Accordion> createState() => _AccordionState();
}

class _AccordionState extends State<Accordion> {
  int? openIndex;

  @override
  Widget build(BuildContext context) {
    return Column(mainAxisSize: MainAxisSize.min, children: [
      for (var i = 0; i < widget.sections.length; i++) ...[
        ListTile(
          key: Key('accordion-header-$i'),
          title: Text(widget.sections[i].$1),
          trailing: Icon(openIndex == i ? Icons.remove : Icons.add),
          onTap: () => setState(() => openIndex = openIndex == i ? null : i),
        ),
        AnimatedSize(
          duration: const Duration(milliseconds: 200),
          child: openIndex == i
              ? Padding(
                  padding: const EdgeInsets.fromLTRB(16, 0, 16, 12),
                  child: Text(widget.sections[i].$2, key: Key('accordion-body-$i')),
                )
              : const SizedBox(width: double.infinity),
        ),
        if (i < widget.sections.length - 1) const Divider(height: 1),
      ],
    ]);
  }
}
