// Longest run of zeros surrounded by ones in the binary form of N.
// Trailing zeros don't count. Time O(log N).
function solution(N) {
  let n = N;
  while (n > 0 && (n & 1) === 0) n >>= 1; // drop trailing zeros
  let best = 0;
  let current = 0;
  while (n > 0) {
    if ((n & 1) === 1) {
      best = Math.max(best, current);
      current = 0;
    } else {
      current++;
    }
    n >>= 1;
  }
  return best;
}
