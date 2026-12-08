/// Minimal |a[P] + a[Q]| with P <= Q: sort, move two pointers toward zero.
int solution(List<int> a) {
  final s = [...a]..sort();
  var l = 0, r = s.length - 1;
  int? best;
  while (l <= r) {
    final sum = s[l] + s[r];
    if (best == null || sum.abs() < best) best = sum.abs();
    if (sum > 0) {
      r--;
    } else if (sum < 0) {
      l++;
    } else {
      return 0;
    }
  }
  return best!;
}
