package dev.suryo.codility.tasks

// region solution:NumberSolitaire
/**
 * Start on square 0, end on N-1, each move throws a die (1..6 forward).
 * Maximise the sum of visited squares. dp[i] = A[i] + max(dp[i-6..i-1]).
 * Time O(6N).
 */
fun numberSolitaire(A: IntArray): Int {
    val dp = IntArray(A.size)
    dp[0] = A[0]
    for (i in 1 until A.size) {
        var best = Int.MIN_VALUE
        for (d in 1..6) if (i - d >= 0) best = maxOf(best, dp[i - d])
        dp[i] = A[i] + best
    }
    return dp.last()
}
// endregion

// region solution:MinAbsSum
/**
 * Choose a sign for every element to minimise |sum|. Values are at most 100,
 * so count them and run a bounded knapsack over reachable sums up to total/2;
 * dp[s] holds how many copies of the current value are still free. Time O(S * 100).
 */
fun minAbsSum(A: IntArray): Int {
    val counts = IntArray(101)
    var total = 0
    for (x in A) {
        val v = kotlin.math.abs(x)
        counts[v]++
        total += v
    }
    val dp = IntArray(total / 2 + 1) { -1 }
    dp[0] = 0
    for (v in 1..100) {
        if (counts[v] == 0) continue
        for (s in dp.indices) {
            dp[s] = when {
                dp[s] >= 0 -> counts[v]
                s >= v && dp[s - v] > 0 -> dp[s - v] - 1
                else -> -1
            }
        }
    }
    val best = dp.indices.last { dp[it] >= 0 }
    return total - 2 * best
}
// endregion
