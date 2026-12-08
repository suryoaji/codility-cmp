/// Longest substring without repeating characters: sliding window with
/// each character's last index. Time O(n).
int solution(String s) {
  final last = <String, int>{};
  var left = 0, best = 0;
  for (var right = 0; right < s.length; right++) {
    final prev = last[s[right]];
    if (prev != null && prev >= left) left = prev + 1;
    last[s[right]] = right;
    if (right - left + 1 > best) best = right - left + 1;
  }
  return best;
}
