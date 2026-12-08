// Smallest positive integer not in A. The answer lies in 1..N+1.
function solution(A) {
  const n = A.length;
  const seen = new Array(n + 2).fill(false);
  for (const x of A) {
    if (x >= 1 && x <= n + 1) seen[x] = true;
  }
  for (let i = 1; i <= n + 1; i++) {
    if (!seen[i]) return i;
  }
  return n + 1;
}
