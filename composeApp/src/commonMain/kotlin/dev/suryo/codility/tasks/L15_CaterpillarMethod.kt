package dev.suryo.codility.tasks

import kotlin.math.abs

// region solution:AbsDistinct
/**
 * Number of distinct absolute values in a sorted array. Two pointers from both
 * ends, always consuming the larger magnitude. Long avoids |Int.MIN_VALUE|
 * overflow. Time O(N), space O(1).
 */
fun absDistinct(A: IntArray): Int {
    var l = 0
    var r = A.size - 1
    var count = 0
    while (l <= r) {
        val m = maxOf(abs(A[l].toLong()), abs(A[r].toLong()))
        count++
        while (l <= r && abs(A[l].toLong()) == m) l++
        while (l <= r && abs(A[r].toLong()) == m) r--
    }
    return count
}
// endregion

// region solution:CountTriangles
/**
 * Count triplets that form a triangle. Sorted, fix x; for increasing y the
 * furthest valid z only moves right (caterpillar). Time O(N^2).
 */
fun countTriangles(A: IntArray): Int {
    val s = A.sortedArray()
    val n = s.size
    var count = 0
    for (x in 0 until n) {
        var z = x + 2
        for (y in x + 1 until n) {
            if (z < y + 1) z = y + 1
            while (z < n && s[x].toLong() + s[y] > s[z]) z++
            count += z - y - 1
        }
    }
    return count
}
// endregion

// region solution:MinAbsSumOfTwo
/**
 * Minimal |A[P] + A[Q]| with P <= Q (same index allowed). Sort, then move two
 * pointers toward the sum closest to zero. Time O(N log N).
 */
fun minAbsSumOfTwo(A: IntArray): Int {
    val s = A.sortedArray()
    var l = 0
    var r = s.size - 1
    var best = Long.MAX_VALUE
    while (l <= r) {
        val sum = s[l].toLong() + s[r]
        best = minOf(best, abs(sum))
        when {
            sum > 0 -> r--
            sum < 0 -> l++
            else -> return 0
        }
    }
    return best.toInt()
}
// endregion

// region solution:CountDistinctSlices
/**
 * Count slices containing only distinct values (values in 0..M). For each
 * right end, move the left end past any duplicate; every start in between
 * forms a valid slice. Capped at 1,000,000,000. Time O(N + M).
 */
fun countDistinctSlices(M: Int, A: IntArray): Int {
    val seen = BooleanArray(M + 1)
    var left = 0
    var total = 0L
    for (right in A.indices) {
        while (seen[A[right]]) {
            seen[A[left]] = false
            left++
        }
        seen[A[right]] = true
        total += right - left + 1
        if (total > 1_000_000_000) return 1_000_000_000
    }
    return total.toInt()
}
// endregion
