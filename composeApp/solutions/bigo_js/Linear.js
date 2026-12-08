// O(n): look at each element exactly once.
function maxValue(a, ops) {
  let best = a[0];
  for (const x of a) {
    ops.count++;
    if (x > best) best = x;
  }
  return best;
}

// 2n steps, still O(n): constant factors are dropped.
function minPlusMaxTwoPasses(a, ops) {
  let min = a[0];
  for (const x of a) {
    ops.count++;
    if (x < min) min = x;
  }
  let max = a[0];
  for (const x of a) {
    ops.count++;
    if (x > max) max = x;
  }
  return min + max;
}
