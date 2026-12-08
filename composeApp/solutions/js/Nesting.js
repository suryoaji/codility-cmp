// 1 if a string of ( and ) is properly nested; a depth counter is enough.
function solution(S) {
  let depth = 0;
  for (const c of S) {
    if (c === '(') depth++;
    else if (--depth < 0) return 0;
  }
  return depth === 0 ? 1 : 0;
}
