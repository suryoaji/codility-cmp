package dev.suryo.codility.tasks

// region solution:MaxProfit
/**
 * A[i] is a share price on day i. Max profit from one buy then one later sell,
 * or 0. Track the cheapest price seen so far. Time O(N), space O(1).
 */
fun maxProfit(A: IntArray): Int {
    var cheapest = Int.MAX_VALUE
    var best = 0
    for (price in A) {
        cheapest = minOf(cheapest, price)
        best = maxOf(best, price - cheapest)
    }
    return best
}
// endregion

// region solution:MaxSliceSum
/**
 * Max sum of any non-empty contiguous slice (Kadane). Long for the running
 * sum: N * max|A[i]| can exceed Int. Time O(N), space O(1).
 */
fun maxSliceSum(A: IntArray): Int {
    require(A.isNotEmpty()) { "A must not be empty" }
    var current = A[0].toLong()
    var best = current
    for (i in 1 until A.size) {
        current = maxOf(A[i].toLong(), current + A[i])
        best = maxOf(best, current)
    }
    return best.toInt()
}
// endregion

// region solution:MaxDoubleSliceSum
/**
 * Double slice (X, Y, Z) sums A[X+1..Y-1] + A[Y+1..Z-1]. Best slice ending at
 * each index from the left, best starting at each index from the right
 * (both may be empty, so floor at 0), then try every middle Y. Time O(N).
 */
fun maxDoubleSliceSum(A: IntArray): Int {
    val n = A.size
    val left = IntArray(n)
    val right = IntArray(n)
    for (i in 1 until n - 1) left[i] = maxOf(0, left[i - 1] + A[i])
    for (i in n - 2 downTo 1) right[i] = maxOf(0, right[i + 1] + A[i])
    var best = 0
    for (y in 1 until n - 1) best = maxOf(best, left[y - 1] + right[y + 1])
    return best
}
// endregion
