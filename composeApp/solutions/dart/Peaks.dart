/// Most equal blocks that each contain a peak (0 if none), via prefix peak counts.
int solution(List<int> a) {
  final n = a.length;
  final prefix = List<int>.filled(n + 1, 0);
  for (var i = 0; i < n; i++) {
    final peak = i > 0 && i < n - 1 && a[i - 1] < a[i] && a[i] > a[i + 1];
    prefix[i + 1] = prefix[i] + (peak ? 1 : 0);
  }
  if (prefix[n] == 0) return 0;
  for (var size = 1; size <= n; size++) {
    if (n % size != 0) continue;
    var ok = true;
    for (var start = 0; start < n && ok; start += size) {
      if (prefix[start + size] - prefix[start] == 0) ok = false;
    }
    if (ok) return n ~/ size;
  }
  return 0;
}
