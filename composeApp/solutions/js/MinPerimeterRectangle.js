// Minimal perimeter of an integer rectangle with area N.
function solution(N) {
  let best = Infinity;
  for (let i = 1; i * i <= N; i++) {
    if (N % i === 0) best = Math.min(best, 2 * (i + N / i));
  }
  return best;
}
