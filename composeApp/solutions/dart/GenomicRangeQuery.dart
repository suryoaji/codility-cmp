/// Minimal impact (A=1, C=2, G=3, T=4) in s[p[i]..q[i]] per query,
/// using prefix counts per nucleotide. Time O(N + M).
List<int> solution(String s, List<int> p, List<int> q) {
  final n = s.length;
  final prefix = List.generate(3, (_) => List<int>.filled(n + 1, 0));
  for (var i = 0; i < n; i++) {
    for (var k = 0; k < 3; k++) {
      prefix[k][i + 1] = prefix[k][i];
    }
    final k = 'ACG'.indexOf(s[i]);
    if (k >= 0) prefix[k][i + 1]++;
  }
  return List.generate(p.length, (i) {
    for (var k = 0; k < 3; k++) {
      if (prefix[k][q[i] + 1] - prefix[k][p[i]] > 0) return k + 1;
    }
    return 4;
  });
}
