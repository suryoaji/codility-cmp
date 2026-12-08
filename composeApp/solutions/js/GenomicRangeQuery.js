// Minimal impact (A=1, C=2, G=3, T=4) in S[P[i]..Q[i]] per query,
// using prefix counts per nucleotide. Time O(N + M).
function solution(S, P, Q) {
  const n = S.length;
  const prefix = [0, 1, 2].map(() => new Array(n + 1).fill(0));
  for (let i = 0; i < n; i++) {
    for (let k = 0; k < 3; k++) prefix[k][i + 1] = prefix[k][i];
    const k = 'ACG'.indexOf(S[i]);
    if (k >= 0) prefix[k][i + 1]++;
  }
  return P.map((from, i) => {
    for (let k = 0; k < 3; k++) {
      if (prefix[k][Q[i] + 1] - prefix[k][from] > 0) return k + 1;
    }
    return 4;
  });
}
