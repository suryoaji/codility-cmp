// Intersecting disc pairs (touching counts), -1 above 10,000,000.
function solution(A) {
  const n = A.length;
  const starts = A.map((r, i) => i - r).sort((x, y) => x - y);
  const ends = A.map((r, i) => i + r).sort((x, y) => x - y);
  let open = 0;
  let pairs = 0;
  let e = 0;
  for (const s of starts) {
    while (e < n && ends[e] < s) {
      open--;
      e++;
    }
    pairs += open;
    if (pairs > 1e7) return -1;
    open++;
  }
  return pairs;
}
