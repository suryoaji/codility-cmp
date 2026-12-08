// Max flags K on peaks, pairwise >= K apart. Binary search K, greedy check.
function solution(A) {
  const peaks = [];
  for (let i = 1; i < A.length - 1; i++) {
    if (A[i - 1] < A[i] && A[i] > A[i + 1]) peaks.push(i);
  }
  if (peaks.length === 0) return 0;
  const canPlace = (k) => {
    let placed = 1;
    let last = peaks[0];
    for (const p of peaks) {
      if (p - last >= k) {
        placed++;
        last = p;
        if (placed >= k) return true;
      }
    }
    return placed >= k;
  };
  let lo = 1;
  let hi = peaks.length;
  while (lo < hi) {
    const mid = Math.floor((lo + hi + 1) / 2);
    if (canPlace(mid)) lo = mid;
    else hi = mid - 1;
  }
  return lo;
}
