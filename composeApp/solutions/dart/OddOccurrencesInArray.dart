/// Every value is paired except one. x ^ x == 0, so XOR leaves the odd one out.
int solution(List<int> a) => a.fold(0, (acc, x) => acc ^ x);
