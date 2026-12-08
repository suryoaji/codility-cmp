/// Fewest Fibonacci-length jumps from -1 to N landing on leaves (BFS), or -1.
int solution(List<int> a) {
  final n = a.length;
  final fibs = [1, 2];
  while (fibs.last <= n + 1) {
    fibs.add(fibs[fibs.length - 1] + fibs[fibs.length - 2]);
  }
  // Index p + 1 for position p: -1 -> 0, far bank -> n + 1.
  final dist = List<int>.filled(n + 2, -1);
  final queue = <int>[0];
  dist[0] = 0;
  for (var head = 0; head < queue.length; head++) {
    final at = queue[head];
    for (final f in fibs) {
      final next = at + f;
      if (next > n + 1) break;
      if (next == n + 1) return dist[at] + 1;
      if (a[next - 1] == 1 && dist[next] == -1) {
        dist[next] = dist[at] + 1;
        queue.add(next);
      }
    }
  }
  return -1;
}
