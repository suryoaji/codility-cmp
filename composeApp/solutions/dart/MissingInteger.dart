/// Smallest positive integer not in [a]. The answer lies in 1..N+1.
int solution(List<int> a) {
  final n = a.length;
  final seen = List<bool>.filled(n + 2, false);
  for (final x in a) {
    if (x >= 1 && x <= n + 1) seen[x] = true;
  }
  for (var i = 1; i <= n + 1; i++) {
    if (!seen[i]) return i;
  }
  return n + 1;
}
