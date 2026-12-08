package dev.suryo.codility.tasks

// region solution:FibFrog
/**
 * Frog crosses from -1 to N, landing only on leaves (A[i] = 1), jumping
 * Fibonacci distances. Fewest jumps or -1. BFS over positions with ~26
 * possible jump sizes. Time O(N log N).
 */
fun fibFrog(A: IntArray): Int {
    val n = A.size
    val fibs = mutableListOf(1, 2)
    while (fibs.last() <= n + 1) fibs += fibs[fibs.size - 1] + fibs[fibs.size - 2]
    // Index p + 1 for position p, so -1 -> 0 and the far bank N -> n + 1.
    val dist = IntArray(n + 2) { -1 }
    val queue = ArrayDeque<Int>()
    dist[0] = 0
    queue.addLast(0)
    while (queue.isNotEmpty()) {
        val at = queue.removeFirst()
        for (f in fibs) {
            val next = at + f
            if (next > n + 1) break
            if (next == n + 1) return dist[at] + 1
            if (A[next - 1] == 1 && dist[next] == -1) {
                dist[next] = dist[at] + 1
                queue.addLast(next)
            }
        }
    }
    return -1
}
// endregion

// region solution:Ladder
/**
 * Climbing A[i] rungs with steps of 1 or 2 has Fib(A[i] + 1) ways. Return each
 * count modulo 2^B[i]. Precompute Fibonacci modulo 2^30 once, then mask.
 * Time O(L + N).
 */
fun ladder(A: IntArray, B: IntArray): IntArray {
    val limit = (A.maxOrNull() ?: 0) + 2
    val mod = (1 shl 30) - 1
    val fib = IntArray(limit + 1)
    fib[1] = 1
    for (i in 2..limit) fib[i] = (fib[i - 1] + fib[i - 2]) and mod
    return IntArray(A.size) { fib[A[it] + 1] and ((1 shl B[it]) - 1) }
}
// endregion
