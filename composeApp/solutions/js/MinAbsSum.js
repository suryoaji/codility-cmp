// Signs minimising |sum|: bounded knapsack over sums up to total / 2,
// dp[s] = copies of the current value still free.
function solution(A) {
  const counts = new Array(101).fill(0);
  let total = 0;
  for (const x of A) {
    counts[Math.abs(x)]++;
    total += Math.abs(x);
  }
  const dp = new Array(Math.floor(total / 2) + 1).fill(-1);
  dp[0] = 0;
  for (let v = 1; v <= 100; v++) {
    if (counts[v] === 0) continue;
    for (let s = 0; s < dp.length; s++) {
      if (dp[s] >= 0) dp[s] = counts[v];
      else if (s >= v && dp[s - v] > 0) dp[s] = dp[s - v] - 1;
      else dp[s] = -1;
    }
  }
  let best = 0;
  for (let s = 0; s < dp.length; s++) if (dp[s] >= 0) best = s;
  return total - 2 * best;
}
