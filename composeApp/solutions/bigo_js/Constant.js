// O(1): Gauss's formula does the same single step for any n.
function sumToNFormula(n, ops) {
  ops.count++;
  return (n * (n + 1)) / 2;
}

// O(n): the same answer by adding 1..n one at a time.
function sumToNLoop(n, ops) {
  let sum = 0;
  for (let i = 1; i <= n; i++) {
    ops.count++;
    sum += i;
  }
  return sum;
}
