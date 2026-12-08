package dev.suryo.codility.tasks

// region solution:PassingCars
/**
 * 0 = car going east, 1 = car going west. Count pairs (P < Q) with A[P] = 0
 * and A[Q] = 1. Each westbound car passes every eastbound car before it.
 * Return -1 above 1,000,000,000. Time O(N), space O(1).
 */
fun passingCars(A: IntArray): Int {
    var east = 0L
    var pairs = 0L
    for (car in A) {
        if (car == 0) {
            east++
        } else {
            pairs += east
            if (pairs > 1_000_000_000) return -1
        }
    }
    return pairs.toInt()
}
// endregion

// region solution:CountDiv
/**
 * How many integers in A..B are divisible by K. Multiples up to B minus
 * multiples below A: B/K - (A-1)/K, written to stay correct for A = 0. Time O(1).
 */
fun countDiv(A: Int, B: Int, K: Int): Int = B / K - A / K + if (A % K == 0) 1 else 0
// endregion

// region solution:GenomicRangeQuery
/**
 * DNA S over A, C, G, T with impacts 1..4. For each query [P[i], Q[i]] return
 * the minimal impact inside. Prefix counts per nucleotide answer each query
 * in O(1). Time O(N + M), space O(N).
 */
fun genomicRangeQuery(S: String, P: IntArray, Q: IntArray): IntArray {
    val n = S.length
    val prefix = Array(3) { IntArray(n + 1) } // A, C, G; T is the fallback
    for (i in 0 until n) {
        for (k in 0 until 3) prefix[k][i + 1] = prefix[k][i]
        when (S[i]) {
            'A' -> prefix[0][i + 1]++
            'C' -> prefix[1][i + 1]++
            'G' -> prefix[2][i + 1]++
        }
    }
    return IntArray(P.size) { q ->
        val from = P[q]
        val to = Q[q] + 1
        (0 until 3).firstOrNull { k -> prefix[k][to] - prefix[k][from] > 0 }?.plus(1) ?: 4
    }
}
// endregion

// region solution:MinAvgTwoSlice
/**
 * Starting index of the slice (length >= 2) with minimal average; smallest
 * index on ties. Any longer slice splits into parts of length 2 or 3 whose
 * average is no larger, so only those need checking. Averages compared as
 * sums scaled to a common denominator of 6. Time O(N).
 */
fun minAvgTwoSlice(A: IntArray): Int {
    var best = Long.MAX_VALUE
    var bestIndex = 0
    for (i in 0 until A.size - 1) {
        val two = (A[i].toLong() + A[i + 1]) * 3
        if (two < best) { best = two; bestIndex = i }
        if (i + 2 < A.size) {
            val three = (A[i].toLong() + A[i + 1] + A[i + 2]) * 2
            if (three < best) { best = three; bestIndex = i }
        }
    }
    return bestIndex
}
// endregion
