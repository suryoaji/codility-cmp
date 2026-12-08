package dev.suryo.codility.tasks

// region solution:MinMaxDivision
/**
 * Split A into K contiguous blocks (some may be empty) minimising the largest
 * block sum. Binary search the answer: a limit works if greedy packing needs
 * at most K blocks. Time O(N log(sum)).
 */
fun minMaxDivision(K: Int, M: Int, A: IntArray): Int {
    fun fits(limit: Long): Boolean {
        var blocks = 1
        var current = 0L
        for (x in A) {
            if (current + x > limit) {
                blocks++
                current = 0
            }
            current += x
        }
        return blocks <= K
    }
    var lo = A.maxOrNull()?.toLong() ?: 0L
    var hi = A.sumOf { it.toLong() }
    while (lo < hi) {
        val mid = (lo + hi) / 2
        if (fits(mid)) hi = mid else lo = mid + 1
    }
    return lo.toInt()
}
// endregion

// region solution:NailingPlanks
/**
 * Plank K spans A[K]..B[K]; nail J is hammered at C[J]. Return the minimum
 * number of nails, used in order, that nail every plank, or -1. Binary search
 * the count; check it with a prefix count of nailed positions. Time O((N + M) log M).
 */
fun nailingPlanks(A: IntArray, B: IntArray, C: IntArray): Int {
    val maxPos = maxOf(B.maxOrNull() ?: 0, C.maxOrNull() ?: 0)
    fun allNailed(nails: Int): Boolean {
        val prefix = IntArray(maxPos + 2)
        for (j in 0 until nails) prefix[C[j]]++
        for (p in 1..maxPos + 1) prefix[p] += prefix[p - 1]
        return A.indices.all { prefix[B[it]] - prefix[A[it] - 1] > 0 }
    }
    if (!allNailed(C.size)) return -1
    var lo = 1
    var hi = C.size
    while (lo < hi) {
        val mid = (lo + hi) / 2
        if (allNailed(mid)) hi = mid else lo = mid + 1
    }
    return lo
}
// endregion
