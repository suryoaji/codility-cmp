// Index of a value occurring in more than half of A (first index), or -1.
// Boyer-Moore vote, then a counting pass to confirm.
function solution(A) {
  let candidate = 0;
  let votes = 0;
  for (const x of A) {
    if (votes === 0) candidate = x;
    votes += x === candidate ? 1 : -1;
  }
  const count = A.filter((x) => x === candidate).length;
  return count > Math.floor(A.length / 2) ? A.indexOf(candidate) : -1;
}
