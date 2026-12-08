/// Counts basic steps. Big O describes how this count grows with n.
class Ops {
  int count = 0;
}

/// O(n log n): log n levels of halving, n steps of merging per level.
List<int> mergeSort(List<int> a, Ops ops) {
  if (a.length <= 1) return [...a];
  final mid = a.length ~/ 2;
  final left = mergeSort(a.sublist(0, mid), ops);
  final right = mergeSort(a.sublist(mid), ops);
  final out = List<int>.filled(a.length, 0);
  var i = 0, j = 0;
  for (var k = 0; k < out.length; k++) {
    ops.count++;
    if (j >= right.length || (i < left.length && left[i] <= right[j])) {
      out[k] = left[i++];
    } else {
      out[k] = right[j++];
    }
  }
  return out;
}

/// O(n²) on random input: each element may shift past everything before it.
List<int> insertionSort(List<int> a, Ops ops) {
  final s = [...a];
  for (var i = 1; i < s.length; i++) {
    final x = s[i];
    var j = i - 1;
    ops.count++;
    while (j >= 0 && s[j] > x) {
      ops.count++;
      s[j + 1] = s[j];
      j--;
    }
    s[j + 1] = x;
  }
  return s;
}
