/// Fewest nails, in order, to nail every plank, or -1. Binary search the
/// count, checking with a prefix count of nailed positions.
int solution(List<int> a, List<int> b, List<int> c) {
  final maxPos = [...b, ...c].reduce((x, y) => x > y ? x : y);
  bool allNailed(int nails) {
    final prefix = List<int>.filled(maxPos + 2, 0);
    for (var j = 0; j < nails; j++) {
      prefix[c[j]]++;
    }
    for (var p = 1; p <= maxPos + 1; p++) {
      prefix[p] += prefix[p - 1];
    }
    for (var i = 0; i < a.length; i++) {
      if (prefix[b[i]] - prefix[a[i] - 1] == 0) return false;
    }
    return true;
  }

  if (!allNailed(c.length)) return -1;
  var lo = 1, hi = c.length;
  while (lo < hi) {
    final mid = (lo + hi) ~/ 2;
    if (allNailed(mid)) {
      hi = mid;
    } else {
      lo = mid + 1;
    }
  }
  return lo;
}
