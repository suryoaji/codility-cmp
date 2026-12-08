/// Sliding-window log: allow a request at t if fewer than [limit] allowed
/// requests are in (t - window, t]. Returns 1/0 per timestamp.
List<int> solution(int limit, int window, List<int> timestamps) {
  final allowed = <int>[];
  var head = 0; // allowed[head..] is the live window
  return [
    for (final t in timestamps)
      () {
        while (head < allowed.length && allowed[head] <= t - window) {
          head++;
        }
        if (allowed.length - head < limit) {
          allowed.add(t);
          return 1;
        }
        return 0;
      }()
  ];
}
