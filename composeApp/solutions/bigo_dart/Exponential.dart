/// Counts basic steps. Big O describes how this count grows with n.
class Ops {
  int count = 0;
}

/// O(2ⁿ): every element is either in or out, so 2ⁿ subsets are tried.
int subsetSumCount(List<int> a, int target, Ops ops) {
  int go(int i, int sum) {
    if (i == a.length) {
      ops.count++;
      return sum == target ? 1 : 0;
    }
    return go(i + 1, sum + a[i]) + go(i + 1, sum);
  }

  return go(0, 0);
}

/// O(n · target): dynamic programming counts the same subsets without listing them.
int subsetSumCountDp(List<int> a, int target, Ops ops) {
  final ways = List<int>.filled(target + 1, 0);
  ways[0] = 1;
  for (final x in a) {
    for (var s = target; s >= x; s--) {
      ops.count++;
      ways[s] += ways[s - x];
    }
  }
  return ways[target];
}
