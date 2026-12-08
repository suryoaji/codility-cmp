/// Best A[X+1..Y-1] + A[Y+1..Z-1]: best slice ending left of Y plus best
/// starting right of Y (both may be empty).
int solution(List<int> a) {
  final n = a.length;
  final left = List<int>.filled(n, 0), right = List<int>.filled(n, 0);
  for (var i = 1; i < n - 1; i++) {
    left[i] = left[i - 1] + a[i] > 0 ? left[i - 1] + a[i] : 0;
  }
  for (var i = n - 2; i >= 1; i--) {
    right[i] = right[i + 1] + a[i] > 0 ? right[i + 1] + a[i] : 0;
  }
  var best = 0;
  for (var y = 1; y < n - 1; y++) {
    final sum = left[y - 1] + right[y + 1];
    if (sum > best) best = sum;
  }
  return best;
}
