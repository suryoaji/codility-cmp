// Number of divisors of N: pairs (i, N / i) for i < sqrt(N), plus the root.
function solution(N) {
  let count = 0;
  let i = 1;
  while (i * i < N) {
    if (N % i === 0) count += 2;
    i++;
  }
  if (i * i === N) count++;
  return count;
}
