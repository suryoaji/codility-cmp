// Slices with all-distinct values (caterpillar), capped at 1,000,000,000.
function solution(M, A) {
  const seen = new Array(M + 1).fill(false);
  let left = 0;
  let total = 0;
  for (let right = 0; right < A.length; right++) {
    while (seen[A[right]]) {
      seen[A[left]] = false;
      left++;
    }
    seen[A[right]] = true;
    total += right - left + 1;
    if (total > 1e9) return 1e9;
  }
  return total;
}
