// For each A[i], how many elements are not its divisors. Count values,
// sum counts over divisor pairs, cache per distinct value.
function solution(A) {
  const n = A.length;
  const occurrences = new Array(A.reduce((m, x) => Math.max(m, x), -Infinity) + 1).fill(0);
  for (const x of A) occurrences[x]++;
  const cache = new Map();
  return A.map((v) => {
    if (!cache.has(v)) {
      let count = 0;
      for (let d = 1; d * d <= v; d++) {
        if (v % d === 0) {
          count += occurrences[d];
          if (d * d !== v) count += occurrences[v / d];
        }
      }
      cache.set(v, count);
    }
    return n - cache.get(v);
  });
}
