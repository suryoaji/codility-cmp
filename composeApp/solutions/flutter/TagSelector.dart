import 'package:flutter/material.dart';

const tagOptions = ['Kotlin', 'Dart', 'Swift', 'JavaScript', 'Rust', 'Go'];

/// Pick up to [max] tags. Tapping toggles a tag; once [max] are chosen the
/// rest are disabled. Shows "n/max selected" and a Clear action.
class TagSelector extends StatefulWidget {
  const TagSelector({super.key, this.options = tagOptions, this.max = 3});

  final List<String> options;
  final int max;

  @override
  State<TagSelector> createState() => _TagSelectorState();
}

class _TagSelectorState extends State<TagSelector> {
  final chosen = <String>[];

  @override
  Widget build(BuildContext context) {
    return Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.start, children: [
      Wrap(spacing: 8, children: [
        for (final tag in widget.options)
          FilterChip(
            key: Key('tag-$tag'),
            label: Text(tag),
            selected: chosen.contains(tag),
            onSelected: chosen.contains(tag) || chosen.length < widget.max
                ? (on) => setState(() => on ? chosen.add(tag) : chosen.remove(tag))
                : null,
          ),
      ]),
      Row(children: [
        Expanded(child: Text('${chosen.length}/${widget.max} selected', key: const Key('tag-count'))),
        TextButton(
          key: const Key('tag-clear'),
          onPressed: chosen.isEmpty ? null : () => setState(chosen.clear),
          child: const Text('Clear'),
        ),
      ]),
    ]);
  }
}
