// Most ropes of length >= K by tying neighbours: greedy.
function solution(K, A) {
  let count = 0;
  let length = 0;
  for (const x of A) {
    length += x;
    if (length >= K) {
      count++;
      length = 0;
    }
  }
  return count;
}
