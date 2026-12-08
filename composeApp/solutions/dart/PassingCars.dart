/// Count (P < Q) pairs with a[P] = 0 (east) and a[Q] = 1 (west); -1 above 1e9.
int solution(List<int> a) {
  var east = 0, pairs = 0;
  for (final car in a) {
    if (car == 0) {
      east++;
    } else {
      pairs += east;
      if (pairs > 1000000000) return -1;
    }
  }
  return pairs;
}
