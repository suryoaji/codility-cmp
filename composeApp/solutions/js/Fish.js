// Surviving fish. Stack keeps downstream fish (B = 1) still alive.
function solution(A, B) {
  const downstream = [];
  let survivorsUp = 0;
  for (let i = 0; i < A.length; i++) {
    if (B[i] === 1) {
      downstream.push(A[i]);
    } else {
      while (downstream.length && downstream[downstream.length - 1] < A[i]) downstream.pop();
      if (downstream.length === 0) survivorsUp++;
    }
  }
  return survivorsUp + downstream.length;
}
