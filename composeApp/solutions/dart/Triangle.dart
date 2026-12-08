/// 1 if some triplet forms a triangle. Sorted, check neighbours only.
int solution(List<int> a) {
  final s = [...a]..sort();
  for (var i = 0; i + 2 < s.length; i++) {
    if (s[i] + s[i + 1] > s[i + 2]) return 1;
  }
  return 0;
}
