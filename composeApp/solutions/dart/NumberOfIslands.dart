/// Count islands of 1s (rows separated by spaces), 4-directional,
/// flood fill with an explicit stack. Time O(rows · cols).
int solution(String grid) {
  final rows = grid.split(RegExp(r'[ ,]')).where((r) => r.trim().isNotEmpty).toList();
  final seen = [for (final r in rows) List<bool>.filled(r.length, false)];
  const dirs = [[-1, 0], [1, 0], [0, -1], [0, 1]];
  var islands = 0;
  for (var r = 0; r < rows.length; r++) {
    for (var c = 0; c < rows[r].length; c++) {
      if (rows[r][c] != '1' || seen[r][c]) continue;
      islands++;
      final stack = [[r, c]];
      seen[r][c] = true;
      while (stack.isNotEmpty) {
        final cell = stack.removeLast();
        for (final d in dirs) {
          final ny = cell[0] + d[0], nx = cell[1] + d[1];
          if (ny >= 0 && ny < rows.length && nx >= 0 && nx < rows[ny].length &&
              rows[ny][nx] == '1' && !seen[ny][nx]) {
            seen[ny][nx] = true;
            stack.add([ny, nx]);
          }
        }
      }
    }
  }
  return islands;
}
