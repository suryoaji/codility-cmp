import 'package:flutter/material.dart';

class Todo {
  Todo(this.id, this.text);

  final int id;
  final String text;
  bool done = false;
}

/// Todo list. Add trims the text and ignores blanks; items toggle done and can
/// be deleted. Footer shows "N left", "All done" or an empty state.
/// Item ids start at 1 and are never reused.
class TodoList extends StatefulWidget {
  const TodoList({super.key});

  @override
  State<TodoList> createState() => _TodoListState();
}

class _TodoListState extends State<TodoList> {
  final todos = <Todo>[];
  final input = TextEditingController();
  var nextId = 1;

  @override
  void dispose() {
    input.dispose();
    super.dispose();
  }

  void add() {
    final text = input.text.trim();
    if (text.isEmpty) return;
    setState(() {
      todos.add(Todo(nextId++, text));
      input.clear();
    });
  }

  @override
  Widget build(BuildContext context) {
    final left = todos.where((t) => !t.done).length;
    return Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.start, children: [
      Row(children: [
        Expanded(
          child: TextField(
            key: const Key('todo-input'),
            controller: input,
            decoration: const InputDecoration(hintText: 'What needs doing?'),
            onChanged: (_) => setState(() {}),
            onSubmitted: (_) => add(),
          ),
        ),
        const SizedBox(width: 8),
        FilledButton(
          key: const Key('todo-add'),
          onPressed: input.text.trim().isEmpty ? null : add,
          child: const Text('Add'),
        ),
      ]),
      if (todos.isEmpty) const Text('Nothing to do', key: Key('todo-empty')),
      for (final todo in todos)
        Row(key: Key('todo-item-${todo.id}'), children: [
          Checkbox(
            key: Key('todo-toggle-${todo.id}'),
            value: todo.done,
            onChanged: (v) => setState(() => todo.done = v ?? false),
          ),
          Expanded(
            child: Text(
              todo.text,
              style: TextStyle(decoration: todo.done ? TextDecoration.lineThrough : null),
            ),
          ),
          TextButton(
            key: Key('todo-delete-${todo.id}'),
            onPressed: () => setState(() => todos.remove(todo)),
            child: const Text('Delete'),
          ),
        ]),
      if (todos.isNotEmpty) Text(left == 0 ? 'All done' : '$left left', key: const Key('todo-remaining')),
    ]);
  }
}
