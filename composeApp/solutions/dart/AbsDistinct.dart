/// Distinct absolute values in a sorted list, two pointers from both ends.
int solution(List<int> a) {
  var l = 0, r = a.length - 1, count = 0;
  while (l <= r) {
    final m = a[l].abs() > a[r].abs() ? a[l].abs() : a[r].abs();
    count++;
    while (l <= r && a[l].abs() == m) l++;
    while (l <= r && a[r].abs() == m) r--;
  }
  return count;
}
