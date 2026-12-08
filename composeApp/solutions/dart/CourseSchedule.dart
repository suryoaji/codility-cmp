/// Topological order (prerequisites first) with Kahn's algorithm, or []
/// if there is a cycle. pairs = [course, prerequisite, ...].
List<int> solution(int n, List<int> pairs) {
  final next = List.generate(n, (_) => <int>[]);
  final indegree = List<int>.filled(n, 0);
  for (var p = 0; p + 1 < pairs.length; p += 2) {
    next[pairs[p + 1]].add(pairs[p]);
    indegree[pairs[p]]++;
  }
  final queue = [for (var c = 0; c < n; c++) if (indegree[c] == 0) c];
  final order = <int>[];
  for (var head = 0; head < queue.length; head++) {
    final c = queue[head];
    order.add(c);
    for (final d in next[c]) {
      if (--indegree[d] == 0) queue.add(d);
    }
  }
  return order.length == n ? order : [];
}
