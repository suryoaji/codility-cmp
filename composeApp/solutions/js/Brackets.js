// 1 if S is properly nested with (), [] and {}.
function solution(S) {
  const pairs = { ')': '(', ']': '[', '}': '{' };
  const stack = [];
  for (const c of S) {
    if (c === '(' || c === '[' || c === '{') {
      stack.push(c);
    } else if (c in pairs) {
      if (stack.pop() !== pairs[c]) return 0;
    }
  }
  return stack.length === 0 ? 1 : 0;
}
