// Split A into K blocks minimising the largest sum: binary search the
// answer, greedy-check the block count.
function solution(K, M, A) {
  const fits = (limit) => {
    let blocks = 1;
    let current = 0;
    for (const x of A) {
      if (current + x > limit) {
        blocks++;
        current = 0;
      }
      current += x;
    }
    return blocks <= K;
  };
  let lo = A.length ? A.reduce((m, x) => Math.max(m, x), -Infinity) : 0;
  let hi = A.reduce((s, x) => s + x, 0);
  while (lo < hi) {
    const mid = Math.floor((lo + hi) / 2);
    if (fits(mid)) hi = mid;
    else lo = mid + 1;
  }
  return lo;
}
