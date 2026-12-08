/// Number of divisors of [n]: pairs (i, n / i) for i < sqrt(n), plus the root.
int solution(int n) {
  var count = 0, i = 1;
  while (i * i < n) {
    if (n % i == 0) count += 2;
    i++;
  }
  if (i * i == n) count++;
  return count;
}
