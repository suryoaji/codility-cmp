/// Minimal perimeter of an integer rectangle with area [n].
int solution(int n) {
  var best = -1;
  for (var i = 1; i * i <= n; i++) {
    if (n % i == 0) {
      final p = 2 * (i + n ~/ i);
      if (best < 0 || p < best) best = p;
    }
  }
  return best;
}
