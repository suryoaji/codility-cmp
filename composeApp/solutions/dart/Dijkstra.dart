/// Shortest distances from [source] (directed, weights >= 0), -1 if
/// unreachable. Dijkstra with a binary min-heap. Time O((n + e) log n).
List<int> solution(int n, List<int> edges, int source) {
  final adj = List.generate(n, (_) => <List<int>>[]);
  for (var e = 0; e + 2 < edges.length; e += 3) {
    adj[edges[e]].add([edges[e + 1], edges[e + 2]]);
  }
  const inf = 1 << 62;
  final dist = List<int>.filled(n, inf);
  final heap = MinHeap();
  dist[source] = 0;
  heap.push(0, source);
  while (heap.isNotEmpty) {
    final (d, u) = heap.pop();
    if (d > dist[u]) continue; // stale entry
    for (final e in adj[u]) {
      final nd = d + e[1];
      if (nd < dist[e[0]]) {
        dist[e[0]] = nd;
        heap.push(nd, e[0]);
      }
    }
  }
  return [for (final d in dist) d == inf ? -1 : d];
}

/// Binary min-heap of (key, value) records, ordered by key.
class MinHeap {
  final _items = <(int, int)>[];

  bool get isNotEmpty => _items.isNotEmpty;

  void push(int key, int value) {
    _items.add((key, value));
    var i = _items.length - 1;
    while (i > 0 && _items[(i - 1) ~/ 2].$1 > _items[i].$1) {
      _swap(i, (i - 1) ~/ 2);
      i = (i - 1) ~/ 2;
    }
  }

  (int, int) pop() {
    final top = _items.first;
    _swap(0, _items.length - 1);
    _items.removeLast();
    var i = 0;
    while (true) {
      final l = 2 * i + 1, r = l + 1;
      var smallest = i;
      if (l < _items.length && _items[l].$1 < _items[smallest].$1) smallest = l;
      if (r < _items.length && _items[r].$1 < _items[smallest].$1) smallest = r;
      if (smallest == i) return top;
      _swap(i, smallest);
      i = smallest;
    }
  }

  void _swap(int a, int b) {
    final t = _items[a];
    _items[a] = _items[b];
    _items[b] = t;
  }
}
