package dev.suryo.codility.tasks

// region solution:FrogRiverOne
/**
 * Leaf A[K] falls at position A[K] at second K. Earliest second when every
 * position 1..X is covered, or -1. Time O(N), space O(X).
 */
fun frogRiverOne(X: Int, A: IntArray): Int {
    val covered = BooleanArray(X + 1)
    var remaining = X
    for (second in A.indices) {
        val pos = A[second]
        if (pos in 1..X && !covered[pos]) {
            covered[pos] = true
            remaining--
            if (remaining == 0) return second
        }
    }
    return -1
}
// endregion

// region solution:PermCheck
/**
 * 1 if A is a permutation of 1..N, else 0.
 * Any value out of range or seen twice breaks it. Time O(N), space O(N).
 */
fun permCheck(A: IntArray): Int {
    val n = A.size
    val seen = BooleanArray(n + 1)
    for (x in A) {
        if (x !in 1..n || seen[x]) return 0
        seen[x] = true
    }
    return 1
}
// endregion

// region solution:MaxCounters
/**
 * N counters, ops: X in 1..N increments counter X; X = N+1 sets all to the max.
 * Lazy "max counter": remember a floor (base) instead of filling the array
 * each time, apply it on touch and once at the end. Time O(N + M), space O(N).
 */
fun maxCounters(N: Int, A: IntArray): IntArray {
    val counters = IntArray(N)
    var base = 0
    var max = 0
    for (op in A) {
        if (op in 1..N) {
            val i = op - 1
            if (counters[i] < base) counters[i] = base
            counters[i]++
            if (counters[i] > max) max = counters[i]
        } else if (op == N + 1) {
            base = max
        }
    }
    for (i in counters.indices) if (counters[i] < base) counters[i] = base
    return counters
}
// endregion

// region solution:MissingInteger
/**
 * Smallest positive integer (> 0) that does not occur in A.
 * The answer is always in 1..N+1 (pigeonhole), so values outside that range
 * can be ignored. Mark presence, then scan for the first gap. Time O(N), space O(N).
 */
fun missingInteger(A: IntArray): Int {
    val n = A.size
    val seen = BooleanArray(n + 2)
    for (x in A) {
        if (x in 1..n + 1) seen[x] = true
    }
    for (i in 1..n + 1) {
        if (!seen[i]) return i
    }
    return n + 1
}
// endregion
