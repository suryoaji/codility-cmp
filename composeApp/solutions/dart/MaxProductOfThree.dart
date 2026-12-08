/// Max triplet product: three largest, or two smallest times the largest.
int solution(List<int> a) {
  final s = [...a]..sort();
  final n = s.length;
  final top = s[n - 1] * s[n - 2] * s[n - 3];
  final mixed = s[0] * s[1] * s[n - 1];
  return top > mixed ? top : mixed;
}
