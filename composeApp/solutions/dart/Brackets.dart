/// 1 if [s] is properly nested with (), [] and {}.
int solution(String s) {
  const pairs = {')': '(', ']': '[', '}': '{'};
  final stack = <String>[];
  for (final c in s.split('')) {
    if ('([{'.contains(c)) {
      stack.add(c);
    } else if (pairs.containsKey(c)) {
      if (stack.isEmpty || stack.removeLast() != pairs[c]) return 0;
    }
  }
  return stack.isEmpty ? 1 : 0;
}
