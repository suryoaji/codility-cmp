/// Integers in a..b divisible by k.
int solution(int a, int b, int k) => b ~/ k - a ~/ k + (a % k == 0 ? 1 : 0);
