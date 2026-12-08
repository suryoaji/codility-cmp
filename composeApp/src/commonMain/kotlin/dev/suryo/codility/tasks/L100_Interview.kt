package dev.suryo.codility.tasks

// Live-coding interview staples. Inputs that are lists of words or grids come in
// as one string; outputs that are nested lists are returned as formatted strings
// so every language prints exactly the same thing.

// region solution:TwoSum
/**
 * Indices [i, j] (i < j) with A[i] + A[j] == target, or [-1, -1].
 * One pass with a map from value to its first index: for each j, the
 * complement is either already seen or not. Returns the pair with the
 * smallest j (and the smallest i for that j). Time O(n), space O(n).
 */
fun twoSum(A: IntArray, target: Int): IntArray {
    val firstIndex = HashMap<Int, Int>()
    for (j in A.indices) {
        val i = firstIndex[target - A[j]]
        if (i != null) return intArrayOf(i, j)
        if (A[j] !in firstIndex) firstIndex[A[j]] = j
    }
    return intArrayOf(-1, -1)
}
// endregion

// region solution:GroupAnagrams
/**
 * Group words that are anagrams of each other. Key = the word's letters
 * sorted; words with the same key share a group. Each group is sorted and
 * groups are ordered by their first word. Time O(n · k log k).
 */
fun groupAnagrams(words: String): String {
    val groups = HashMap<String, MutableList<String>>()
    for (w in words.split(' ', ',').filter { it.isNotBlank() }) {
        val key = w.toCharArray().sorted().joinToString("")
        groups.getOrPut(key) { mutableListOf() }.add(w)
    }
    return groups.values
        .map { it.sorted() }
        .sortedBy { it.first() }
        .joinToString(", ", "[", "]") { g -> g.joinToString(", ", "[", "]") }
}
// endregion

// region solution:LongestSubstring
/**
 * Length of the longest substring without repeating characters.
 * Sliding window: remember each character's last index and jump the left
 * edge past a repeat. Time O(n), space O(alphabet).
 */
fun lengthOfLongestSubstring(s: String): Int {
    val last = HashMap<Char, Int>()
    var left = 0
    var best = 0
    for (right in s.indices) {
        val prev = last[s[right]]
        if (prev != null && prev >= left) left = prev + 1
        last[s[right]] = right
        best = maxOf(best, right - left + 1)
    }
    return best
}
// endregion

// region solution:MergeIntervals
/**
 * Merge overlapping intervals [starts[i], ends[i]]; touching intervals merge.
 * Sort by start, then extend the last merged interval or start a new one.
 * Time O(n log n).
 */
fun mergeIntervals(starts: IntArray, ends: IntArray): String {
    val order = starts.indices.sortedWith(compareBy({ starts[it] }, { ends[it] }))
    val merged = mutableListOf<IntArray>()
    for (i in order) {
        val last = merged.lastOrNull()
        if (last != null && starts[i] <= last[1]) {
            last[1] = maxOf(last[1], ends[i])
        } else {
            merged += intArrayOf(starts[i], ends[i])
        }
    }
    return merged.joinToString(", ", "[", "]") { "[${it[0]}, ${it[1]}]" }
}
// endregion

// region solution:TopKFrequent
/**
 * The k most frequent values, most frequent first; ties by smaller value.
 * Count, then bucket by frequency (frequency <= n), walk buckets from the top.
 * Time O(n log n) worst case for the tie sorting, O(n) buckets.
 */
fun topKFrequent(A: IntArray, k: Int): IntArray {
    val count = HashMap<Int, Int>()
    for (x in A) count[x] = (count[x] ?: 0) + 1
    val buckets = Array(A.size + 1) { mutableListOf<Int>() }
    for ((value, c) in count) buckets[c].add(value)
    val out = mutableListOf<Int>()
    for (f in A.size downTo 1) {
        for (value in buckets[f].sorted()) {
            if (out.size == k) return out.toIntArray()
            out += value
        }
    }
    return out.toIntArray()
}
// endregion

// region solution:NumberOfIslands
/**
 * Count islands of 1s in a grid (rows separated by spaces), connected
 * up/down/left/right. Flood-fill each new 1 with an explicit stack (no
 * recursion depth limit). Time O(rows · cols).
 */
