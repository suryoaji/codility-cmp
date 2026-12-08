package dev.suryo.codility.tasks

// region solution:ArrayInversionCount
/**
 * Count pairs P < Q with A[Q] < A[P], or -1 above 1,000,000,000. Merge sort:
 * when the right half's element wins, it jumps every element left in the left
 * half. Time O(N log N).
 */
fun arrayInversionCount(A: IntArray): Int {
    val a = A.copyOf()
    val buffer = IntArray(a.size)
    fun sort(lo: Int, hi: Int): Long {
        if (hi - lo < 2) return 0
        val mid = (lo + hi) / 2
        var count = sort(lo, mid) + sort(mid, hi)
        var i = lo
        var j = mid
        var k = lo
        while (i < mid || j < hi) {
            if (j >= hi || (i < mid && a[i] <= a[j])) {
                buffer[k++] = a[i++]
            } else {
                count += mid - i
                buffer[k++] = a[j++]
            }
        }
        for (p in lo until hi) a[p] = buffer[p]
        return count
    }
    val total = sort(0, a.size)
    return if (total > 1_000_000_000) -1 else total.toInt()
}
// endregion
