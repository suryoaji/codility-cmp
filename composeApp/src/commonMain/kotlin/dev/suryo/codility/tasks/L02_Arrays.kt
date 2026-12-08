package dev.suryo.codility.tasks

// region solution:CyclicRotation
/**
 * Rotate A to the right K times. Element i lands at (i + K) % N,
 * so result[j] = A[(j - K) mod N]. Time O(N), space O(N).
 */
fun cyclicRotation(A: IntArray, K: Int): IntArray {
    val n = A.size
    if (n == 0) return A
    val k = K % n
    return IntArray(n) { j -> A[(j - k + n) % n] }
}
// endregion

// region solution:OddOccurrencesInArray
/**
 * Every value appears an even number of times except one.
 * x xor x = 0, so XOR of everything leaves the unpaired value. Time O(N), space O(1).
 */
fun oddOccurrencesInArray(A: IntArray): Int = A.fold(0) { acc, x -> acc xor x }
// endregion
