// Merge overlapping (or touching) intervals; sort by start, then sweep.
function solution(starts, ends) {
  const order = starts.map((_, i) => i).sort((x, y) => starts[x] - starts[y] || ends[x] - ends[y]);
  const merged = [];
  for (const i of order) {
    const last = merged[merged.length - 1];
    if (last && starts[i] <= last[1]) last[1] = Math.max(last[1], ends[i]);
    else merged.push([starts[i], ends[i]]);
  }
  return `[${merged.map((m) => `[${m[0]}, ${m[1]}]`).join(', ')}]`;
}
