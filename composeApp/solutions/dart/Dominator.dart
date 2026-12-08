/// Index of a value occurring in more than half of [a] (first such index), or -1.
/// Boyer-Moore vote, then a counting pass to confirm.
int solution(List<int> a) {
  var candidate = 0, votes = 0;
  for (final x in a) {
    if (votes == 0) candidate = x;
    votes += x == candidate ? 1 : -1;
  }
  final count = a.where((x) => x == candidate).length;
  return count > a.length ~/ 2 ? a.indexOf(candidate) : -1;
}
