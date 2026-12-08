/// Minimum blocks for a wall of heights [h], with a stack of open heights.
int solution(List<int> h) {
  final stack = <int>[];
  var blocks = 0;
  for (final height in h) {
    while (stack.isNotEmpty && stack.last > height) {
      stack.removeLast();
    }
    if (stack.isEmpty || stack.last < height) {
      stack.add(height);
      blocks++;
    }
  }
  return blocks;
}
