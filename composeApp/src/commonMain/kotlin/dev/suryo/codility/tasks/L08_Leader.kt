package dev.suryo.codility.tasks

// region solution:Dominator
/**
 * Index of any element whose value occurs in more than half of A, or -1.
 * Boyer-Moore vote finds the only possible candidate, a second pass confirms.
 * Returns the first such index. Time O(N), space O(1).
 */
fun dominator(A: IntArray): Int {
    var candidate = 0
    var votes = 0
    for (x in A) {
        if (votes == 0) candidate = x
        votes += if (x == candidate) 1 else -1
    }
    val count = A.count { it == candidate }
    return if (count > A.size / 2) A.indexOf(candidate) else -1
}
// endregion

// region solution:EquiLeader
/**
 * Count split points S where A[0..S] and A[S+1..N-1] share the same leader.
 * Both halves can only share the overall leader, so track its count on the
 * left as we sweep. Time O(N), space O(1).
 */
fun equiLeader(A: IntArray): Int {
    val n = A.size
    var candidate = 0
    var votes = 0
    for (x in A) {
        if (votes == 0) candidate = x
        votes += if (x == candidate) 1 else -1
    }
    val total = A.count { it == candidate }
    if (total <= n / 2) return 0

    var left = 0
    var result = 0
    for (s in 0 until n - 1) {
        if (A[s] == candidate) left++
        val leftSize = s + 1
        val rightSize = n - leftSize
        if (left > leftSize / 2 && total - left > rightSize / 2) result++
    }
    return result
}
// endregion
