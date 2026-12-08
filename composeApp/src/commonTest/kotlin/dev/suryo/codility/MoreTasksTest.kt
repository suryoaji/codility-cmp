package dev.suryo.codility

import dev.suryo.codility.tasks.absDistinct
import dev.suryo.codility.tasks.chocolatesByNumbers
import dev.suryo.codility.tasks.commonPrimeDivisors
import dev.suryo.codility.tasks.countDiv
import dev.suryo.codility.tasks.countSemiprimes
import dev.suryo.codility.tasks.countTriangles
import dev.suryo.codility.tasks.fibFrog
import dev.suryo.codility.tasks.fish
import dev.suryo.codility.tasks.genomicRangeQuery
import dev.suryo.codility.tasks.maxDoubleSliceSum
import dev.suryo.codility.tasks.maxNonoverlappingSegments
import dev.suryo.codility.tasks.minAbsSumOfTwo
import dev.suryo.codility.tasks.minAvgTwoSlice
import dev.suryo.codility.tasks.minMaxDivision
import dev.suryo.codility.tasks.minPerimeterRectangle
import dev.suryo.codility.tasks.nesting
import dev.suryo.codility.tasks.numberOfDiscIntersections
import dev.suryo.codility.tasks.numberSolitaire
import dev.suryo.codility.tasks.stoneWall
import dev.suryo.codility.tasks.tieRopes
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class MoreTaskExamplesTest {
    @Test fun prefixSums() {
        assertEquals(3, countDiv(6, 11, 2))
        assertEquals(1, countDiv(0, 0, 11))
        assertEquals(2_000_000_001, countDiv(0, 2_000_000_000, 1))
        assertEquals(20, countDiv(11, 345, 17))
        assertContentEquals(intArrayOf(2, 4, 1), genomicRangeQuery("CAGCCTA", intArrayOf(2, 5, 0), intArrayOf(4, 5, 6)))
        assertEquals(1, minAvgTwoSlice(intArrayOf(4, 2, 2, 5, 1, 5, 8)))
        assertEquals(2, minAvgTwoSlice(intArrayOf(-3, -5, -8, -4, -10)))
    }

    @Test fun sortingAndStacks() {
        assertEquals(11, numberOfDiscIntersections(intArrayOf(1, 5, 2, 1, 4, 0)))
        assertEquals(0, numberOfDiscIntersections(intArrayOf(0, 0)))
        assertEquals(1, numberOfDiscIntersections(intArrayOf(1, 1)))
        assertEquals(1, numberOfDiscIntersections(intArrayOf(1, 2147483647)))
        assertEquals(-1, numberOfDiscIntersections(IntArray(100_000) { 1_000_000 }))
        assertEquals(2, fish(intArrayOf(4, 3, 2, 1, 5), intArrayOf(0, 1, 0, 0, 0)))
        assertEquals(1, fish(intArrayOf(1, 2), intArrayOf(1, 0)))
        assertEquals(1, nesting("(()(())())"))
        assertEquals(0, nesting("())"))
        assertEquals(1, nesting(""))
        assertEquals(7, stoneWall(intArrayOf(8, 8, 5, 7, 9, 8, 7, 4, 8)))
        assertEquals(3, stoneWall(intArrayOf(1, 2, 3, 2, 1)))
    }

    @Test fun slicesAndNumbers() {
        assertEquals(17, maxDoubleSliceSum(intArrayOf(3, 2, 6, -1, 4, 5, -1, 2)))
        assertEquals(0, maxDoubleSliceSum(intArrayOf(5, 5, 5)))
        assertEquals(22, minPerimeterRectangle(30))
        assertEquals(4, minPerimeterRectangle(1))
        assertEquals(126_500, minPerimeterRectangle(1_000_000_000))
        assertContentEquals(intArrayOf(10, 4, 0), countSemiprimes(26, intArrayOf(1, 4, 16), intArrayOf(26, 10, 20)))
        assertEquals(5, chocolatesByNumbers(10, 4))
        assertEquals(1_000_000_000, chocolatesByNumbers(1_000_000_000, 1))
        assertEquals(1, commonPrimeDivisors(intArrayOf(15, 10, 3), intArrayOf(75, 30, 5)))
        assertEquals(1, commonPrimeDivisors(intArrayOf(1), intArrayOf(1)))
    }

    @Test fun laterLessons() {
        assertEquals(3, fibFrog(intArrayOf(0, 0, 0, 1, 1, 0, 1, 0, 0, 0, 0)))
        assertEquals(1, fibFrog(intArrayOf()))
        assertEquals(-1, fibFrog(intArrayOf(0, 0, 0, 0, 0, 0)))
        assertEquals(6, minMaxDivision(3, 5, intArrayOf(2, 1, 5, 1, 2, 2, 2)))
        assertEquals(8, minMaxDivision(1, 10, intArrayOf(5, 3)))
        assertEquals(3, minMaxDivision(5, 3, intArrayOf(3, 3)))
        assertEquals(5, absDistinct(intArrayOf(-5, -3, -1, 0, 3, 6)))
        assertEquals(2, absDistinct(intArrayOf(Int.MIN_VALUE, Int.MAX_VALUE)))
        assertEquals(4, countTriangles(intArrayOf(10, 2, 5, 1, 8, 12)))
        assertEquals(1, minAbsSumOfTwo(intArrayOf(1, 4, -3)))
        assertEquals(3, minAbsSumOfTwo(intArrayOf(-8, 4, 5, -10, 3)))
        assertEquals(14, minAbsSumOfTwo(intArrayOf(7)))
        assertEquals(3, maxNonoverlappingSegments(intArrayOf(1, 3, 7, 9, 9), intArrayOf(5, 6, 8, 9, 10)))
        assertEquals(0, maxNonoverlappingSegments(intArrayOf(), intArrayOf()))
        assertEquals(3, tieRopes(4, intArrayOf(1, 2, 3, 4, 1, 1, 3)))
        assertEquals(8, numberSolitaire(intArrayOf(1, -2, 0, 9, -1, -2)))
        assertEquals(-11, numberSolitaire(intArrayOf(-1, -9, -9, -9, -9, -9, -9, -1))) // a 7-jump is impossible
    }
}

