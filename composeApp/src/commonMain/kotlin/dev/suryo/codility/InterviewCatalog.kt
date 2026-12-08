package dev.suryo.codility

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

/** Lesson numbers >= 100 are the live-coding interview groups. */
const val INTERVIEW_LESSON_START = 100

private fun normalized(s: String) = s.lowercase().filterNot { it.isWhitespace() }

/** Compare word-list outputs ignoring spaces and case. */
private val sameText: (String, String) -> Boolean = { expected, answer -> normalized(expected) == normalized(answer) }

private val WORDS = listOf(
    "eat", "tea", "tan", "ate", "nat", "bat", "tab", "net", "ten", "apt", "pat", "tap",
)

private val DICTIONARY = listOf(
    "app", "apple", "apply", "apt", "bad", "ban", "banana", "band", "bat", "can", "cap", "car", "card", "care",
)

/** Live-coding interview staples: patterns Codility lessons do not cover. */
val INTERVIEW_TASKS: List<CodilityTask> = listOf(
    CodilityTask(
        id = "TwoSum", title = "Two Sum", lesson = 101, lessonName = "Interview · Hashing",
        summary = "Two indices whose values add up to target",
        statement = "Return indices [i, j], i < j, with A[i] + A[j] = target, or [-1, -1]. If several pairs " +
            "exist, any is accepted in the quiz; the solution returns the pair with the smallest j. " +
            "Expected: O(n) with a hash map, not the O(n²) double loop.",
        inputHint = "A; target", sample = "[2, 7, 11, 15]; 9\n[3, 2, 4]; 6\n[1, 2]; 7",
        solve = {
            val (a, t) = parts(it, 2, "A; target")
            twoSum(parseInts(a), int(t, "target")).show()
        },
        randomInput = { r -> "${r.intArray(3..7, 0..9).show()}; ${r.nextInt(3, 15)}" },
        stress = {
            val a = IntArray(100_000) { it * 2 }
            stressRun("N=100,000") { twoSum(a, 199_997).show() }
        },
        accepts = { input, answer ->
            val (a, t) = parts(input, 2, "A; target")
            val arr = parseInts(a)
            val target = int(t, "target")
            val given = parseInts(answer)
            val expected = twoSum(arr, target)
            when {
                given.size != 2 -> false
                expected[0] == -1 -> given[0] == -1 && given[1] == -1
                else -> given[0] in arr.indices && given[1] in arr.indices && given[0] != given[1] &&
                    arr[given[0]] + arr[given[1]] == target
            }
        },
    ),
    CodilityTask(
        id = "GroupAnagrams", title = "Group Anagrams", lesson = 101, lessonName = "Interview · Hashing",
        summary = "Bucket words by their sorted letters",
        statement = "Group the words that are anagrams of each other. Sort words inside each group, and order " +
            "groups by their first word. Words are separated by spaces.",
        inputHint = "words", sample = "eat tea tan ate nat bat\nabc\nab ba abc cab bca",
        solve = { groupAnagrams(it) },
        randomInput = { r -> WORDS.shuffled(r).take(r.nextInt(3, 7)).joinToString(" ") },
        accepts = { input, answer -> sameText(groupAnagrams(input), answer) },
    ),
    CodilityTask(
        id = "TopKFrequent", title = "Top K Frequent", lesson = 101, lessonName = "Interview · Hashing",
        summary = "k most frequent values",
        statement = "Return the k most frequent values, most frequent first; break ties by smaller value. " +
            "Expected: better than sorting all n elements, e.g. bucket sort by frequency.",
        inputHint = "A; k", sample = "[1, 1, 1, 2, 2, 3]; 2\n[4, 4, 5, 5, 6]; 2\n[7]; 1",
        solve = {
            val (a, k) = parts(it, 2, "A; k")
            topKFrequent(ints(a), int(k, "k")).show()
        },
        randomInput = { r -> "${r.intArray(4..9, 1..4).show()}; ${r.nextInt(1, 3)}" },
        stress = {
            val a = IntArray(100_000) { (it * 7919) % 1000 }
            stressRun("N=100,000, k=10") { topKFrequent(a, 10).show() }
        },
    ),
    CodilityTask(
        id = "LongestSubstring", title = "Longest Substring", lesson = 102,
        lessonName = "Interview · Sliding window & intervals",
        summary = "Longest run without a repeated character",
        statement = "Return the length of the longest substring of S with no repeated characters. " +
            "Enter the string itself. Expected: O(n) sliding window.",
        inputHint = "S", sample = "abcabcbb\nbbbbb\npwwkew\nabba",
        solve = { lengthOfLongestSubstring(it.trim()).toString() },
        randomInput = { r -> CharArray(r.nextInt(4, 10)) { "abcd"[r.nextInt(4)] }.concatToString() },
        stress = {
            val s = CharArray(200_000) { 'a' + (it * 7) % 26 }.concatToString()
            stressRun("|S|=200,000") { lengthOfLongestSubstring(s) }
        },
    ),
    CodilityTask(
        id = "MergeIntervals", title = "Merge Intervals", lesson = 102,
        lessonName = "Interview · Sliding window & intervals",
        summary = "Merge overlapping [start, end] ranges",
        statement = "Interval i is [starts[i], ends[i]]. Merge all overlapping intervals (touching ones too) " +
            "and return them sorted by start.",
        inputHint = "starts; ends", sample = "[1, 2, 8, 15]; [3, 6, 10, 18]\n[1, 4]; [4, 5]\n[5, 1]; [6, 2]",
        solve = {
            val (s, e) = parts(it, 2, "starts; ends")
            val starts = ints(s, "starts")
            val ends = ints(e, "ends")
            require(starts.size == ends.size && starts.indices.all { i -> starts[i] <= ends[i] }) {
                "need same length and start <= end"
            }
            mergeIntervals(starts, ends)
        },
        randomInput = { r ->
            val n = r.nextInt(2, 5)
            val s = IntArray(n) { r.nextInt(0, 12) }
            "${s.show()}; ${IntArray(n) { s[it] + r.nextInt(0, 4) }.show()}"
        },
    ),
    CodilityTask(
        id = "RateLimiter", title = "Rate Limiter", lesson = 102,
        lessonName = "Interview · Sliding window & intervals",
        summary = "Allow at most `limit` requests per window",
        statement = "A request at time t is allowed if fewer than `limit` allowed requests happened in " +
            "(t − window, t]. Rejected requests do not count. Return 1/0 per timestamp (non-decreasing).",
        inputHint = "limit; window; timestamps", sample = "3; 10; [1, 2, 3, 4, 11, 12, 13]\n1; 5; [0, 4, 5, 9]",
        solve = {
            val (l, w, t) = parts(it, 3, "limit; window; timestamps")
            val ts = ints(t, "timestamps")
            require((1 until ts.size).all { i -> ts[i - 1] <= ts[i] }) { "timestamps must not decrease" }
            rateLimiter(int(l, "limit"), int(w, "window"), ts).show()
        },
        randomInput = { r ->
            var t = 0
            "${r.nextInt(1, 4)}; ${r.nextInt(3, 8)}; ${IntArray(r.nextInt(4, 8)) { t += r.nextInt(0, 4); t }.show()}"
        },
    ),
    CodilityTask(
        id = "NumberOfIslands", title = "Number of Islands", lesson = 103, lessonName = "Interview · Graphs",
        summary = "Count connected groups of 1s in a grid",
        statement = "Rows of 0/1 separated by spaces. Count islands: groups of 1s connected up, down, left or " +
            "right. Expected: BFS/DFS flood fill, O(rows × cols).",
        inputHint = "grid rows", sample = "11000 11000 00100 00011\n111 010 111\n0000",
        solve = {
            val rows = it.split(' ', ',').filter { s -> s.isNotBlank() }
            require(rows.isNotEmpty() && rows.all { row -> row.all { c -> c == '0' || c == '1' } }) { "rows of 0/1" }
            numberOfIslands(it)
                .toString()
        },
        randomInput = { r ->
            val h = r.nextInt(2, 5)
            val w = r.nextInt(3, 6)
            List(h) { CharArray(w) { if (r.nextInt(100) < 40) '1' else '0' }.concatToString() }.joinToString(" ")
        },
        stress = {
            val grid = List(300) { y -> CharArray(300) { x -> if ((x / 3 + y / 3) % 2 == 0) '1' else '0' }.concatToString() }
                .joinToString(" ")
            stressRun("300×300") { numberOfIslands(grid) }
        },
    ),
    CodilityTask(
        id = "CourseSchedule", title = "Course Schedule", lesson = 103, lessonName = "Interview · Graphs",
        summary = "Order courses so prerequisites come first",
        statement = "n courses 0..n−1; pairs lists [course, prerequisite, course, prerequisite, ...]. Return " +
            "an order taking every prerequisite before its course, or [] if impossible (a cycle). Any valid " +
            "order is accepted in the quiz.",
        inputHint = "n; pairs", sample = "4; [1, 0, 2, 0, 3, 1, 3, 2]\n2; [1, 0, 0, 1]\n3; []",
        solve = {
            val (n, p) = parts(it, 2, "n; pairs")
            val pairs = parseInts(p)
            val nn = int(n, "n")
            require(pairs.size % 2 == 0 && pairs.all { x -> x in 0 until nn }) { "pairs: even count, values in 0..n-1" }
            courseSchedule(nn, pairs).show()
        },
        randomInput = { r ->
            val n = r.nextInt(2, 5)
            val pairs = List(r.nextInt(1, 4)) { listOf(r.nextInt(n), r.nextInt(n)) }.filter { it[0] != it[1] }.flatten()
            "$n; ${pairs.toIntArray().show()}"
        },
        accepts = { input, answer ->
            val (n, p) = parts(input, 2, "n; pairs")
            val nn = int(n, "n")
            val pairs = parseInts(p)
            val given = parseInts(answer)
            val possible = courseSchedule(nn, pairs).isNotEmpty() || nn == 0
            if (!possible) {
                given.isEmpty() && answer.contains("[")
            } else {
                val pos = given.withIndex().associate { (i, c) -> c to i }
                given.size == nn && given.toSet() == (0 until nn).toSet() &&
                    (0 until pairs.size / 2).all { k -> pos.getValue(pairs[2 * k + 1]) < pos.getValue(pairs[2 * k]) }
            }
        },
    ),
    CodilityTask(
        id = "Dijkstra", title = "Shortest Path (Dijkstra)", lesson = 103, lessonName = "Interview · Graphs",
        summary = "Distances from a source with weighted edges",
        statement = "Directed graph with n nodes; edges = [u, v, w, ...] with w ≥ 0. Return the shortest " +
            "distance from source to every node, −1 if unreachable. Expected: Dijkstra with a min-heap.",
        inputHint = "n; edges; source", sample = "4; [0, 1, 4, 0, 2, 1, 2, 1, 2, 1, 3, 1]; 0\n3; [0, 1, 5]; 2",
        solve = {
            val (n, e, s) = parts(it, 3, "n; edges; source")
            val nn = int(n, "n")
            val edges = parseInts(e)
            val src = int(s, "source")
            require(edges.size % 3 == 0 && src in 0 until nn) { "edges in triples, source in 0..n-1" }
            require((0 until edges.size / 3).all { k ->
                edges[3 * k] in 0 until nn && edges[3 * k + 1] in 0 until nn && edges[3 * k + 2] >= 0
            }) { "u, v in 0..n-1 and w >= 0" }
            dijkstra(nn, edges, src).show()
        },
        randomInput = { r ->
            val n = r.nextInt(3, 5)
            val e = List(r.nextInt(2, 6)) { listOf(r.nextInt(n), r.nextInt(n), r.nextInt(1, 9)) }.flatten()
            "$n; ${e.toIntArray().show()}; 0"
        },
        stress = {
            val n = 50_000
            val edges = IntArray(3 * 200_000) { i ->
                when (i % 3) {
                    0 -> (i / 3) % n
                    1 -> ((i / 3) * 7 + 1) % n
                    else -> (i / 3) % 100
                }
            }
            stressRun("V=50,000, E=200,000") { dijkstra(n, edges, 0).count { it >= 0 } }
        },
    ),
    CodilityTask(
        id = "LRUCache", title = "LRU Cache", lesson = 104, lessonName = "Interview · Design",
        summary = "O(1) get/put with least-recently-used eviction",
        statement = "Implement an LRU cache of the given capacity with O(1) get and put. Ops are separated " +
            "by commas: \"put k v\" or \"get k\". Return the results of every get (−1 when missing). " +
            "Both get and put make a key most recently used.",
        inputHint = "capacity; ops",
        sample = "2; put 1 1, put 2 2, get 1, put 3 3, get 2, put 4 4, get 1, get 3, get 4\n1; put 1 1, put 1 2, get 1",
        solve = {
            val (c, ops) = parts(it, 2, "capacity; ops")
            val cap = int(c, "capacity")
            require(cap >= 1) { "capacity >= 1" }
            require(ops.split(',').map { s -> s.trim() }.filter { s -> s.isNotEmpty() }.all { op ->
                Regex("""(put -?\d+ -?\d+|get -?\d+)""").matches(op)
            }) { "ops: \"put k v\" or \"get k\", comma separated" }
            lruCache(cap, ops).show()
        },
        randomInput = { r ->
            val ops = List(r.nextInt(4, 8)) {
                if (r.nextBoolean()) "put ${r.nextInt(1, 4)} ${r.nextInt(1, 10)}" else "get ${r.nextInt(1, 4)}"
            } + "get ${r.nextInt(1, 4)}"
            "2; ${ops.joinToString(", ")}"
        },
        stress = {
            val ops = (0 until 100_000).joinToString(", ") { if (it % 2 == 0) "put ${it % 5000} $it" else "get ${(it * 7) % 5000}" }
            stressRun("100,000 ops, capacity 1,000") { lruCache(1000, ops).count { it >= 0 } }
        },
    ),
    CodilityTask(
        id = "Autocomplete", title = "Trie Autocomplete", lesson = 104, lessonName = "Interview · Design",
        summary = "Top 3 suggestions per prefix",
        statement = "Insert the words into a trie. For each prefix return up to 3 words starting with it, in " +
            "alphabetical order. Words and prefixes are separated by spaces.",
        inputHint = "words; prefixes",
        sample = "apple app apply apt banana band; ap ban c\ncar card care cart; ca car cart x",
        solve = {
            val (w, p) = parts(it, 2, "words; prefixes")
            require((w + p).all { c -> c in 'a'..'z' || c == ' ' || c == ',' }) { "lowercase a-z words" }
            autocomplete(w, p)
        },
        randomInput = { r ->
            val words = DICTIONARY.shuffled(r).take(r.nextInt(4, 8))
            val prefixes = List(2) { words.random(r).take(r.nextInt(1, 3)) }
            "${words.joinToString(" ")}; ${prefixes.joinToString(" ")}"
        },
        accepts = { input, answer ->
            val (w, p) = parts(input, 2, "words; prefixes")
            sameText(autocomplete(w, p), answer)
        },
    ),
)
