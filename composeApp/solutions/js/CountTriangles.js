// Count triangular triplets: sorted, caterpillar over z for each (x, y).
function solution(A) {
  const s = [...A].sort((x, y) => x - y);
  const n = s.length;
  let count = 0;
  for (let x = 0; x < n; x++) {
    let z = x + 2;
    for (let y = x + 1; y < n; y++) {
      if (z < y + 1) z = y + 1;
      while (z < n && s[x] + s[y] > s[z]) z++;
      count += z - y - 1;
    }
  }
  return count;
}
