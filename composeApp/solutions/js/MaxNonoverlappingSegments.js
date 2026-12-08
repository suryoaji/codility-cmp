// Max non-overlapping segments; input sorted by end, so take greedily.
function solution(A, B) {
  let count = 0;
  let lastEnd = -1;
  for (let i = 0; i < A.length; i++) {
    if (A[i] > lastEnd) {
      count++;
      lastEnd = B[i];
    }
  }
  return count;
}
