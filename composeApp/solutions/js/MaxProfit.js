// Best profit from one buy then one later sell, or 0.
function solution(A) {
  let cheapest = Infinity;
  let best = 0;
  for (const price of A) {
    cheapest = Math.min(cheapest, price);
    best = Math.max(best, price - cheapest);
  }
  return best;
}