class MoreBruteForceTest {
    private val rnd = Random(17)

    private fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)

    @Test fun countDiv() = repeat(1000) {
        val a = rnd.nextInt(0, 60)
        val b = rnd.nextInt(a, 120)
        val k = rnd.nextInt(1, 15)
        assertEquals((a..b).count { it % k == 0 }, countDiv(a, b, k), "$a $b $k")
    }

    @Test fun genomicRangeQuery() = repeat(300) {
        val s = CharArray(rnd.nextInt(1, 12)) { "ACGT"[rnd.nextInt(4)] }.concatToString()
        val p = IntArray(5) { rnd.nextInt(s.length) }
        val q = IntArray(5) { rnd.nextInt(p[it], s.length) }
        val expected = IntArray(5) { i -> s.substring(p[i], q[i] + 1).minOf { "ACGT".indexOf(it) + 1 } }
        assertContentEquals(expected, genomicRangeQuery(s, p, q), s)
    }

    @Test fun minAvgTwoSlice() = repeat(400) {
        val a = rnd.intArray(2..10, -10..10)
        var bestNum = 0L
        var bestDen = 1L
        var bestP = -1
        for (p in a.indices) for (q in p + 1 until a.size) {
            val num = (p..q).sumOf { a[it].toLong() }
            val den = (q - p + 1).toLong()
            if (bestP == -1 || num * bestDen < bestNum * den) { bestNum = num; bestDen = den; bestP = p }
        }
        assertEquals(bestP, minAvgTwoSlice(a), a.show())
    }

    @Test fun discs() = repeat(400) {
        val a = rnd.intArray(0..10, 0..5)
        var count = 0
        for (i in a.indices) for (j in i + 1 until a.size) if (j - i <= a[i] + a[j]) count++
        assertEquals(count, numberOfDiscIntersections(a), a.show())
    }

    @Test fun fish() = repeat(400) {
        val n = rnd.nextInt(1, 9)
        val a = (1..20).shuffled(rnd).take(n).toIntArray()
        val b = rnd.intArray(n..n, 0..1)
        // Simulate: repeatedly resolve the first downstream-then-upstream adjacent pair.
        val alive = a.indices.toMutableList()
        while (true) {
            val k = (0 until alive.size - 1).firstOrNull { b[alive[it]] == 1 && b[alive[it + 1]] == 0 } ?: break
            if (a[alive[k]] > a[alive[k + 1]]) alive.removeAt(k + 1) else alive.removeAt(k)
        }
        assertEquals(alive.size, fish(a, b), "${a.show()} ${b.show()}")
    }

    @Test fun nesting() = repeat(1000) {
        val s = CharArray(rnd.nextInt(0, 10)) { if (rnd.nextBoolean()) '(' else ')' }.concatToString()
        var t = s
        while ("()" in t) t = t.replace("()", "")
        assertEquals(if (t.isEmpty()) 1 else 0, nesting(s), s)
    }

    @Test fun stoneWall() = repeat(400) {
        val h = rnd.intArray(1..10, 1..5)
        fun blocks(xs: List<Int>): Int {
            if (xs.isEmpty()) return 0
            val m = xs.min()
            var total = 1
            var seg = mutableListOf<Int>()
            for (x in xs + m) {
                if (x == m) { total += blocks(seg); seg = mutableListOf() } else seg += x
            }
            return total
        }
        assertEquals(blocks(h.toList()), stoneWall(h), h.show())
    }

    @Test fun maxDoubleSliceSum() = repeat(300) {
        val a = rnd.intArray(3..9, -10..10)
        var best = Int.MIN_VALUE
        for (x in a.indices) for (y in x + 1 until a.size) for (z in y + 1 until a.size) {
            best = maxOf(best, (x + 1 until y).sumOf { a[it] } + (y + 1 until z).sumOf { a[it] })
        }
        assertEquals(best, maxDoubleSliceSum(a), a.show())
    }

    @Test fun numberTheory() {
        for (n in 1..500) {
            assertEquals((1..n).filter { n % it == 0 }.minOf { 2 * (it + n / it) }, minPerimeterRectangle(n), "N=$n")
        }
        fun primeFactors(x0: Int): List<Int> {
            var x = x0
            val f = mutableListOf<Int>()
            var d = 2
            while (x > 1) { while (x % d == 0) { f += d; x /= d }; d++ }
            return f
        }
        val n = 300
        val semis = (1..n).map { primeFactors(it).size == 2 }
        repeat(100) {
            val p = rnd.nextInt(1, n + 1)
            val q = rnd.nextInt(p, n + 1)
            assertEquals((p..q).count { semis[it - 1] }, countSemiprimes(n, intArrayOf(p), intArrayOf(q))[0], "$p..$q")
        }
        repeat(300) {
            val nn = rnd.nextInt(1, 40)
            val m = rnd.nextInt(1, 40)
            val eaten = mutableSetOf<Int>()
            var at = 0
            while (eaten.add(at)) at = (at + m) % nn
            assertEquals(eaten.size, chocolatesByNumbers(nn, m), "$nn $m")
        }
        repeat(300) {
            val a = rnd.nextInt(1, 200)
            val b = rnd.nextInt(1, 200)
            val same = primeFactors(a).toSet() == primeFactors(b).toSet()
            assertEquals(if (same) 1 else 0, commonPrimeDivisors(intArrayOf(a), intArrayOf(b)), "$a $b")
        }
        assertEquals(1, gcd(1, 1))
    }

    @Test fun fibFrog() = repeat(400) {
        val a = rnd.intArray(0..14, 0..1)
        val n = a.size
        val fibs = generateSequence(1 to 2) { (x, y) -> y to x + y }.map { it.first }.takeWhile { it <= n + 1 }.toList()
        val inf = Int.MAX_VALUE
        val dp = IntArray(n + 2) { inf } // dp[p + 1]
        dp[0] = 0
        for (i in 1..n + 1) {
            if (i <= n && a[i - 1] == 0) continue
            for (f in fibs) if (i - f >= 0 && dp[i - f] != inf) dp[i] = minOf(dp[i], dp[i - f] + 1)
        }
        assertEquals(if (dp[n + 1] == inf) -1 else dp[n + 1], fibFrog(a), a.show())
    }

    @Test fun minMaxDivision() = repeat(300) {
        val a = rnd.intArray(1..7, 0..6)
        val k = rnd.nextInt(1, 4)
        fun best(from: Int, blocks: Int): Int =
            if (blocks == 1) (from until a.size).sumOf { a[it] }
            else (from..a.size).minOf { cut -> maxOf((from until cut).sumOf { a[it] }, best(cut, blocks - 1)) }
        assertEquals(best(0, k), minMaxDivision(k, 6, a), "K=$k ${a.show()}")
    }

    @Test fun caterpillar() = repeat(400) {
        val a = rnd.intArray(1..9, -8..8)
        assertEquals(a.map { abs(it) }.toSet().size, absDistinct(a.sortedArray()), a.show())
        var minAbs = Int.MAX_VALUE
        for (p in a.indices) for (q in p until a.size) minAbs = minOf(minAbs, abs(a[p] + a[q]))
        assertEquals(minAbs, minAbsSumOfTwo(a), a.show())
        val pos = rnd.intArray(0..8, 1..15)
        var tri = 0
        for (p in pos.indices) for (q in p + 1 until pos.size) for (r in q + 1 until pos.size) {
            if (pos[p] + pos[q] > pos[r] && pos[q] + pos[r] > pos[p] && pos[r] + pos[p] > pos[q]) tri++
        }
        assertEquals(tri, countTriangles(pos), pos.show())
    }

    @Test fun greedy() = repeat(300) {
        val n = rnd.nextInt(0, 9)
        val b = rnd.intArray(n..n, 0..15).sortedArray()
        val a = IntArray(n) { rnd.nextInt(maxOf(0, b[it] - 5), b[it] + 1) }
        var best = 0
        for (mask in 0 until (1 shl n)) {
            val chosen = (0 until n).filter { mask shr it and 1 == 1 }
            val ok = chosen.all { i -> chosen.all { j -> i == j || a[j] > b[i] || a[i] > b[j] } }
            if (ok) best = maxOf(best, chosen.size)
        }
        assertEquals(best, maxNonoverlappingSegments(a, b), "${a.show()} ${b.show()}")

        // TieRopes: best partition of a prefix into segments, each counted if sum >= K.
        val ropes = rnd.intArray(1..8, 1..6)
        val k = rnd.nextInt(1, 12)
        val dp = IntArray(ropes.size + 1)
        for (i in 1..ropes.size) {
            dp[i] = dp[i - 1]
            var sum = 0
            for (j in i downTo 1) {
                sum += ropes[j - 1]
                if (sum >= k) dp[i] = maxOf(dp[i], dp[j - 1] + 1)
            }
        }
        assertEquals(dp[ropes.size], tieRopes(k, ropes), "K=$k ${ropes.show()}")
    }

    @Test fun numberSolitaire() = repeat(300) {
        val a = rnd.intArray(2..9, -9..9)
        fun best(i: Int): Int = if (i == a.size - 1) a[i] else a[i] + (1..6).filter { i + it < a.size }.maxOf { best(i + it) }
        assertEquals(best(0), numberSolitaire(a), a.show())
    }
}
