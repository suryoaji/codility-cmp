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

// O(n²) on random input: each element may shift past everything before it.
function insertionSort(a, ops) {
  const s = [...a];
  for (let i = 1; i < s.length; i++) {
    const x = s[i];
    let j = i - 1;
    ops.count++;
    while (j >= 0 && s[j] > x) {
      ops.count++;
      s[j + 1] = s[j];
      j--;
    }
    s[j + 1] = x;
  }
  return s;
}
