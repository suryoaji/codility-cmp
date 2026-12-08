// Every value is paired except one; XOR cancels the pairs.
function solution(A) {
  return A.reduce((acc, x) => acc ^ x, 0);
}
