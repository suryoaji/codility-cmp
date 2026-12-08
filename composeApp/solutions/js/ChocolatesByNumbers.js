// Chocolates eaten walking a circle of N by M: N / gcd(N, M).
function solution(N, M) {
  const gcd = (a, b) => (b === 0 ? a : gcd(b, a % b));
  return N / gcd(N, M);
}
