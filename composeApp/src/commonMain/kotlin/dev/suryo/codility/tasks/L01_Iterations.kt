package dev.suryo.codility.tasks

// region solution:BinaryGap
/**
 * Longest run of zeros surrounded by ones in the binary form of N.
 * Trailing zeros don't count (no closing 1). Time O(log N), space O(1).
 */
fun binaryGap(N: Int): Int {
    var n = N
    while (n > 0 && (n and 1) == 0) n = n shr 1 // drop trailing zeros
    var best = 0
    var current = 0
    while (n > 0) {
        if ((n and 1) == 1) {
            best = maxOf(best, current)
            current = 0
        } else {
            current++
        }
        n = n shr 1
    }
    return best
}
// endregion
