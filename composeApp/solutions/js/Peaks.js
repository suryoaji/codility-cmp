// Most equal blocks that each contain a peak (0 if none), via prefix peak counts.
function solution(A) {
  const n = A.length;
  const prefix = new Array(n + 1).fill(0);
  for (let i = 0; i < n; i++) {
    const peak = i > 0 && i < n - 1 && A[i - 1] < A[i] && A[i] > A[i + 1];
    prefix[i + 1] = prefix[i] + (peak ? 1 : 0);
  }
  if (prefix[n] === 0) return 0;
  for (let size = 1; size <= n; size++) {
    if (n % size !== 0) continue;
    let ok = true;
    for (let start = 0; start < n && ok; start += size) {
      if (prefix[start + size] - prefix[start] === 0) ok = false;
    }
    if (ok) return n / size;
  }
  return 0;
}
