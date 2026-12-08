// Start of the minimal-average slice. Only lengths 2 and 3 matter;
// averages compared as sums scaled to denominator 6.
function solution(A) {
  let best = Infinity;
  let bestIndex = 0;
  for (let i = 0; i < A.length - 1; i++) {
    const two = (A[i] + A[i + 1]) * 3;
    if (two < best) {
      best = two;
      bestIndex = i;
    }
    if (i + 2 < A.length) {
      const three = (A[i] + A[i + 1] + A[i + 2]) * 2;
      if (three < best) {
        best = three;
        bestIndex = i;
      }
    }
  }
  return bestIndex;
}
