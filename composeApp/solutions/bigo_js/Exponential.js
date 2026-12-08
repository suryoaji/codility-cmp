// O(2ⁿ): every element is either in or out, so 2ⁿ subsets are tried.
function subsetSumCount(a, target, ops) {
  const go = (i, sum) => {
    if (i === a.length) {
      ops.count++;
      return sum === target ? 1 : 0;
    }
    return go(i + 1, sum + a[i]) + go(i + 1, sum);
  };
  return go(0, 0);
}

// O(n · target): dynamic programming counts the same subsets without listing them.
function subsetSumCountDp(a, target, ops) {
  const ways = new Array(target + 1).fill(0);
  ways[0] = 1;
  for (const x of a) {
    for (let s = target; s >= x; s--) {
      ops.count++;
      ways[s] += ways[s - x];
    }
  }
  return ways[target];
}
