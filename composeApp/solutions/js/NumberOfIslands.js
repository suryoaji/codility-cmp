// Count islands of 1s (rows separated by spaces), 4-directional,
// flood fill with an explicit stack. Time O(rows · cols).
function solution(grid) {
  const rows = grid.split(/[ ,]/).filter((r) => r.trim());
  const seen = rows.map((r) => new Array(r.length).fill(false));
  const dirs = [[-1, 0], [1, 0], [0, -1], [0, 1]];
  let islands = 0;
  for (let r = 0; r < rows.length; r++) {
    for (let c = 0; c < rows[r].length; c++) {
      if (rows[r][c] !== '1' || seen[r][c]) continue;
      islands++;
      const stack = [[r, c]];
      seen[r][c] = true;
      while (stack.length) {
        const [y, x] = stack.pop();
        for (const [dy, dx] of dirs) {
          const ny = y + dy;
          const nx = x + dx;
          if (ny >= 0 && ny < rows.length && nx >= 0 && nx < rows[ny].length && rows[ny][nx] === '1' && !seen[ny][nx]) {
            seen[ny][nx] = true;
            stack.push([ny, nx]);
          }
        }
      }
    }
  }
  return islands;
}
