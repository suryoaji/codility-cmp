/// Signs minimising |sum|: bounded knapsack over sums up to total / 2,
/// dp[s] = copies of the current value still free.
int solution(List<int> a) {
  final counts = List<int>.filled(101, 0);
  var total = 0;
  for (final x in a) {
    counts[x.abs()]++;
    total += x.abs();
  }
  final dp = List<int>.filled(total ~/ 2 + 1, -1);
  dp[0] = 0;
  for (var v = 1; v <= 100; v++) {
    if (counts[v] == 0) continue;
    for (var s = 0; s < dp.length; s++) {
      if (dp[s] >= 0) {
        dp[s] = counts[v];
      } else if (s >= v && dp[s - v] > 0) {
        dp[s] = dp[s - v] - 1;
      } else {
        dp[s] = -1;
      }
    }
  }
  var best = 0;
  for (var s = 0; s < dp.length; s++) {
    if (dp[s] >= 0) best = s;
  }
  return total - 2 * best;
}
