/// Max non-overlapping segments; input sorted by end, so take greedily.
int solution(List<int> a, List<int> b) {
  var count = 0, lastEnd = -1;
  for (var i = 0; i < a.length; i++) {
    if (a[i] > lastEnd) {
      count++;
      lastEnd = b[i];
    }
  }
  return count;
}
