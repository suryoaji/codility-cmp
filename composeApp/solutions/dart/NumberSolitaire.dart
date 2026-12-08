/// Max score moving 1..6 squares per throw: dp[i] = a[i] + max(dp[i-6..i-1]).
int solution(List<int> a) {
  final dp = List<int>.filled(a.length, 0);
  dp[0] = a[0];
  for (var i = 1; i < a.length; i++) {
    int? best;
    for (var d = 1; d <= 6 && i - d >= 0; d++) {
      if (best == null || dp[i - d] > best) best = dp[i - d];
    }
    dp[i] = a[i] + best!;
  }
  return dp.last;
}
