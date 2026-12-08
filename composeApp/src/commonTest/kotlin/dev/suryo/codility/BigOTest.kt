package dev.suryo.codility

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.test.hasTestTag
import dev.suryo.codility.bigo.BIGO_LESSONS
import dev.suryo.codility.bigo.BIGO_SNIPPETS
import dev.suryo.codility.bigo.Complexity
import dev.suryo.codility.bigo.Ops
import dev.suryo.codility.bigo.binarySearch
import dev.suryo.codility.bigo.countEqualPairsHash
import dev.suryo.codility.bigo.countEqualPairsNaive
import dev.suryo.codility.bigo.formatSteps
import dev.suryo.codility.bigo.insertionSort
import dev.suryo.codility.bigo.linearSearch
import dev.suryo.codility.bigo.maxValue
import dev.suryo.codility.bigo.measure
import dev.suryo.codility.bigo.mergeSort
import dev.suryo.codility.bigo.minPlusMaxTwoPasses
import dev.suryo.codility.bigo.missingIntegerBrute
import dev.suryo.codility.bigo.missingIntegerSorted
import dev.suryo.codility.bigo.missingIntegerTable
import dev.suryo.codility.bigo.subsetSumCount
import dev.suryo.codility.bigo.subsetSumCountDp
import dev.suryo.codility.bigo.sumAll
import dev.suryo.codility.bigo.sumAllPairs
import dev.suryo.codility.bigo.sumToNFormula
import dev.suryo.codility.bigo.sumToNLoop
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The step counts are exact, so each lesson's claim can be asserted as a formula. */
class BigOStepsTest {
    private fun steps(block: (Ops) -> Unit): Long = Ops().also(block).count

    private fun log2Floor(n: Int) = 31 - n.countLeadingZeroBits()

    @Test fun introCounts() {
        val a = IntArray(50) { it - 20 }
        assertEquals(50, steps { assertEquals(a.sum().toLong(), sumAll(a, it)) })
        assertEquals(2500, steps { assertEquals(a.sum().toLong() * a.sum(), sumAllPairs(a, it)) })
    }

    @Test fun constantVersusLinear() {
        for (n in listOf(0, 1, 16, 1000, 65_536)) {
            val expected = n.toLong() * (n + 1) / 2
            assertEquals(1, steps { assertEquals(expected, sumToNFormula(n, it)) })
            assertEquals(n.toLong(), steps { assertEquals(expected, sumToNLoop(n, it)) })
        }
    }

    @Test fun binarySearchIsLogarithmic() {
        for (n in listOf(1, 2, 16, 1000, 65_536)) {
            val a = IntArray(n) { 2 * it }
            val miss = 2 * n - 1
            assertEquals(log2Floor(n) + 1L, steps { assertEquals(-1, binarySearch(a, miss, it)) }, "n=$n")
            assertEquals(n.toLong(), steps { assertEquals(-1, linearSearch(a, miss, it)) })
            val ops = Ops()
            for (i in 0 until n step maxOf(1, n / 7)) assertEquals(i, binarySearch(a, 2 * i, ops))
        }
    }

    @Test fun linearConstantsDropped() {
        val a = randomArray(1000)
        assertEquals(1000, steps { assertEquals(a.max(), maxValue(a, it)) })
        assertEquals(2000, steps { assertEquals(a.min() + a.max(), minPlusMaxTwoPasses(a, it)) })
    }

    @Test fun sortingSteps() {
        for (k in 0..12) {
            val n = 1 shl k
            val a = randomArray(n)
            assertEquals(n.toLong() * k, steps { assertContentEquals(a.sortedArray(), mergeSort(a, it)) }, "n=$n")
            val ins = steps { assertContentEquals(a.sortedArray(), insertionSort(a, it)) }
            assertTrue(ins >= n - 1L && ins <= n.toLong() * n, "insertion n=$n steps=$ins")
        }
        // Reversed input is insertion sort's worst case: (n-1) + n(n-1)/2.
        val rev = IntArray(100) { 100 - it }
        assertEquals(99L + 100 * 99 / 2, steps { insertionSort(rev, it) })
    }

    @Test fun pairCounting() {
        val r = Random(5)
        repeat(50) {
            val a = IntArray(r.nextInt(0, 60)) { r.nextInt(0, 6) }
            val expected = a.toList().groupingBy { it }.eachCount().values.sumOf { c -> c.toLong() * (c - 1) / 2 }
            val n = a.size.toLong()
            assertEquals(n * (n - 1) / 2, steps { assertEquals(expected, countEqualPairsNaive(a, it)) })
            assertEquals(n, steps { assertEquals(expected, countEqualPairsHash(a, it)) })
        }
    }

    @Test fun subsetsAreExponential() {
        for (n in 0..16) {
            val a = IntArray(n) { (it * 7) % 9 + 1 }
            val target = a.sum() / 2
            var brute = 0L
            assertEquals(1L shl n, steps { brute = subsetSumCount(a, target, it) }, "n=$n")
            assertEquals(brute, subsetSumCountDp(a, target, Ops()))
        }
    }

