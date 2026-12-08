// Minimal |sum(left) - sum(right)| over split points 0 < P < N.
function solution(A) {
  const total = A.reduce((s, x) => s + x, 0);
  let left = 0;
  let best = Infinity;
  for (let p = 1; p < A.length; p++) {
    left += A[p - 1];
    best = Math.min(best, Math.abs(2 * left - total));
  }
  return best;
}
