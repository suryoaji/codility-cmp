// 1 if A is a permutation of 1..N, else 0.
function solution(A) {
  const n = A.length;
  const seen = new Array(n + 1).fill(false);
  for (const x of A) {
    if (x < 1 || x > n || seen[x]) return 0;
    seen[x] = true;
  }
  return 1;
}
