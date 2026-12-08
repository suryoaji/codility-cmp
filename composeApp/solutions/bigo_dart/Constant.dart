/// Counts basic steps. Big O describes how this count grows with n.
class Ops {
  int count = 0;
}

/// O(1): Gauss's formula does the same single step for any n.
int sumToNFormula(int n, Ops ops) {
  ops.count++;
  return n * (n + 1) ~/ 2;
}

/// O(n): the same answer by adding 1..n one at a time.
int sumToNLoop(int n, Ops ops) {
  var sum = 0;
  for (var i = 1; i <= n; i++) {
    ops.count++;
    sum += i;
  }
  return sum;
}
