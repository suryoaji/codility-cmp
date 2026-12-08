/// Count triangular triplets: sorted, caterpillar over z for each (x, y).
int solution(List<int> a) {
  final s = [...a]..sort();
  final n = s.length;
  var count = 0;
  for (var x = 0; x < n; x++) {
    var z = x + 2;
    for (var y = x + 1; y < n; y++) {
      if (z < y + 1) z = y + 1;
      while (z < n && s[x] + s[y] > s[z]) z++;
      count += z - y - 1;
    }
  }
  return count;
}
