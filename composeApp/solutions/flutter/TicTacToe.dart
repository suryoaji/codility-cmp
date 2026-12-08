import 'package:flutter/material.dart';

const winLines = [
  [0, 1, 2], [3, 4, 5], [6, 7, 8],
  [0, 3, 6], [1, 4, 7], [2, 5, 8],
  [0, 4, 8], [2, 4, 6],
];

List<int>? winningLine(List<String> b) {
  for (final l in winLines) {
    if (b[l[0]].isNotEmpty && b[l[0]] == b[l[1]] && b[l[1]] == b[l[2]]) return l;
  }
  return null;
}

/// Two-player tic-tac-toe. Whose turn it is comes from the board (number
/// of marks), so it can't get out of sync. Filled cells and taps after the
/// game ends are ignored; the winning line is highlighted.
class TicTacToe extends StatefulWidget {
  const TicTacToe({super.key});

  @override
  State<TicTacToe> createState() => _TicTacToeState();
}

class _TicTacToeState extends State<TicTacToe> {
  final _board = List<String>.filled(9, '');

  @override
  Widget build(BuildContext context) {
    final line = winningLine(_board);
    final filled = _board.where((c) => c.isNotEmpty).length;
    final next = filled.isEven ? 'X' : 'O';
    final status = line != null ? '${_board[line[0]]} wins' : (filled == 9 ? 'Draw' : "$next's turn");
    return Column(mainAxisSize: MainAxisSize.min, children: [
      Text(status, key: const Key('ttt-status')),
      for (var row = 0; row < 3; row++)
        Row(mainAxisSize: MainAxisSize.min, children: [
          for (var col = 0; col < 3; col++)
            () {
              final i = row * 3 + col;
              return GestureDetector(
                key: Key('ttt-cell-$i'),
                onTap: _board[i].isEmpty && line == null ? () => setState(() => _board[i] = next) : null,
                child: Container(
                  width: 64,
                  height: 64,
                  alignment: Alignment.center,
                  decoration: BoxDecoration(
                    border: Border.all(),
                    color: line?.contains(i) == true ? Colors.green.withValues(alpha: 0.3) : null,
                  ),
                  child: Text(_board[i], style: const TextStyle(fontSize: 28)),
                ),
              );
            }(),
        ]),
      TextButton(
        key: const Key('ttt-reset'),
        onPressed: () => setState(() => _board.fillRange(0, 9, '')),
        child: const Text('New game'),
      ),
    ]);
  }
}
