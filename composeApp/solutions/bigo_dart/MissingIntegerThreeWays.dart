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

/// O(n²): for k = 1, 2, … scan the whole array looking for k.
int missingIntegerBrute(List<int> a, Ops ops) {
  for (var k = 1;; k++) {
    var found = false;
    for (final x in a) {
      ops.count++;
      if (x == k) {
        found = true;
        break;
      }
    }
    if (!found) return k;
  }
}

/// O(n log n): sort, then one pass.
int missingIntegerSorted(List<int> a, Ops ops) {
  final s = mergeSort(a, ops);
  var want = 1;
  for (final x in s) {
    ops.count++;
    if (x == want) {
      want++;
    } else if (x > want) {
      break;
    }
  }
  return want;
}

/// O(n) time, O(n) memory: mark what is present in 1..n+1, then find the gap.
int missingIntegerTable(List<int> a, Ops ops) {
  final seen = List<bool>.filled(a.length + 2, false);
  for (final x in a) {
    ops.count++;
    if (x >= 1 && x <= a.length + 1) seen[x] = true;
  }
  for (var k = 1; k <= a.length + 1; k++) {
    ops.count++;
    if (!seen[k]) return k;
  }
  return a.length + 1;
}
