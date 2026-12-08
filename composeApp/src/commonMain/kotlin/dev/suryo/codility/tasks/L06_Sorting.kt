package dev.suryo.codility.tasks

// region solution:Distinct
/**
 * Number of distinct values in A. Sort, then count positions where the value
 * changes. Time O(N log N), space O(N).
 */
fun distinct(A: IntArray): Int {
    if (A.isEmpty()) return 0
    val s = A.sortedArray()
    var count = 1
    for (i in 1 until s.size) if (s[i] != s[i - 1]) count++
    return count
}
// endregion

// region solution:MaxProductOfThree
/**
 * Max product of any triplet. After sorting it's either the three largest,
 * or the two most negative times the largest. Time O(N log N).
 */
fun maxProductOfThree(A: IntArray): Int {
    val s = A.sortedArray()
    val n = s.size
    return maxOf(s[n - 1] * s[n - 2] * s[n - 3], s[0] * s[1] * s[n - 1])
}
// endregion

// region solution:Triangle
/**
 * 1 if some triplet can form a triangle (each pair sums above the third).
 * Sorted, it's enough to check neighbours: s[i] + s[i+1] > s[i+2].
 * Long avoids overflow near Int.MAX_VALUE. Time O(N log N).
 */
fun triangle(A: IntArray): Int {
    val s = A.sortedArray()
    for (i in 0 until s.size - 2) {
        if (s[i].toLong() + s[i + 1] > s[i + 2]) return 1
    }
    return 0
}
// endregion

// region solution:NumberOfDiscIntersections
/**
 * Disc i spans [i - A[i], i + A[i]]. Count intersecting (touching counts)
 * pairs, or -1 above 10,000,000. Sort starts and ends, sweep starts: each new
 * disc meets every disc still open. Time O(N log N).
 */
fun numberOfDiscIntersections(A: IntArray): Int {
    val n = A.size
    val starts = LongArray(n) { it - A[it].toLong() }.also { it.sort() }
    val ends = LongArray(n) { it + A[it].toLong() }.also { it.sort() }
    var open = 0L
    var pairs = 0L
    var e = 0
    for (s in starts) {
        while (e < n && ends[e] < s) { open--; e++ }
        pairs += open
        if (pairs > 10_000_000) return -1
        open++
    }
    return pairs.toInt()
}
// endregion
