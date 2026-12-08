package dev.suryo.codility.tasks

// region solution:CountFactors
/**
 * Number of divisors of N. Divisors come in pairs (i, N / i) with i <= sqrt(N);
 * a perfect square counts its root once. Time O(sqrt N).
 */
fun countFactors(N: Int): Int {
    var count = 0
    var i = 1L
    while (i * i < N) {
        if (N % i == 0L) count += 2
        i++
    }
    if (i * i == N.toLong()) count++
    return count
}
// endregion

// region solution:MinPerimeterRectangle
/**
 * Minimal perimeter of an integer rectangle with area N. Try every divisor
 * pair (i, N / i) with i <= sqrt(N). Time O(sqrt N).
 */
fun minPerimeterRectangle(N: Int): Int {
    var best = Int.MAX_VALUE
    var i = 1L
    while (i * i <= N) {
        if (N % i == 0L) best = minOf(best, (2 * (i + N / i)).toInt())
        i++
    }
    return best
}
// endregion

// region solution:Peaks
/**
 * A peak is A[P] with A[P-1] < A[P] > A[P+1]. Split A into the most
 * equal-sized blocks so every block holds a peak; return the block count
 * (0 if there are no peaks). Prefix peak counts make each check O(N / size).
 * Time O(N log log N).
 */
fun peaks(A: IntArray): Int {
    val n = A.size
    val prefix = IntArray(n + 1)
    for (i in 0 until n) {
        val peak = i in 1 until n - 1 && A[i - 1] < A[i] && A[i] > A[i + 1]
        prefix[i + 1] = prefix[i] + if (peak) 1 else 0
    }
    if (prefix[n] == 0) return 0
    for (size in 1..n) {
        if (n % size != 0) continue
        var ok = true
        var start = 0
        while (start < n && ok) {
            if (prefix[start + size] - prefix[start] == 0) ok = false
            start += size
        }
        if (ok) return n / size
    }
    return 0
}
// endregion

// region solution:Flags
/**
 * Set flags on peaks so any two flags are at least K apart, where K is the
 * number of flags. Return the maximum K. Feasibility is monotone in K, so
 * binary search K with a greedy placement check. Time O(N log N).
 */
fun flags(A: IntArray): Int {
    val peaks = (1 until A.size - 1).filter { A[it - 1] < A[it] && A[it] > A[it + 1] }
    if (peaks.isEmpty()) return 0
    fun canPlace(k: Int): Boolean {
        var placed = 1
        var last = peaks[0]
        for (p in peaks) {
            if (p - last >= k) {
                placed++
                last = p
                if (placed >= k) return true
            }
        }
        return placed >= k
    }
    var lo = 1
    var hi = peaks.size
    while (lo < hi) {
        val mid = (lo + hi + 1) / 2
        if (canPlace(mid)) lo = mid else hi = mid - 1
    }
    return lo
}
// endregion
