// 1 if some triplet forms a triangle. Sorted, check neighbours only.
function solution(A) {
  const s = [...A].sort((x, y) => x - y);
  for (let i = 0; i + 2 < s.length; i++) {
    if (s[i] + s[i + 1] > s[i + 2]) return 1;
  }
  return 0;
}