fun numberOfIslands(grid: String): Int {
    val rows = grid.split(' ', ',').filter { it.isNotBlank() }
    if (rows.isEmpty()) return 0
    val seen = Array(rows.size) { BooleanArray(rows[it].length) }
    var islands = 0
    for (r in rows.indices) {
        for (c in rows[r].indices) {
            if (rows[r][c] != '1' || seen[r][c]) continue
            islands++
            val stack = ArrayDeque<Int>()
            stack.addLast(r * 1000 + c)
            seen[r][c] = true
            while (stack.isNotEmpty()) {
                val cell = stack.removeLast()
                val y = cell / 1000
                val x = cell % 1000
                for ((dy, dx) in listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                    val ny = y + dy
                    val nx = x + dx
                    if (ny in rows.indices && nx in rows[ny].indices && rows[ny][nx] == '1' && !seen[ny][nx]) {
                        seen[ny][nx] = true
                        stack.addLast(ny * 1000 + nx)
                    }
                }
            }
        }
    }
    return islands
}
// endregion

// region solution:CourseSchedule
/**
 * n courses; pairs = [course, prerequisite, course, prerequisite, ...].
 * Return an order that takes every prerequisite first, or [] if there is a
 * cycle. Kahn's topological sort: start from courses with no prerequisites,
 * remove them, repeat. Time O(n + pairs).
 */
fun courseSchedule(n: Int, pairs: IntArray): IntArray {
    val next = Array(n) { mutableListOf<Int>() }
    val indegree = IntArray(n)
    for (p in 0 until pairs.size / 2) {
        val course = pairs[2 * p]
        val prereq = pairs[2 * p + 1]
        next[prereq].add(course)
        indegree[course]++
    }
    val queue = ArrayDeque<Int>()
    for (c in 0 until n) if (indegree[c] == 0) queue.addLast(c)
    val order = mutableListOf<Int>()
    while (queue.isNotEmpty()) {
        val c = queue.removeFirst()
        order += c
        for (d in next[c]) {
            if (--indegree[d] == 0) queue.addLast(d)
        }
    }
    return if (order.size == n) order.toIntArray() else IntArray(0)
}
// endregion

// region solution:Dijkstra
/**
 * Shortest distances from source in a directed graph with non-negative
 * weights; edges = [u, v, w, u, v, w, ...]. -1 for unreachable nodes.
 * Dijkstra with a binary min-heap of (distance, node).
 * Time O((n + e) log n).
 */
fun dijkstra(n: Int, edges: IntArray, source: Int): IntArray {
    val adj = Array(n) { mutableListOf<IntArray>() }
    for (e in 0 until edges.size / 3) adj[edges[3 * e]].add(intArrayOf(edges[3 * e + 1], edges[3 * e + 2]))
    val dist = LongArray(n) { Long.MAX_VALUE }
    val heap = MinHeap()
    dist[source] = 0
    heap.push(0, source)
    while (heap.size > 0) {
        val (d, u) = heap.pop()
        if (d > dist[u]) continue // stale entry
        for ((v, w) in adj[u].map { it[0] to it[1] }) {
            val nd = d + w
            if (nd < dist[v]) {
                dist[v] = nd
                heap.push(nd, v)
            }
        }
    }
    return IntArray(n) { if (dist[it] == Long.MAX_VALUE) -1 else dist[it].toInt() }
}

/** Binary min-heap of (key, value) pairs, ordered by key. */
class MinHeap {
    private val keys = mutableListOf<Long>()
    private val values = mutableListOf<Int>()
    val size get() = keys.size

    fun push(key: Long, value: Int) {
        keys += key
        values += value
        var i = keys.size - 1
        while (i > 0 && keys[(i - 1) / 2] > keys[i]) {
            swap(i, (i - 1) / 2)
            i = (i - 1) / 2
        }
    }

    fun pop(): Pair<Long, Int> {
        val top = keys[0] to values[0]
        swap(0, keys.size - 1)
        keys.removeAt(keys.size - 1)
        values.removeAt(values.size - 1)
        var i = 0
        while (true) {
            val l = 2 * i + 1
            val r = l + 1
            var smallest = i
            if (l < keys.size && keys[l] < keys[smallest]) smallest = l
            if (r < keys.size && keys[r] < keys[smallest]) smallest = r
            if (smallest == i) return top
            swap(i, smallest)
            i = smallest
        }
    }

