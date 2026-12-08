// Count splits where both halves share the same leader.
function solution(A) {
  const n = A.length;
  let candidate = 0;
  let votes = 0;
  for (const x of A) {
    if (votes === 0) candidate = x;
    votes += x === candidate ? 1 : -1;
  }
  const total = A.filter((x) => x === candidate).length;
  if (total <= Math.floor(n / 2)) return 0;
  let left = 0;
  let result = 0;
  for (let s = 0; s < n - 1; s++) {
    if (A[s] === candidate) left++;
    const leftSize = s + 1;
    const rightSize = n - leftSize;
    if (left > Math.floor(leftSize / 2) && total - left > Math.floor(rightSize / 2)) result++;
  }
  return result;
}
