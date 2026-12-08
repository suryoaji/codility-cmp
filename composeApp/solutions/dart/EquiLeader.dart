/// Count splits where both halves share the same leader.
int solution(List<int> a) {
  final n = a.length;
  var candidate = 0, votes = 0;
  for (final x in a) {
    if (votes == 0) candidate = x;
    votes += x == candidate ? 1 : -1;
  }
  final total = a.where((x) => x == candidate).length;
  if (total <= n ~/ 2) return 0;
  var left = 0, result = 0;
  for (var s = 0; s < n - 1; s++) {
    if (a[s] == candidate) left++;
    final leftSize = s + 1, rightSize = n - leftSize;
    if (left > leftSize ~/ 2 && total - left > rightSize ~/ 2) result++;
  }
  return result;
}
