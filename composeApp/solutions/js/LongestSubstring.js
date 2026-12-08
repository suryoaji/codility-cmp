// Longest substring without repeating characters: sliding window with
// each character's last index. Time O(n).
function solution(S) {
  const last = new Map();
  let left = 0;
  let best = 0;
  for (let right = 0; right < S.length; right++) {
    const prev = last.get(S[right]);
    if (prev !== undefined && prev >= left) left = prev + 1;
    last.set(S[right], right);
    best = Math.max(best, right - left + 1);
  }
  return best;
}
