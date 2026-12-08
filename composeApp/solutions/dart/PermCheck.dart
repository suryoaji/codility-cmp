/// 1 if [a] is a permutation of 1..N, else 0.
int solution(List<int> a) {
  final n = a.length;
  final seen = List<bool>.filled(n + 1, false);
  for (final x in a) {
    if (x < 1 || x > n || seen[x]) return 0;
    seen[x] = true;
  }
  return 1;
}
