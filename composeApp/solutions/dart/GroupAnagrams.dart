/// Group anagrams by their sorted letters; groups sorted, ordered by first word.
String solution(String words) {
  final groups = <String, List<String>>{};
  for (final w in words.split(RegExp(r'[ ,]')).where((w) => w.trim().isNotEmpty)) {
    final key = (w.split('')..sort()).join();
    groups.putIfAbsent(key, () => []).add(w);
  }
  final sorted = groups.values.map((g) => [...g]..sort()).toList()
    ..sort((x, y) => x.first.compareTo(y.first));
  return '[${sorted.map((g) => '[${g.join(', ')}]').join(', ')}]';
}
