/// Minimal jumps of size [d] from [x] to at least [y]: ceil((y - x) / d).
int solution(int x, int y, int d) => (y - x + d - 1) ~/ d;
