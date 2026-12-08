// A holds N distinct values from 1..N+1; return the missing one.
// Expected sum minus actual sum (safe: sums stay far below 2^53).
function solution(A) {
  const n = A.length;
  const expected = ((n + 1) * (n + 2)) / 2;
  return expected - A.reduce((s, x) => s + x, 0);
}
