// Ways up A[i] rungs (steps 1 or 2) is Fib(A[i] + 1); return it mod 2^B[i].
function solution(A, B) {
  const limit = A.reduce((m, x) => Math.max(m, x), -Infinity) + 2;
  const mask30 = (1 << 30) - 1;
  const fib = new Array(limit + 1).fill(0);
  fib[1] = 1;
  for (let i = 2; i <= limit; i++) fib[i] = (fib[i - 1] + fib[i - 2]) & mask30;
  return A.map((a, i) => fib[a + 1] & ((1 << B[i]) - 1));
}
