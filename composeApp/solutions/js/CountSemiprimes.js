// Semiprimes in each range P[k]..Q[k] up to N: smallest-factor sieve,
// then prefix counts.
function solution(N, P, Q) {
  const smallest = new Array(N + 1).fill(0);
  for (let i = 2; i * i <= N; i++) {
    if (smallest[i] === 0) {
      for (let k = i * i; k <= N; k += i) {
        if (smallest[k] === 0) smallest[k] = i;
      }
    }
  }
  const prefix = new Array(N + 1).fill(0);
  for (let x = 1; x <= N; x++) {
    const f = smallest[x];
    const semi = f !== 0 && smallest[x / f] === 0;
    prefix[x] = prefix[x - 1] + (semi ? 1 : 0);
  }
  return P.map((p, i) => prefix[Q[i]] - prefix[p - 1]);
}
