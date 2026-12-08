package dev.suryo.codility.tasks

private tailrec fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)

// region solution:ChocolatesByNumbers
/**
 * N chocolates in a circle; eat one, skip M, repeat until hitting an eaten
 * one. The walk returns to 0 after lcm(N, M) / M = N / gcd(N, M) steps.
 * Time O(log(N + M)).
 */
fun chocolatesByNumbers(N: Int, M: Int): Int = N / gcd(N, M)
// endregion

// region solution:CommonPrimeDivisors
/**
 * Count pairs (A[i], B[i]) with exactly the same set of prime divisors.
 * Every prime of a and b must divide g = gcd(a, b): repeatedly strip
 * gcd(x, g) from x; x must end at 1. Time O(Z * log^2(max)).
 */
fun commonPrimeDivisors(A: IntArray, B: IntArray): Int {
    fun onlyPrimesOf(x0: Int, g: Int): Boolean {
        var x = x0
        while (x != 1) {
            val d = gcd(x, g)
            if (d == 1) return false
            x /= d
        }
        return true
    }
    return A.indices.count { i ->
        val g = gcd(A[i], B[i])
        onlyPrimesOf(A[i], g) && onlyPrimesOf(B[i], g)
    }
}
// endregion
