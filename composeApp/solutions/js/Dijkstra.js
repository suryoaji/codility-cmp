// Shortest distances from source (directed, weights >= 0), -1 if
// unreachable. Dijkstra with a binary min-heap. Time O((n + e) log n).
function solution(n, edges, source) {
  const adj = Array.from({ length: n }, () => []);
  for (let e = 0; e + 2 < edges.length; e += 3) adj[edges[e]].push([edges[e + 1], edges[e + 2]]);
  const dist = new Array(n).fill(Infinity);
  const heap = new MinHeap();
  dist[source] = 0;
  heap.push(0, source);
  while (heap.size > 0) {
    const [d, u] = heap.pop();
    if (d > dist[u]) continue; // stale entry
    for (const [v, w] of adj[u]) {
      if (d + w < dist[v]) {
        dist[v] = d + w;
        heap.push(dist[v], v);
      }
    }
  }
  return dist.map((d) => (d === Infinity ? -1 : d));
}

// Binary min-heap of [key, value] pairs, ordered by key.
class MinHeap {
  constructor() {
    this.items = [];
  }

  get size() {
    return this.items.length;
  }

  push(key, value) {
    const a = this.items;
    a.push([key, value]);
    let i = a.length - 1;
    while (i > 0 && a[(i - 1) >> 1][0] > a[i][0]) {
      [a[i], a[(i - 1) >> 1]] = [a[(i - 1) >> 1], a[i]];
      i = (i - 1) >> 1;
    }
  }

  pop() {
    const a = this.items;
    const top = a[0];
    const last = a.pop();
    if (a.length > 0) {
      a[0] = last;
      let i = 0;
      for (;;) {
        const l = 2 * i + 1;
        const r = l + 1;
        let smallest = i;
        if (l < a.length && a[l][0] < a[smallest][0]) smallest = l;
        if (r < a.length && a[r][0] < a[smallest][0]) smallest = r;
        if (smallest === i) break;
        [a[i], a[smallest]] = [a[smallest], a[i]];
        i = smallest;
      }
    }
    return top;
  }
}
