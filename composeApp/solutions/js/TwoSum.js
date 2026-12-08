// Indices [i, j] (i < j) with A[i] + A[j] === target, or [-1, -1].
// One pass with a Map from value to its first index. Time O(n).
function solution(A, target) {
  const firstIndex = new Map();
  for (let j = 0; j < A.length; j++) {
    const i = firstIndex.get(target - A[j]);
    if (i !== undefined) return [i, j];
    if (!firstIndex.has(A[j])) firstIndex.set(A[j], j);
  }
  return [-1, -1];
}
