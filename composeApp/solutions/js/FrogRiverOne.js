// Earliest second when every position 1..X has a leaf, or -1.
function solution(X, A) {
  const covered = new Array(X + 1).fill(false);
  let remaining = X;
  for (let second = 0; second < A.length; second++) {
    const pos = A[second];
    if (pos >= 1 && pos <= X && !covered[pos]) {
      covered[pos] = true;
      if (--remaining === 0) return second;
    }
  }
  return -1;
}