    private fun swap(a: Int, b: Int) {
        val k = keys[a]; keys[a] = keys[b]; keys[b] = k
        val v = values[a]; values[a] = values[b]; values[b] = v
    }
}
// endregion

// region solution:LRUCache
/**
 * LRU cache with O(1) get and put: a hash map to nodes of a doubly linked
 * list ordered from most to least recently used. Putting into a full cache
 * evicts the tail. lruCache runs "put k v, get k, ..." and returns every
 * get's result (-1 when missing).
 */
class LRUCache(private val capacity: Int) {
    private class Node(val key: Int, var value: Int) {
        var prev: Node? = null
        var next: Node? = null
    }

    private val map = HashMap<Int, Node>()
    private val head = Node(0, 0) // most recent side
    private val tail = Node(0, 0) // least recent side

    init {
        head.next = tail
        tail.prev = head
    }

    fun get(key: Int): Int {
        val node = map[key] ?: return -1
        unlink(node)
        pushFront(node)
        return node.value
    }

    fun put(key: Int, value: Int) {
        map[key]?.let {
            it.value = value
            unlink(it)
            pushFront(it)
            return
        }
        if (map.size == capacity) {
            val lru = tail.prev!!
            unlink(lru)
            map.remove(lru.key)
        }
        val node = Node(key, value)
        map[key] = node
        pushFront(node)
    }

    private fun unlink(n: Node) {
        n.prev!!.next = n.next
        n.next!!.prev = n.prev
    }

    private fun pushFront(n: Node) {
        n.next = head.next
        n.prev = head
        head.next!!.prev = n
        head.next = n
    }
}

fun lruCache(capacity: Int, ops: String): IntArray {
    val cache = LRUCache(capacity)
    val out = mutableListOf<Int>()
    for (op in ops.split(',').map { it.trim() }.filter { it.isNotEmpty() }) {
        val t = op.split(' ').filter { it.isNotEmpty() }
        when (t[0]) {
            "put" -> cache.put(t[1].toInt(), t[2].toInt())
            "get" -> out += cache.get(t[1].toInt())
        }
    }
    return out.toIntArray()
}
// endregion

// region solution:Autocomplete
/**
 * For each prefix, up to 3 words starting with it in alphabetical order.
 * Words go into a trie; each query walks to the prefix node, then a DFS in
 * sorted child order yields words alphabetically and stops at 3.
 * Time O(total letters) to build, O(prefix + output) per query.
 */
class Trie {
    private class Node {
        val children = HashMap<Char, Node>()
        var word: String? = null
    }

    private val root = Node()

    fun insert(word: String) {
        var node = root
        for (ch in word) node = node.children.getOrPut(ch) { Node() }
        node.word = word
    }

    fun suggest(prefix: String, limit: Int = 3): List<String> {
        var node = root
        for (ch in prefix) node = node.children[ch] ?: return emptyList()
        val out = mutableListOf<String>()
        fun dfs(n: Node) {
            if (out.size == limit) return
            n.word?.let { out += it }
            for (key in n.children.keys.sorted()) dfs(n.children.getValue(key))
        }
        dfs(node)
        return out
    }
}

fun autocomplete(words: String, prefixes: String): String {
    val trie = Trie()
    words.split(' ', ',').filter { it.isNotBlank() }.forEach { trie.insert(it) }
    return prefixes.split(' ', ',').filter { it.isNotBlank() }
        .joinToString(", ", "[", "]") { p -> trie.suggest(p).joinToString(", ", "[", "]") }
}
// endregion

// region solution:RateLimiter
/**
 * Sliding-window log limiter: a request at time t is allowed if fewer than
 * `limit` allowed requests happened in (t - window, t]. Returns 1 (allowed)
 * or 0 (rejected) per timestamp; timestamps never decrease.
 * Time O(n) amortised, space O(limit).
 */
fun rateLimiter(limit: Int, window: Int, timestamps: IntArray): IntArray {
    val allowed = ArrayDeque<Int>()
    return IntArray(timestamps.size) { i ->
        val t = timestamps[i]
        while (allowed.isNotEmpty() && allowed.first() <= t - window) allowed.removeFirst()
        if (allowed.size < limit) {
            allowed.addLast(t)
            1
        } else {
            0
        }
    }
}
// endregion
