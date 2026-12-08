package dev.suryo.codility

import dev.suryo.codility.tasks.arrayInversionCount
import dev.suryo.codility.tasks.countDistinctSlices
import dev.suryo.codility.tasks.countNonDivisible
import dev.suryo.codility.tasks.flags
import dev.suryo.codility.tasks.ladder
import dev.suryo.codility.tasks.minAbsSum
import dev.suryo.codility.tasks.nailingPlanks
import dev.suryo.codility.tasks.peaks
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class HarderTasksTest {
    private val rnd = Random(99)

    @Test fun examples() {
        assertEquals(3, peaks(intArrayOf(1, 2, 3, 4, 3, 4, 1, 2, 3, 4, 6, 2)))
        assertEquals(0, peaks(intArrayOf(1, 1, 1)))
        assertEquals(3, flags(intArrayOf(1, 5, 3, 4, 3, 4, 1, 2, 3, 4, 6, 2)))
        assertEquals(0, flags(intArrayOf(1, 1)))
        assertContentEquals(intArrayOf(2, 4, 3, 2, 0), countNonDivisible(intArrayOf(3, 1, 2, 3, 6)))
        assertContentEquals(intArrayOf(5, 1, 8, 0, 1), ladder(intArrayOf(4, 4, 5, 5, 1), intArrayOf(3, 2, 4, 3, 1)))
        assertEquals(4, nailingPlanks(intArrayOf(1, 4, 5, 8), intArrayOf(4, 5, 9, 10), intArrayOf(4, 6, 7, 10, 2)))
        assertEquals(-1, nailingPlanks(intArrayOf(2), intArrayOf(2), intArrayOf(1)))
        assertEquals(9, countDistinctSlices(6, intArrayOf(3, 4, 5, 5, 2)))
        assertEquals(0, minAbsSum(intArrayOf(1, 5, 2, -2)))
        assertEquals(0, minAbsSum(intArrayOf()))
        assertEquals(4, arrayInversionCount(intArrayOf(-1, 6, 3, 4, 7, 4)))
        assertEquals(-1, arrayInversionCount(IntArray(100_000) { 100_000 - it }))
    }

    private fun peakIdx(a: IntArray) = (1 until a.size - 1).filter { a[it - 1] < a[it] && a[it] > a[it + 1] }

    @Test fun peaksAndFlagsBrute() = repeat(400) {
        val a = rnd.intArray(1..14, 1..5)
        val p = peakIdx(a)
        val bestBlocks = (1..a.size).filter { a.size % it == 0 }
            .filter { k -> val size = a.size / k; (0 until k).all { b -> p.any { it in b * size until (b + 1) * size } } }
            .maxOrNull() ?: 0
        assertEquals(if (p.isEmpty()) 0 else bestBlocks, peaks(a), a.show())
        // Flags: try every subset of peaks.
        var best = 0
        for (mask in 0 until (1 shl p.size)) {
            val chosen = p.indices.filter { mask shr it and 1 == 1 }.map { p[it] }
            val k = chosen.size
            if (chosen.zipWithNext().all { (x, y) -> y - x >= k }) best = maxOf(best, k)
        }
        assertEquals(best, flags(a), a.show())
    }

    @Test fun countNonDivisibleBrute() = repeat(300) {
        val a = rnd.intArray(1..10, 1..12)
        val expected = IntArray(a.size) { i -> a.count { a[i] % it != 0 } }
        assertContentEquals(expected, countNonDivisible(a), a.show())
    }

    @Test fun ladderBrute() {
        fun ways(n: Int): Long = if (n <= 1) 1 else ways(n - 1) + ways(n - 2)
        for (n in 1..25) for (b in 1..30) {
            assertEquals((ways(n) % (1L shl b)).toInt(), ladder(intArrayOf(n), intArrayOf(b))[0], "n=$n b=$b")
        }
    }

    @Test fun nailingPlanksBrute() = repeat(300) {
        val n = rnd.nextInt(1, 5)
        val a = IntArray(n) { rnd.nextInt(1, 9) }
        val b = IntArray(n) { rnd.nextInt(a[it], a[it] + 4) }
        val c = rnd.intArray(1..6, 1..12)
        val expected = (1..c.size).firstOrNull { k -> a.indices.all { i -> c.take(k).any { it in a[i]..b[i] } } } ?: -1
        assertEquals(expected, nailingPlanks(a, b, c), "${a.show()} ${b.show()} ${c.show()}")
    }

    @Test fun distinctSlicesBrute() = repeat(300) {
        val a = rnd.intArray(1..10, 0..4)
        var count = 0
        for (p in a.indices) for (q in p until a.size) if (a.slice(p..q).toSet().size == q - p + 1) count++
        assertEquals(count, countDistinctSlices(4, a), a.show())
    }

    @Test fun minAbsSumBrute() = repeat(300) {
        val a = rnd.intArray(0..10, -9..9)
        var best = Int.MAX_VALUE
        for (mask in 0 until (1 shl a.size)) {
            best = minOf(best, abs(a.indices.sumOf { if (mask shr it and 1 == 1) a[it] else -a[it] }))
        }
        assertEquals(if (a.isEmpty()) 0 else best, minAbsSum(a), a.show())
    }

    @Test fun inversionsBrute() = repeat(300) {
        val a = rnd.intArray(0..12, -5..5)
        var count = 0
        for (p in a.indices) for (q in p + 1 until a.size) if (a[q] < a[p]) count++
        assertEquals(count, arrayInversionCount(a), a.show())
    }
}
