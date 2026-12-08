// Distinct absolute values in a sorted array, two pointers from both ends.
function solution(A) {
  let l = 0;
  let r = A.length - 1;
  let count = 0;
  while (l <= r) {
    const m = Math.max(Math.abs(A[l]), Math.abs(A[r]));
    count++;
    while (l <= r && Math.abs(A[l]) === m) l++;
    while (l <= r && Math.abs(A[r]) === m) r--;
  }
  return count;
}
