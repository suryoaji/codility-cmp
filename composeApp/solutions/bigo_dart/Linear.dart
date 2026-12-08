/// Counts basic steps. Big O describes how this count grows with n.
class Ops {
  int count = 0;
}

/// O(n): look at each element exactly once.
int maxValue(List<int> a, Ops ops) {
  var best = a[0];
  for (final x in a) {
    ops.count++;
    if (x > best) best = x;
  }
  return best;
}

/// 2n steps, still O(n): constant factors are dropped.
int minPlusMaxTwoPasses(List<int> a, Ops ops) {
  var min = a[0];
  for (final x in a) {
    ops.count++;
    if (x < min) min = x;
  }
  var max = a[0];
  for (final x in a) {
    ops.count++;
    if (x > max) max = x;
  }
  return min + max;
}
