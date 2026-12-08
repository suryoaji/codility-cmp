/// Merge overlapping (or touching) intervals; sort by start, then sweep.
String solution(List<int> starts, List<int> ends) {
  final order = List.generate(starts.length, (i) => i)
    ..sort((x, y) => starts[x] != starts[y] ? starts[x] - starts[y] : ends[x] - ends[y]);
  final merged = <List<int>>[];
  for (final i in order) {
    if (merged.isNotEmpty && starts[i] <= merged.last[1]) {
      if (ends[i] > merged.last[1]) merged.last[1] = ends[i];
    } else {
      merged.add([starts[i], ends[i]]);
    }
  }
  return '[${merged.map((m) => '[${m[0]}, ${m[1]}]').join(', ')}]';
}
