// O(log n): each comparison throws away half of what is left.
function binarySearch(a, target, ops) {
  let lo = 0;
  let hi = a.length - 1;
  while (lo <= hi) {
    ops.count++;
    const mid = Math.floor((lo + hi) / 2);
    if (a[mid] === target) return mid;
    if (a[mid] < target) lo = mid + 1;
    else hi = mid - 1;
  }
  return -1;
}

// O(n): checks elements one by one. Same answer, no use of sortedness.
function linearSearch(a, target, ops) {
  for (let i = 0; i < a.length; i++) {
    ops.count++;
    if (a[i] === target) return i;
  }
  return -1;
}
