/// Split [a] into [k] blocks minimising the largest sum: binary search the
/// answer, greedy-check the block count.
int solution(int k, int m, List<int> a) {
  bool fits(int limit) {
    var blocks = 1, current = 0;
    for (final x in a) {
      if (current + x > limit) {
        blocks++;
        current = 0;
      }
      current += x;
    }
    return blocks <= k;
  }

  var lo = a.isEmpty ? 0 : a.reduce((x, y) => x > y ? x : y);
  var hi = a.fold<int>(0, (s, x) => s + x);
  while (lo < hi) {
    final mid = (lo + hi) ~/ 2;
    if (fits(mid)) {
      hi = mid;
    } else {
      lo = mid + 1;
    }
  }
  return lo;
}
