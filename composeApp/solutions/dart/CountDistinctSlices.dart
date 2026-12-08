/// Slices with all-distinct values (caterpillar), capped at 1,000,000,000.
int solution(int m, List<int> a) {
  final seen = List<bool>.filled(m + 1, false);
  var left = 0, total = 0;
  for (var right = 0; right < a.length; right++) {
    while (seen[a[right]]) {
      seen[a[left]] = false;
      left++;
    }
    seen[a[right]] = true;
    total += right - left + 1;
    if (total > 1000000000) return 1000000000;
  }
  return total;
}
