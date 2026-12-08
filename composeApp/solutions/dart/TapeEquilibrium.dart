/// Minimal |sum(left) - sum(right)| over split points 0 < P < N.
/// With a running left sum the difference is |2 * left - total|.
int solution(List<int> a) {
  final total = a.fold<int>(0, (s, x) => s + x);
  var left = 0;
  int? best;
  for (var p = 1; p < a.length; p++) {
    left += a[p - 1];
    final diff = (2 * left - total).abs();
    if (best == null || diff < best) best = diff;
  }
  return best!;
}
