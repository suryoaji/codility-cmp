/// Semiprimes in each range p[k]..q[k] up to [n]: smallest-factor sieve,
/// then prefix counts.
List<int> solution(int n, List<int> p, List<int> q) {
  final smallest = List<int>.filled(n + 1, 0);
  for (var i = 2; i * i <= n; i++) {
    if (smallest[i] == 0) {
      for (var k = i * i; k <= n; k += i) {
        if (smallest[k] == 0) smallest[k] = i;
      }
    }
  }
  final prefix = List<int>.filled(n + 1, 0);
  for (var x = 1; x <= n; x++) {
    final f = smallest[x];
    final semi = f != 0 && smallest[x ~/ f] == 0;
    prefix[x] = prefix[x - 1] + (semi ? 1 : 0);
  }
  return [for (var i = 0; i < p.length; i++) prefix[q[i]] - prefix[p[i] - 1]];
}
