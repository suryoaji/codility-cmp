/// Number of distinct values: sort, count value changes. Time O(N log N).
int solution(List<int> a) {
  if (a.isEmpty) return 0;
  final s = [...a]..sort();
  var count = 1;
  for (var i = 1; i < s.length; i++) {
    if (s[i] != s[i - 1]) count++;
  }
  return count;
}
