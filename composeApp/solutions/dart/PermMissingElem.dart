/// [a] holds N distinct values from 1..N+1; return the missing one.
/// Expected sum minus actual sum (Dart ints are 64-bit). Time O(N).
int solution(List<int> a) {
  final n = a.length;
  final expected = (n + 1) * (n + 2) ~/ 2;
  return expected - a.fold<int>(0, (s, x) => s + x);
}
