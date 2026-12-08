/// Longest run of zeros surrounded by ones in the binary form of [n].
/// Trailing zeros don't count. Time O(log n).
int solution(int n) {
  while (n > 0 && (n & 1) == 0) {
    n >>= 1; // drop trailing zeros
  }
  var best = 0, current = 0;
  while (n > 0) {
    if ((n & 1) == 1) {
      if (current > best) best = current;
      current = 0;
    } else {
      current++;
    }
    n >>= 1;
  }
  return best;
}
