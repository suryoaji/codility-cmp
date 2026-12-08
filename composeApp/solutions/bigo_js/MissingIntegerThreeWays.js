// O(n log n): log n levels of halving, n steps of merging per level.
function mergeSort(a, ops) {
  if (a.length <= 1) return [...a];
  const mid = Math.floor(a.length / 2);
  const left = mergeSort(a.slice(0, mid), ops);
  const right = mergeSort(a.slice(mid), ops);
  const out = new Array(a.length);
  let i = 0;
  let j = 0;
  for (let k = 0; k < out.length; k++) {
    ops.count++;
    if (j >= right.length || (i < left.length && left[i] <= right[j])) out[k] = left[i++];
    else out[k] = right[j++];
  }
  return out;
}

// O(n²): for k = 1, 2, … scan the whole array looking for k.
function missingIntegerBrute(a, ops) {
  for (let k = 1; ; k++) {
    let found = false;
    for (const x of a) {
      ops.count++;
      if (x === k) {
        found = true;
        break;
      }
    }
    if (!found) return k;
  }
}

// O(n log n): sort, then one pass.
function missingIntegerSorted(a, ops) {
  const s = mergeSort(a, ops);
  let want = 1;
  for (const x of s) {
    ops.count++;
    if (x === want) want++;
    else if (x > want) break;
  }
  return want;
}

// O(n) time, O(n) memory: mark what is present in 1..n+1, then find the gap.
function missingIntegerTable(a, ops) {
  const seen = new Array(a.length + 2).fill(false);
  for (const x of a) {
    ops.count++;
    if (x >= 1 && x <= a.length + 1) seen[x] = true;
  }
  for (let k = 1; k <= a.length + 1; k++) {
    ops.count++;
    if (!seen[k]) return k;
  }
  return a.length + 1;
}
