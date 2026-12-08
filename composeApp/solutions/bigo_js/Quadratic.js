// O(n²): compares every pair, n(n-1)/2 steps.
function countEqualPairsNaive(a, ops) {
  let count = 0;
  for (let i = 0; i < a.length; i++) {
    for (let j = i + 1; j < a.length; j++) {
      ops.count++;
      if (a[i] === a[j]) count++;
    }
  }
  return count;
}

// O(n): a Map remembers how often each value was seen. O(n) extra memory.
function countEqualPairsHash(a, ops) {
  const seen = new Map();
  let count = 0;
  for (const x of a) {
    ops.count++;
    const k = seen.get(x) ?? 0;
    count += k;
    seen.set(x, k + 1);
  }
  return count;
}
