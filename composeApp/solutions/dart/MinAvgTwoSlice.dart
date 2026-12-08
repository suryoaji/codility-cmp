/// Start of the minimal-average slice. Only lengths 2 and 3 matter;
/// averages compared as sums scaled to denominator 6.
int solution(List<int> a) {
  int? best;
  var bestIndex = 0;
  for (var i = 0; i < a.length - 1; i++) {
    final two = (a[i] + a[i + 1]) * 3;
    if (best == null || two < best) {
      best = two;
      bestIndex = i;
    }
    if (i + 2 < a.length) {
      final three = (a[i] + a[i + 1] + a[i + 2]) * 2;
      if (three < best) {
        best = three;
        bestIndex = i;
      }
    }
  }
  return bestIndex;
}
