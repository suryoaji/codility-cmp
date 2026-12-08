// Group anagrams by their sorted letters; groups sorted, ordered by first word.
function solution(words) {
  const groups = new Map();
  for (const w of words.split(/[ ,]/).filter((x) => x.trim())) {
    const key = [...w].sort().join('');
    if (!groups.has(key)) groups.set(key, []);
    groups.get(key).push(w);
  }
  const sorted = [...groups.values()]
    .map((g) => [...g].sort())
    .sort((x, y) => (x[0] < y[0] ? -1 : x[0] > y[0] ? 1 : 0));
  return `[${sorted.map((g) => `[${g.join(', ')}]`).join(', ')}]`;
}
