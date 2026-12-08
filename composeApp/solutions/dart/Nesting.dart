/// 1 if a string of ( and ) is properly nested; a depth counter is enough.
int solution(String s) {
  var depth = 0;
  for (final c in s.split('')) {
    if (c == '(') {
      depth++;
    } else if (--depth < 0) {
      return 0;
    }
  }
  return depth == 0 ? 1 : 0;
}
