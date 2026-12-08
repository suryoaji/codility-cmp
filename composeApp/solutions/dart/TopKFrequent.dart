/// k most frequent values, most frequent first, ties by smaller value.
/// Count, bucket by frequency, walk buckets from the top.
List<int> solution(List<int> a, int k) {
  final count = <int, int>{};
  for (final x in a) {
    count[x] = (count[x] ?? 0) + 1;
  }
  final buckets = List.generate(a.length + 1, (_) => <int>[]);
  count.forEach((value, c) => buckets[c].add(value));
  final out = <int>[];
  for (var f = a.length; f >= 1; f--) {
    for (final value in buckets[f]..sort()) {
      if (out.length == k) return out;
      out.add(value);
    }
  }
  return out;
}
