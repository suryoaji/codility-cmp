// Max score moving 1..6 squares per throw: dp[i] = A[i] + max(dp[i-6..i-1]).
function solution(A) {
  const dp = new Array(A.length).fill(0);
  dp[0] = A[0];
  for (let i = 1; i < A.length; i++) {
    let best = -Infinity;
    for (let d = 1; d <= 6 && i - d >= 0; d++) best = Math.max(best, dp[i - d]);
    dp[i] = A[i] + best;
  }
  return dp[A.length - 1];
}
