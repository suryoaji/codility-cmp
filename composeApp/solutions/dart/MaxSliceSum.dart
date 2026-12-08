/// Max sum of a non-empty contiguous slice (Kadane).
int solution(List<int> a) {
  var current = a[0], best = a[0];
  for (var i = 1; i < a.length; i++) {
    current = current + a[i] > a[i] ? current + a[i] : a[i];
    if (current > best) best = current;
  }
  return best;
}
