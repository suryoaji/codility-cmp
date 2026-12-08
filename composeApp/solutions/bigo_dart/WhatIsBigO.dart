/// Counts basic steps. Big O describes how this count grows with n.
class Ops {
  int count = 0;
}

/// O(n): one step per element. Double the input, double the steps.
int sumAll(List<int> a, Ops ops) {
  var sum = 0;
  for (final x in a) {
    ops.count++;
    sum += x;
  }
  return sum;
}

/// O(n²): one step per pair (i, j). Double the input, four times the steps.
int sumAllPairs(List<int> a, Ops ops) {
  var sum = 0;
  for (final x in a) {
    for (final y in a) {
      ops.count++;
      sum += x * y;
    }
  }
  return sum;
}
