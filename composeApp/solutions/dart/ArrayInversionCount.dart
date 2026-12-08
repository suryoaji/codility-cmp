/// Pairs P < Q with a[Q] < a[P] by merge sort; -1 above 1,000,000,000.
int solution(List<int> a) {
  final arr = [...a];
  final buffer = List<int>.filled(arr.length, 0);
  int sort(int lo, int hi) {
    if (hi - lo < 2) return 0;
    final mid = (lo + hi) ~/ 2;
    var count = sort(lo, mid) + sort(mid, hi);
    var i = lo, j = mid, k = lo;
    while (i < mid || j < hi) {
      if (j >= hi || (i < mid && arr[i] <= arr[j])) {
        buffer[k++] = arr[i++];
      } else {
        count += mid - i;
        buffer[k++] = arr[j++];
      }
    }
    for (var p = lo; p < hi; p++) {
      arr[p] = buffer[p];
    }
    return count;
  }

  final total = sort(0, arr.length);
  return total > 1000000000 ? -1 : total;
}
