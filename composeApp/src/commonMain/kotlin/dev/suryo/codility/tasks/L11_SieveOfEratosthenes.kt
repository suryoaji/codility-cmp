package dev.suryo.codility.tasks

// region solution:CountSemiprimes
/**
 * Count semiprimes (products of two primes, not necessarily distinct) in each
 * range [P[k], Q[k]] up to N. Sieve smallest prime factors, mark semiprimes,
 * prefix-sum for O(1) queries. Time O(N log log N + M).
 */
fun countSemiprimes(N: Int, P: IntArray, Q: IntArray): IntArray {
    val smallest = IntArray(N + 1)
    var i = 2
    while (i.toLong() * i <= N) {
        if (smallest[i] == 0) {
            var k = i * i
            while (k <= N) {
                if (smallest[k] == 0) smallest[k] = i
                k += i
            }
        }
        i++
    }
    val prefix = IntArray(N + 1)
    for (x in 1..N) {
        val f = smallest[x]
        val semi = f != 0 && smallest[x / f] == 0 // x = f * prime
        prefix[x] = prefix[x - 1] + if (semi) 1 else 0
    }
    return IntArray(P.size) { prefix[Q[it]] - prefix[P[it] - 1] }
}
// endregion

// region solution:CountNonDivisible
/**
 * For each A[i], count elements of A that are not its divisors. Count value
 * occurrences, then sum occurrences over divisor pairs (d, v / d) of each
 * distinct value. Time O(N sqrt(max)) worst case, cached per value.
 */
fun countNonDivisible(A: IntArray): IntArray {
    val n = A.size
    val max = A.maxOrNull() ?: 0
    val occurrences = IntArray(max + 1)
    for (x in A) occurrences[x]++
    val divisorsCache = HashMap<Int, Int>()
    return IntArray(n) { i ->
        val v = A[i]
        val divisors = divisorsCache.getOrPut(v) {
            var count = 0
            var d = 1
            while (d * d <= v) {
                if (v % d == 0) {
                    count += occurrences[d]
                    if (d * d != v) count += occurrences[v / d]
                }
                d++
            }
            count
        }
        n - divisors
    }
}
// endregion
