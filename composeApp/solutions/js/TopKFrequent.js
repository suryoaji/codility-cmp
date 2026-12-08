// k most frequent values, most frequent first, ties by smaller value.
// Count, bucket by frequency, walk buckets from the top.
function solution(A, k) {
  const count = new Map();
  for (const x of A) count.set(x, (count.get(x) ?? 0) + 1);
  const buckets = Array.from({ length: A.length + 1 }, () => []);
  for (const [value, c] of count) buckets[c].push(value);
  const out = [];
  for (let f = A.length; f >= 1; f--) {
    for (const value of buckets[f].sort((x, y) => x - y)) {
      if (out.length === k) return out;
      out.push(value);
    }
  }
  return out;
}
