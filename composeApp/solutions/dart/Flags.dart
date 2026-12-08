/// Max flags K on peaks, pairwise >= K apart. Binary search K, greedy check.
int solution(List<int> a) {
  final peaks = [
    for (var i = 1; i < a.length - 1; i++)
      if (a[i - 1] < a[i] && a[i] > a[i + 1]) i
  ];
  if (peaks.isEmpty) return 0;
  bool canPlace(int k) {
    var placed = 1, last = peaks[0];
    for (final p in peaks) {
      if (p - last >= k) {
        placed++;
        last = p;
        if (placed >= k) return true;
      }
    }
    return placed >= k;
  }

  var lo = 1, hi = peaks.length;
  while (lo < hi) {
    final mid = (lo + hi + 1) ~/ 2;
    if (canPlace(mid)) {
      lo = mid;
    } else {
      hi = mid - 1;
    }
  }
  return lo;
}
