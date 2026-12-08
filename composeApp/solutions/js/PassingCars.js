// Count (P < Q) pairs with A[P] = 0 (east) and A[Q] = 1 (west); -1 above 1e9.
function solution(A) {
  let east = 0;
  let pairs = 0;
  for (const car of A) {
    if (car === 0) {
      east++;
    } else {
      pairs += east;
      if (pairs > 1e9) return -1;
    }
  }
  return pairs;
}
