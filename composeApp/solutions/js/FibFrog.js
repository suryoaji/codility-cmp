// Fewest Fibonacci-length jumps from -1 to N landing on leaves (BFS), or -1.
function solution(A) {
  const n = A.length;
  const fibs = [1, 2];
  while (fibs[fibs.length - 1] <= n + 1) fibs.push(fibs[fibs.length - 1] + fibs[fibs.length - 2]);
  // Index p + 1 for position p: -1 -> 0, far bank -> n + 1.
  const dist = new Array(n + 2).fill(-1);
  const queue = [0];
  dist[0] = 0;
  for (let head = 0; head < queue.length; head++) {
    const at = queue[head];
    for (const f of fibs) {
      const next = at + f;
      if (next > n + 1) break;
      if (next === n + 1) return dist[at] + 1;
      if (A[next - 1] === 1 && dist[next] === -1) {
        dist[next] = dist[at] + 1;
        queue.push(next);
      }
    }
  }
  return -1;
}
