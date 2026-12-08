// ops is { count: 0 }: one bump per basic step.
// Big O describes how ops.count grows with n.

// O(n): one step per element. Double the input, double the steps.
function sumAll(a, ops) {
  let sum = 0;
  for (const x of a) {
    ops.count++;
    sum += x;
  }
  return sum;
}

// O(n²): one step per pair (i, j). Double the input, four times the steps.
function sumAllPairs(a, ops) {
  let sum = 0;
  for (const x of a) {
    for (const y of a) {
      ops.count++;
      sum += x * y;
    }
  }
  return sum;
}
