package dev.suryo.codility.tasks

// region solution:MaxNonoverlappingSegments
/**
 * Segments [A[i], B[i]] are sorted by end. Max number that pairwise don't
 * overlap: greedily keep each segment starting after the last kept end.
 * Time O(N).
 */
fun maxNonoverlappingSegments(A: IntArray, B: IntArray): Int {
    var count = 0
    var lastEnd = -1L
    for (i in A.indices) {
        if (A[i] > lastEnd) {
            count++
            lastEnd = B[i].toLong()
        }
    }
    return count
}
// endregion

// region solution:TieRopes
/**
 * Adjacent ropes can be tied together. Max number of ropes of length >= K.
 * Greedy: tie until the running length reaches K, then start a new rope.
 * Time O(N).
 */
fun tieRopes(K: Int, A: IntArray): Int {
    var count = 0
    var length = 0L
    for (x in A) {
        length += x
        if (length >= K) {
            count++
            length = 0
        }
    }
    return count
}
// endregion
