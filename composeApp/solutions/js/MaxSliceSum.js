// Max sum of a non-empty contiguous slice (Kadane).
function solution(A) {
  let current = A[0];
  let best = A[0];
  for (let i = 1; i < A.length; i++) {
    current = Math.max(A[i], current + A[i]);
    best = Math.max(best, current);
  }
  return best;
}
