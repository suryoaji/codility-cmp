/// Chocolates eaten walking a circle of [n] by [m]: n / gcd(n, m).
int solution(int n, int m) => n ~/ n.gcd(m);
