/// LRU cache with O(1) get/put. Dart's default Map is a LinkedHashMap that
/// keeps insertion order, so "remove + re-insert" moves a key to the most
/// recent end and the first key is always the least recently used.
class LRUCache {
  LRUCache(this.capacity);

  final int capacity;
  final _map = <int, int>{};

  int get(int key) {
    final value = _map.remove(key);
    if (value == null) return -1;
    _map[key] = value;
    return value;
  }

  void put(int key, int value) {
    _map.remove(key);
    if (_map.length == capacity) _map.remove(_map.keys.first);
    _map[key] = value;
  }
}

/// Runs "put k v, get k, ..." and returns every get's result.
List<int> solution(int capacity, String ops) {
  final cache = LRUCache(capacity);
  final out = <int>[];
  for (final op in ops.split(',').map((o) => o.trim()).where((o) => o.isNotEmpty)) {
    final t = op.split(' ').where((x) => x.isNotEmpty).toList();
    if (t[0] == 'put') cache.put(int.parse(t[1]), int.parse(t[2]));
    if (t[0] == 'get') out.add(cache.get(int.parse(t[1])));
  }
  return out;
}
