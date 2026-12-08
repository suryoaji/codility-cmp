import 'package:flutter/material.dart';

/// Undo/redo with two stacks of snapshots. Each edit pushes the previous
/// text onto undo and clears redo. Undo/redo put the cursor at the end.
class UndoRedoEditor extends StatefulWidget {
  const UndoRedoEditor({super.key});

  @override
  State<UndoRedoEditor> createState() => _UndoRedoEditorState();
}

class _UndoRedoEditorState extends State<UndoRedoEditor> {
  final _controller = TextEditingController();
  final _undo = <String>[];
  final _redo = <String>[];
  String _last = '';

  void _onChanged(String text) {
    if (text == _last) return;
    setState(() {
      _undo.add(_last);
      _redo.clear();
      _last = text;
    });
  }

  void _show(String text) {
    _last = text;
    _controller.value = TextEditingValue(text: text, selection: TextSelection.collapsed(offset: text.length));
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Column(mainAxisSize: MainAxisSize.min, children: [
      TextField(key: const Key('ur-input'), controller: _controller, onChanged: _onChanged,
          decoration: const InputDecoration(labelText: 'Notes')),
      Row(children: [
        OutlinedButton(
          key: const Key('ur-undo'),
          onPressed: _undo.isEmpty
              ? null
              : () => setState(() {
                    _redo.add(_last);
                    _show(_undo.removeLast());
                  }),
          child: const Text('Undo'),
        ),
        OutlinedButton(
          key: const Key('ur-redo'),
          onPressed: _redo.isEmpty
              ? null
              : () => setState(() {
                    _undo.add(_last);
                    _show(_redo.removeLast());
                  }),
          child: const Text('Redo'),
        ),
      ]),
      Text('Undo ${_undo.length} · Redo ${_redo.length}', key: const Key('ur-count')),
    ]);
  }
}
