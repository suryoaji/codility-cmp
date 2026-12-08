/// Most ropes of length >= [k] by tying neighbours: greedy.
int solution(int k, List<int> a) {
  var count = 0, length = 0;
  for (final x in a) {
    length += x;
    if (length >= k) {
      count++;
      length = 0;
    }
  }
  return count;
}
