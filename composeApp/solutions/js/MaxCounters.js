// N counters: op X in 1..N increments counter X, op N+1 sets all to the max.
// "Max counter" is applied lazily through a floor value. Time O(N + M).
function solution(N, A) {
  const counters = new Array(N).fill(0);
  let base = 0;
  let max = 0;
  for (const op of A) {
    if (op >= 1 && op <= N) {
      const i = op - 1;
      if (counters[i] < base) counters[i] = base;
      counters[i]++;
      if (counters[i] > max) max = counters[i];
    } else if (op === N + 1) {
      base = max;
    }
  }
  return counters.map((c) => Math.max(c, base));
}
