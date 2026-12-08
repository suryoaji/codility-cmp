/// Earliest second when every position 1..[x] has a leaf, or -1.
int solution(int x, List<int> a) {
  final covered = List<bool>.filled(x + 1, false);
  var remaining = x;
  for (var second = 0; second < a.length; second++) {
    final pos = a[second];
    if (pos >= 1 && pos <= x && !covered[pos]) {
      covered[pos] = true;
      if (--remaining == 0) return second;
    }
  }
  return -1;
}
