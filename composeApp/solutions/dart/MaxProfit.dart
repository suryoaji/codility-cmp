/// Best profit from one buy then one later sell, or 0.
int solution(List<int> a) {
  var best = 0;
  int? cheapest;
  for (final price in a) {
    if (cheapest == null || price < cheapest) cheapest = price;
    if (price - cheapest > best) best = price - cheapest;
  }
  return best;
}
