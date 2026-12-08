// Rotate A to the right K times: result[j] = A[(j - K) mod N].
function solution(A, K) {
  const n = A.length;
  if (n === 0) return A;
  const k = K % n;
  return A.map((_, j) => A[(j - k + n) % n]);
}
