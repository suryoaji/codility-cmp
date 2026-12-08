// Max triplet product: three largest, or two smallest times the largest.
function solution(A) {
  const s = [...A].sort((x, y) => x - y);
  const n = s.length;
  return Math.max(s[n - 1] * s[n - 2] * s[n - 3], s[0] * s[1] * s[n - 1]);
}
