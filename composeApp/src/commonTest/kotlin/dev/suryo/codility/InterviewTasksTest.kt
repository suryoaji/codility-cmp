package dev.suryo.codility

import dev.suryo.codility.tasks.LRUCache
import dev.suryo.codility.tasks.autocomplete
import dev.suryo.codility.tasks.courseSchedule
import dev.suryo.codility.tasks.dijkstra
import dev.suryo.codility.tasks.groupAnagrams
import dev.suryo.codility.tasks.lengthOfLongestSubstring
import dev.suryo.codility.tasks.lruCache
import dev.suryo.codility.tasks.mergeIntervals
import dev.suryo.codility.tasks.numberOfIslands
import dev.suryo.codility.tasks.rateLimiter
import dev.suryo.codility.tasks.topKFrequent
import dev.suryo.codility.tasks.twoSum
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class InterviewTasksTest {
    private val rnd = Random(100)

    @Test fun examples() {
        assertContentEquals(intArrayOf(0, 1), twoSum(intArrayOf(2, 7, 11, 15), 9))
        assertContentEquals(intArrayOf(1, 2), twoSum(intArrayOf(3, 2, 4), 6))
        assertContentEquals(intArrayOf(-1, -1), twoSum(intArrayOf(1, 2), 7))
        assertEquals("[[ate, eat, tea], [bat], [nat, tan]]", groupAnagrams("eat tea tan ate nat bat"))
        assertContentEquals(intArrayOf(1, 2), topKFrequent(intArrayOf(1, 1, 1, 2, 2, 3), 2))
        assertContentEquals(intArrayOf(4, 5), topKFrequent(intArrayOf(4, 4, 5, 5, 6), 2))
        assertEquals(3, lengthOfLongestSubstring("abcabcbb"))
        assertEquals(1, lengthOfLongestSubstring("bbbbb"))
        assertEquals(3, lengthOfLongestSubstring("pwwkew"))
        assertEquals(2, lengthOfLongestSubstring("abba"))
        assertEquals(0, lengthOfLongestSubstring(""))
        assertEquals("[[1, 6], [8, 10], [15, 18]]", mergeIntervals(intArrayOf(1, 2, 8, 15), intArrayOf(3, 6, 10, 18)))
        assertEquals("[[1, 5]]", mergeIntervals(intArrayOf(1, 4), intArrayOf(4, 5)))
        assertContentEquals(intArrayOf(1, 1, 1, 0, 1, 1, 1), rateLimiter(3, 10, intArrayOf(1, 2, 3, 4, 11, 12, 13)))
        assertContentEquals(intArrayOf(1, 0, 1, 0), rateLimiter(1, 5, intArrayOf(0, 4, 5, 9)))
        assertEquals(3, numberOfIslands("11000 11000 00100 00011"))
        assertEquals(1, numberOfIslands("111 010 111"))
        assertEquals(0, numberOfIslands("0000"))
        assertContentEquals(intArrayOf(0, 1, 2, 3), courseSchedule(4, intArrayOf(1, 0, 2, 0, 3, 1, 3, 2)))
        assertContentEquals(intArrayOf(), courseSchedule(2, intArrayOf(1, 0, 0, 1)))
        assertContentEquals(intArrayOf(0, 3, 1, 4), dijkstra(4, intArrayOf(0, 1, 4, 0, 2, 1, 2, 1, 2, 1, 3, 1), 0))
        assertContentEquals(intArrayOf(-1, -1, 0), dijkstra(3, intArrayOf(0, 1, 5), 2))
        assertContentEquals(intArrayOf(1, -1, -1, 3, 4), lruCache(2, "put 1 1, put 2 2, get 1, put 3 3, get 2, put 4 4, get 1, get 3, get 4"))
        assertContentEquals(intArrayOf(2), lruCache(1, "put 1 1, put 1 2, get 1"))
        assertEquals("[[app, apple, apply], [banana, band], []]", autocomplete("apple app apply apt banana band", "ap ban c"))
    }

    @Test fun twoSumBrute() = repeat(500) {
        val a = rnd.intArray(1..10, -5..9)
        val t = rnd.nextInt(-6, 15)
        var expected = intArrayOf(-1, -1)
        loop@ for (j in a.indices) for (i in 0 until j) if (a[i] + a[j] == t) { expected = intArrayOf(i, j); break@loop }
        assertContentEquals(expected, twoSum(a, t), "${a.show()} t=$t")
        val task = TASKS.first { it.id == "TwoSum" }
        assertTrue(task.accepts("${a.show()}; $t", expected.show()))
    }

    @Test fun groupAnagramsBrute() = repeat(300) {
        val words = List(rnd.nextInt(1, 8)) { CharArray(rnd.nextInt(1, 4)) { "abc"[rnd.nextInt(3)] }.concatToString() }
        val groups = words.groupBy { it.toList().sorted() }.values.map { it.sorted() }.sortedBy { it.first() }
        assertEquals(groups.joinToString(", ", "[", "]") { it.joinToString(", ", "[", "]") }, groupAnagrams(words.joinToString(" ")))
    }

    @Test fun topKBrute() = repeat(300) {
        val a = rnd.intArray(1..15, 0..5)
        val k = rnd.nextInt(1, 5)
        val expected = a.toList().groupingBy { it }.eachCount().entries
            .sortedWith(compareBy({ -it.value }, { it.key })).take(k).map { it.key }
        assertEquals(expected, topKFrequent(a, k).toList(), "${a.show()} k=$k")
    }

    @Test fun longestSubstringBrute() = repeat(500) {
        val s = CharArray(rnd.nextInt(0, 12)) { "abcd"[rnd.nextInt(4)] }.concatToString()
        var best = 0
        for (i in s.indices) for (j in i until s.length) if (s.substring(i, j + 1).toSet().size == j - i + 1) best = maxOf(best, j - i + 1)
        assertEquals(best, lengthOfLongestSubstring(s), s)
    }

    @Test fun mergeIntervalsBrute() = repeat(300) {
        val n = rnd.nextInt(1, 7)
        val s = IntArray(n) { rnd.nextInt(0, 20) }
        val e = IntArray(n) { s[it] + rnd.nextInt(0, 5) }
        // Covered points (doubled so touching intervals stay connected) → maximal runs.
        val covered = BooleanArray(60)
        for (i in 0 until n) for (x in 2 * s[i]..2 * e[i]) covered[x] = true
        val runs = mutableListOf<String>()
        var x = 0
        while (x < 60) {
            if (covered[x]) {
                val start = x
                while (x < 60 && covered[x]) x++
                runs += "[${start / 2}, ${(x - 1) / 2}]"
            } else x++
        }
        assertEquals(runs.joinToString(", ", "[", "]"), mergeIntervals(s, e), "${s.show()} ${e.show()}")
    }

    @Test fun rateLimiterBrute() = repeat(300) {
        val limit = rnd.nextInt(1, 4)
        val window = rnd.nextInt(1, 8)
        var t = 0
        val ts = IntArray(rnd.nextInt(1, 12)) { t += rnd.nextInt(0, 4); t }
        val allowed = mutableListOf<Int>()
        val expected = ts.map { now -> if (allowed.count { it > now - window } < limit) { allowed += now; 1 } else 0 }
        assertEquals(expected, rateLimiter(limit, window, ts).toList())
    }

    @Test fun islandsBrute() = repeat(300) {
        val h = rnd.nextInt(1, 6)
        val w = rnd.nextInt(1, 6)
        val g = List(h) { CharArray(w) { if (rnd.nextBoolean()) '1' else '0' }.concatToString() }
        // Union-find as an independent check.
        val parent = IntArray(h * w) { it }
        fun find(x: Int): Int = if (parent[x] == x) x else find(parent[x]).also { parent[x] = it }
        for (y in 0 until h) for (x in 0 until w) if (g[y][x] == '1') {
            if (x + 1 < w && g[y][x + 1] == '1') parent[find(y * w + x)] = find(y * w + x + 1)
            if (y + 1 < h && g[y + 1][x] == '1') parent[find(y * w + x)] = find((y + 1) * w + x)
        }
        val roots = (0 until h * w).filter { g[it / w][it % w] == '1' }.map { find(it) }.toSet()
        assertEquals(roots.size, numberOfIslands(g.joinToString(" ")), g.toString())
    }

    @Test fun courseScheduleBrute() = repeat(300) {
        val n = rnd.nextInt(1, 6)
        val pairs = List(rnd.nextInt(0, 6)) { listOf(rnd.nextInt(n), rnd.nextInt(n)) }.filter { it[0] != it[1] }.flatten().toIntArray()
        // Cycle check by trying all orders is too slow; use DFS colouring.
        val adj = Array(n) { mutableListOf<Int>() }
        for (k in 0 until pairs.size / 2) adj[pairs[2 * k + 1]].add(pairs[2 * k])
        val colour = IntArray(n)
        fun cyclic(u: Int): Boolean {
            colour[u] = 1
            for (v in adj[u]) if (colour[v] == 1 || (colour[v] == 0 && cyclic(v))) return true
            colour[u] = 2
            return false
        }
        val hasCycle = (0 until n).any { colour[it] == 0 && cyclic(it) }
        val order = courseSchedule(n, pairs)
        if (hasCycle) {
            assertEquals(0, order.size)
        } else {
            val task = TASKS.first { it.id == "CourseSchedule" }
            assertTrue(task.accepts("$n; ${pairs.show()}", order.show()), "$n ${pairs.show()} -> ${order.show()}")
        }
    }

    @Test fun dijkstraBrute() = repeat(300) {
        val n = rnd.nextInt(1, 6)
        val e = List(rnd.nextInt(0, 10)) { listOf(rnd.nextInt(n), rnd.nextInt(n), rnd.nextInt(0, 9)) }.flatten().toIntArray()
        // Bellman-Ford as the reference.
        val dist = LongArray(n) { Long.MAX_VALUE }
        dist[0] = 0
        repeat(n) {
            for (k in 0 until e.size / 3) {
                val u = e[3 * k]; val v = e[3 * k + 1]; val w = e[3 * k + 2]
                if (dist[u] != Long.MAX_VALUE && dist[u] + w < dist[v]) dist[v] = dist[u] + w
            }
        }
        assertEquals(dist.map { if (it == Long.MAX_VALUE) -1 else it.toInt() }, dijkstra(n, e, 0).toList(), e.show())
    }

    @Test fun lruBrute() = repeat(300) {
        val cap = rnd.nextInt(1, 4)
        val cache = LRUCache(cap)
        val model = mutableListOf<Pair<Int, Int>>() // most recent last
        repeat(30) {
            val k = rnd.nextInt(0, 6)
            if (rnd.nextBoolean()) {
                val v = rnd.nextInt(100)
                model.removeAll { it.first == k }
                model += k to v
                if (model.size > cap) model.removeAt(0)
                cache.put(k, v)
            } else {
                val hit = model.firstOrNull { it.first == k }
                if (hit != null) { model.remove(hit); model += hit }
                assertEquals(hit?.second ?: -1, cache.get(k))
            }
        }
    }

    @Test fun autocompleteBrute() = repeat(300) {
        val words = List(rnd.nextInt(1, 10)) { CharArray(rnd.nextInt(1, 4)) { "abc"[rnd.nextInt(3)] }.concatToString() }
        val prefixes = List(rnd.nextInt(1, 4)) { CharArray(rnd.nextInt(0, 3)) { "abc"[rnd.nextInt(3)] }.concatToString() }.filter { it.isNotEmpty() }
        if (prefixes.isEmpty()) return@repeat
        val expected = prefixes.joinToString(", ", "[", "]") { p ->
            words.toSet().filter { it.startsWith(p) }.sorted().take(3).joinToString(", ", "[", "]")
        }
        assertEquals(expected, autocomplete(words.joinToString(" "), prefixes.joinToString(" ")))
    }

    @Test fun samplesAndQuizzesWork() {
        val r = Random(3)
        for (t in INTERVIEW_TASKS) {
            runCases(t, t.sample).forEach { kotlin.test.assertFalse(it.isError, "${t.id}: ${it.input} -> ${it.output}") }
            repeat(100) {
                val q = t.randomInput(r)
                assertTrue(t.accepts(q, t.solve(q)), "${t.id}: $q")
            }
        }
        assertTrue(TASKS.containsAll(INTERVIEW_TASKS))
    }
}
