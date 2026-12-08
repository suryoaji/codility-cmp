// Fewest nails, in order, to nail every plank, or -1. Binary search the
// count, checking with a prefix count of nailed positions.
function solution(A, B, C) {
  const maxPos = [...B, ...C].reduce((m, x) => Math.max(m, x), -Infinity);
  const allNailed = (nails) => {
    const prefix = new Array(maxPos + 2).fill(0);
    for (let j = 0; j < nails; j++) prefix[C[j]]++;
    for (let p = 1; p <= maxPos + 1; p++) prefix[p] += prefix[p - 1];
    return A.every((a, i) => prefix[B[i]] - prefix[a - 1] > 0);
  };
  if (!allNailed(C.length)) return -1;
  let lo = 1;
  let hi = C.length;
  while (lo < hi) {
    const mid = Math.floor((lo + hi) / 2);
    if (allNailed(mid)) hi = mid;
    else lo = mid + 1;
  }
  return lo;
}