    @Test fun missingIntegerThreeWaysAgree() {
        val r = Random(9)
        repeat(200) {
            val a = IntArray(r.nextInt(1, 40)) { r.nextInt(-3, 45) }
            val set = a.toSet()
            val expected = generateSequence(1) { it + 1 }.first { it !in set }
            assertEquals(expected, missingIntegerBrute(a, Ops()), a.show())
            assertEquals(expected, missingIntegerSorted(a, Ops()), a.show())
            assertEquals(expected, missingIntegerTable(a, Ops()), a.show())
        }
        val perm = (1..1000).shuffled(Random(1)).toIntArray()
        val brute = steps { assertEquals(1001, missingIntegerBrute(perm, it)) }
        val table = steps { assertEquals(1001, missingIntegerTable(perm, it)) }
        assertTrue(brute > 1000L * 1000 / 4, "brute $brute")
        assertEquals(2001L, table)
    }

    @Test fun everyLessonMeasuresAndGrowsAsClaimed() {
        for (lesson in BIGO_LESSONS) {
            val rows = measure(lesson)
            assertEquals(lesson.sizes, rows.map { it.n })
            val series = rows.first().steps.indices
            for (s in series) {
                val values = rows.map { it.steps[s] }
                assertTrue(values.zipWithNext().all { (x, y) -> y >= x }, "${lesson.id}[$s] not monotone: $values")
            }
        }
        // The headline claim per lesson, checked on the measured last-row growth factor.
        fun factor(id: String, series: Int): Double {
            val rows = measure(BIGO_LESSONS.first { it.id == id })
            return rows.last().steps[series] / rows[rows.size - 2].steps[series]
        }
        assertEquals(1.0, factor("Constant", 0))
        assertEquals(4.0, factor("Constant", 1))          // n ×4
        assertEquals(4.0, factor("Linear", 0))
        assertEquals(4.0, factor("Linear", 1))
        assertEquals(17.0 / 15.0, factor("Logarithmic", 0), 1e-9) // 15 → 17 steps: only +2
        assertTrue(factor("Quadratic", 0) in 3.9..4.1)   // n ×2 → ×4
        assertEquals(2.0, factor("Quadratic", 1))        // hash: ×2
        assertEquals(4.0, factor("Exponential", 0))      // n + 2 → ×4
        assertTrue(factor("Linearithmic", 1) > 3.5)      // insertion ~×4
        assertTrue(factor("Linearithmic", 0) in 2.0..2.3) // n log n: 2 × 12/11
    }

    @Test fun formatting() {
        assertEquals("0", formatSteps(0.0))
        assertEquals("950", formatSteps(950.0))
        assertEquals("4.6", formatSteps(4.58))
        assertEquals("12.4K", formatSteps(12_400.0))
        assertEquals("3.1M", formatSteps(3_100_000.0))
        assertEquals("1.8e19", formatSteps(1.8446744073709552e19))
    }

    @Test fun quizCoversEveryClass() {
        assertEquals(Complexity.entries.toSet(), BIGO_SNIPPETS.map { it.answer }.toSet())
        BIGO_SNIPPETS.forEach { assertTrue(it.code.isNotBlank() && it.why.isNotBlank()) }
    }

    @Test fun everyLessonHasCodeInThreeLanguages() {
        for (l in BIGO_LESSONS) {
            val kt = CodeLang.BigOKotlin.source(l.id)
            val dart = CodeLang.BigODart.source(l.id)
            val js = CodeLang.BigOJs.source(l.id)
            for (v in l.functions) {
                assertTrue("fun ${v.fn}(" in kt, "kotlin ${l.id}.${v.fn}")
                assertTrue(" ${v.fn}(" in dart, "dart ${l.id}.${v.fn}")
                assertTrue("function ${v.fn}(" in js, "js ${l.id}.${v.fn}")
            }
        }
    }

    private fun randomArray(n: Int): IntArray {
        val r = Random(n + 3)
        return IntArray(n) { r.nextInt(-1000, 1000) }
    }
}

@OptIn(ExperimentalTestApi::class)
class BigOUiTest {
    @Test fun measureTabShowsTableAndChart() = runComposeUiTest {
        val lesson = BIGO_LESSONS.first { it.id == "Quadratic" }
        setContent { BigOScreen(lesson, mutableStateMapOf(), onBack = {}) }
        onNodeWithText("Meaning").assertExists()
        onNodeWithTag("bigo-measure-tab").performClick()
        waitUntilExactlyOneExists(hasTestTag("bigo-row-4096"), timeoutMillis = 10_000)
        onNodeWithTag("bigo-chart").assertExists()
        onNodeWithText("8.4M", substring = true).assertExists() // 4096·4095/2 = 8,386,560
    }

    @Test fun quizScoresAnswers() = runComposeUiTest {
        var score by mutableStateOf(0 to 0)
        setContent { BigOQuizScreen(score, onScore = { score = it }, onBack = {}) }
        // Pick O(1) and O(2ⁿ) on two questions: at least one answer is graded, score counts both.
        onNodeWithTag("bigo-option-Constant").performClick()
        onNodeWithTag("bigo-verdict").assertExists()
        assertEquals(1, score.second)
        onNodeWithTag("bigo-next").performClick()
        onNodeWithTag("bigo-verdict").assertDoesNotExist()
        onNodeWithTag("bigo-option-Exponential").performClick()
        assertEquals(2, score.second)
        assertTrue(score.first in 0..2)
    }
}
