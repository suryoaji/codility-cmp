/// Surviving fish. Stack keeps downstream fish (b = 1) still alive.
int solution(List<int> a, List<int> b) {
  final downstream = <int>[];
  var survivorsUp = 0;
  for (var i = 0; i < a.length; i++) {
    if (b[i] == 1) {
      downstream.add(a[i]);
    } else {
      while (downstream.isNotEmpty && downstream.last < a[i]) {
        downstream.removeLast();
      }
      if (downstream.isEmpty) survivorsUp++;
    }
  }
  return survivorsUp + downstream.length;
}
