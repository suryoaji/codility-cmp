/// N counters: op X in 1..N increments counter X, op N+1 sets all to the max.
/// "Max counter" is applied lazily through a floor value. Time O(N + M).
List<int> solution(int n, List<int> a) {
  final counters = List<int>.filled(n, 0);
  var base = 0, max = 0;
  for (final op in a) {
    if (op >= 1 && op <= n) {
      final i = op - 1;
      if (counters[i] < base) counters[i] = base;
      counters[i]++;
      if (counters[i] > max) max = counters[i];
    } else if (op == n + 1) {
      base = max;
    }
  }
  for (var i = 0; i < n; i++) {
    if (counters[i] < base) counters[i] = base;
  }
  return counters;
}
