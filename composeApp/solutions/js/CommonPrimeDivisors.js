// Pairs (A[i], B[i]) with identical prime divisor sets. Strip gcd factors
// from each number; both must reach 1.
function solution(A, B) {
  const gcd = (a, b) => (b === 0 ? a : gcd(b, a % b));
  const onlyPrimesOf = (x, g) => {
    while (x !== 1) {
      const d = gcd(x, g);
      if (d === 1) return false;
      x /= d;
    }
    return true;
  };
  let count = 0;
  for (let i = 0; i < A.length; i++) {
    const g = gcd(A[i], B[i]);
    if (onlyPrimesOf(A[i], g) && onlyPrimesOf(B[i], g)) count++;
  }
  return count;
}
