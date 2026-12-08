/// Pairs (a[i], b[i]) with identical prime divisor sets. Strip gcd factors
/// from each number; both must reach 1.
int solution(List<int> a, List<int> b) {
  bool onlyPrimesOf(int x, int g) {
    while (x != 1) {
      final d = x.gcd(g);
      if (d == 1) return false;
      x ~/= d;
    }
    return true;
  }

  var count = 0;
  for (var i = 0; i < a.length; i++) {
    final g = a[i].gcd(b[i]);
    if (onlyPrimesOf(a[i], g) && onlyPrimesOf(b[i], g)) count++;
  }
  return count;
}
