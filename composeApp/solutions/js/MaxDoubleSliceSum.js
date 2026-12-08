// Best A[X+1..Y-1] + A[Y+1..Z-1]: best slice ending left of Y plus best
// starting right of Y (both may be empty).
function solution(A) {
  const n = A.length;
  const left = new Array(n).fill(0);
  const right = new Array(n).fill(0);
  for (let i = 1; i < n - 1; i++) left[i] = Math.max(0, left[i - 1] + A[i]);
  for (let i = n - 2; i >= 1; i--) right[i] = Math.max(0, right[i + 1] + A[i]);
  let best = 0;
  for (let y = 1; y < n - 1; y++) best = Math.max(best, left[y - 1] + right[y + 1]);
  return best;
}
