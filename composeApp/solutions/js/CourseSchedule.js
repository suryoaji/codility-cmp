// Topological order (prerequisites first) with Kahn's algorithm, or []
// if there is a cycle. pairs = [course, prerequisite, ...].
function solution(n, pairs) {
  const next = Array.from({ length: n }, () => []);
  const indegree = new Array(n).fill(0);
  for (let p = 0; p + 1 < pairs.length; p += 2) {
    next[pairs[p + 1]].push(pairs[p]);
    indegree[pairs[p]]++;
  }
  const queue = [];
  for (let c = 0; c < n; c++) if (indegree[c] === 0) queue.push(c);
  const order = [];
  for (let head = 0; head < queue.length; head++) {
    const c = queue[head];
    order.push(c);
    for (const d of next[c]) if (--indegree[d] === 0) queue.push(d);
  }
  return order.length === n ? order : [];
}
