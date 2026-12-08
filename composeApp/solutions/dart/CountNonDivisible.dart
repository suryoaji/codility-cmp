/// For each a[i], how many elements are not its divisors. Count values,
/// sum counts over divisor pairs, cache per distinct value.
List<int> solution(List<int> a) {
  final n = a.length;
  final max = a.reduce((x, y) => x > y ? x : y);
  final occurrences = List<int>.filled(max + 1, 0);
  for (final x in a) {
    occurrences[x]++;
  }
  final cache = <int, int>{};
  return [
    for (final v in a)
      n -
          cache.putIfAbsent(v, () {
            var count = 0;
            for (var d = 1; d * d <= v; d++) {
              if (v % d == 0) {
                count += occurrences[d];
                if (d * d != v) count += occurrences[v ~/ d];
              }
            }
            return count;
          })
  ];
}
