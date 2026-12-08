/// Indices [i, j] (i < j) with a[i] + a[j] == target, or [-1, -1].
/// One pass with a map from value to its first index. Time O(n).
List<int> solution(List<int> a, int target) {
  final firstIndex = <int, int>{};
  for (var j = 0; j < a.length; j++) {
    final i = firstIndex[target - a[j]];
    if (i != null) return [i, j];
    firstIndex.putIfAbsent(a[j], () => j);
  }
  return [-1, -1];
}
