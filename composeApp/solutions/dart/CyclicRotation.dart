/// Rotate [a] to the right [k] times: result[j] = a[(j - k) mod n].
List<int> solution(List<int> a, int k) {
  final n = a.length;
  if (n == 0) return a;
  final shift = k % n;
  return List.generate(n, (j) => a[(j - shift + n) % n]);
}
