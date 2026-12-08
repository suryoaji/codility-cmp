package dev.suryo.codility.tasks

import kotlin.math.abs

// region solution:FrogJmp
/**
 * Minimal jumps of size D to get from X to at least Y: ceil((Y - X) / D).
 * Long avoids overflow in the ceiling trick. Time O(1).
 */
fun frogJmp(X: Int, Y: Int, D: Int): Int {
    val distance = Y.toLong() - X
    return ((distance + D - 1) / D).toInt()
}
// endregion

// region solution:PermMissingElem
/**
 * A holds N distinct values from 1..N+1; one is missing.
 * Missing = expected sum - actual sum (Long: sum reaches ~5e9). Time O(N), space O(1).
 */
fun permMissingElem(A: IntArray): Int {
    val n = A.size.toLong()
    val expected = (n + 1) * (n + 2) / 2
    return (expected - A.sumOf { it.toLong() }).toInt()
}
// endregion

// region solution:TapeEquilibrium
/**
 * Split A at P (0 < P < N) to minimise |sum(left) - sum(right)|.
 * Running left sum: |left - (total - left)| = |2*left - total|. Time O(N), space O(1).
 */
fun tapeEquilibrium(A: IntArray): Int {
    val total = A.sumOf { it.toLong() }
    var left = 0L
    var best = Long.MAX_VALUE
    for (p in 1 until A.size) {
        left += A[p - 1]
        best = minOf(best, abs(2 * left - total))
    }
    return best.toInt()
}
// endregion
