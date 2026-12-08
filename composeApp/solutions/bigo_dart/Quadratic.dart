/// Counts basic steps. Big O describes how this count grows with n.
class Ops {
  int count = 0;
}

/// O(n²): compares every pair, n(n-1)/2 steps.
int countEqualPairsNaive(List<int> a, Ops ops) {
  var count = 0;
  for (var i = 0; i < a.length; i++) {
    for (var j = i + 1; j < a.length; j++) {
      ops.count++;
      if (a[i] == a[j]) count++;
    }
  }
  return count;
}

/// O(n): a hash map remembers how often each value was seen. O(n) extra memory.
int countEqualPairsHash(List<int> a, Ops ops) {
  final seen = <int, int>{};
  var count = 0;
  for (final x in a) {
    ops.count++;
    final k = seen[x] ?? 0;
    count += k;
    seen[x] = k + 1;
  }
  return count;
}
