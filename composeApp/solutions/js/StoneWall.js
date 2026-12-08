// Minimum blocks for a wall of heights H, with a stack of open heights.
function solution(H) {
  const stack = [];
  let blocks = 0;
  for (const h of H) {
    while (stack.length && stack[stack.length - 1] > h) stack.pop();
    if (stack.length === 0 || stack[stack.length - 1] < h) {
      stack.push(h);
      blocks++;
    }
  }
  return blocks;
}
