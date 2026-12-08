// Pairs P < Q with A[Q] < A[P] by merge sort; -1 above 1,000,000,000.
function solution(A) {
  const a = [...A];
  const buffer = new Array(a.length);
  const sort = (lo, hi) => {
    if (hi - lo < 2) return 0;
    const mid = Math.floor((lo + hi) / 2);
    let count = sort(lo, mid) + sort(mid, hi);
    let i = lo;
    let j = mid;
    let k = lo;
    while (i < mid || j < hi) {
      if (j >= hi || (i < mid && a[i] <= a[j])) {
        buffer[k++] = a[i++];
      } else {
        count += mid - i;
        buffer[k++] = a[j++];
      }
    }
    for (let p = lo; p < hi; p++) a[p] = buffer[p];
    return count;
  };
  const total = sort(0, a.length);
  return total > 1e9 ? -1 : total;
}
