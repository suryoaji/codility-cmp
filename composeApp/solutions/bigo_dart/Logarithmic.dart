/// Counts basic steps. Big O describes how this count grows with n.
class Ops {
  int count = 0;
}

/// O(log n): each comparison throws away half of what is left.
int binarySearch(List<int> a, int target, Ops ops) {
  var lo = 0, hi = a.length - 1;
  while (lo <= hi) {
    ops.count++;
    final mid = (lo + hi) ~/ 2;
    if (a[mid] == target) return mid;
    if (a[mid] < target) {
      lo = mid + 1;
    } else {
      hi = mid - 1;
    }
  }
  return -1;
}

/// O(n): checks elements one by one. Same answer, no use of sortedness.
int linearSearch(List<int> a, int target, Ops ops) {
  for (var i = 0; i < a.length; i++) {
    ops.count++;
    if (a[i] == target) return i;
  }
  return -1;
}
