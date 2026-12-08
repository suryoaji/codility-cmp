/// Ways up a[i] rungs (steps 1 or 2) is Fib(a[i] + 1); return it mod 2^b[i].
List<int> solution(List<int> a, List<int> b) {
  final limit = a.reduce((x, y) => x > y ? x : y) + 2;
  const mask30 = (1 << 30) - 1;
  final fib = List<int>.filled(limit + 1, 0);
  fib[1] = 1;
  for (var i = 2; i <= limit; i++) {
    fib[i] = (fib[i - 1] + fib[i - 2]) & mask30;
  }
  return [for (var i = 0; i < a.length; i++) fib[a[i] + 1] & ((1 << b[i]) - 1)];
}
