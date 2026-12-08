// LRU cache with O(1) get/put. A JS Map keeps insertion order, so
// "delete + set" moves a key to the most recent end and the first key is
// always the least recently used.
class LRUCache {
  constructor(capacity) {
    this.capacity = capacity;
    this.map = new Map();
  }

  get(key) {
    if (!this.map.has(key)) return -1;
    const value = this.map.get(key);
    this.map.delete(key);
    this.map.set(key, value);
    return value;
  }

  put(key, value) {
    this.map.delete(key);
    if (this.map.size === this.capacity) this.map.delete(this.map.keys().next().value);
    this.map.set(key, value);
  }
}

// Runs "put k v, get k, ..." and returns every get's result.
function solution(capacity, ops) {
  const cache = new LRUCache(capacity);
  const out = [];
  for (const op of ops.split(',').map((o) => o.trim()).filter(Boolean)) {
    const t = op.split(' ').filter(Boolean);
    if (t[0] === 'put') cache.put(Number(t[1]), Number(t[2]));
    if (t[0] === 'get') out.push(cache.get(Number(t[1])));
  }
  return out;
}
