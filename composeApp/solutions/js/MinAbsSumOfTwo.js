// Minimal |A[P] + A[Q]| with P <= Q: sort, move two pointers toward zero.
function solution(A) {
  const s = [...A].sort((x, y) => x - y);
  let l = 0;
  let r = s.length - 1;
  let best = Infinity;
  while (l <= r) {
    const sum = s[l] + s[r];
    best = Math.min(best, Math.abs(sum));
    if (sum > 0) r--;
    else if (sum < 0) l++;
    else return 0;
  }
  return best;
}
