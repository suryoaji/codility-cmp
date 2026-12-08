/// Intersecting disc pairs (touching counts), -1 above 10,000,000.
/// Sorted starts and ends; each new disc meets every disc still open.
int solution(List<int> a) {
  final n = a.length;
  final starts = [for (var i = 0; i < n; i++) i - a[i]]..sort();
  final ends = [for (var i = 0; i < n; i++) i + a[i]]..sort();
  var open = 0, pairs = 0, e = 0;
  for (final s in starts) {
    while (e < n && ends[e] < s) {
      open--;
      e++;
    }
    pairs += open;
    if (pairs > 10000000) return -1;
    open++;
  }
  return pairs;
}
