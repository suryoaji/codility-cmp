package dev.suryo.codility

import dev.suryo.codility.tasks.binaryGap
import dev.suryo.codility.tasks.brackets
import dev.suryo.codility.tasks.countFactors
import dev.suryo.codility.tasks.cyclicRotation
import dev.suryo.codility.tasks.distinct
import dev.suryo.codility.tasks.dominator
import dev.suryo.codility.tasks.equiLeader
import dev.suryo.codility.tasks.frogJmp
import dev.suryo.codility.tasks.frogRiverOne
import dev.suryo.codility.tasks.maxCounters
import dev.suryo.codility.tasks.maxProductOfThree
import dev.suryo.codility.tasks.maxProfit
import dev.suryo.codility.tasks.maxSliceSum
import dev.suryo.codility.tasks.missingInteger
import dev.suryo.codility.tasks.oddOccurrencesInArray
import dev.suryo.codility.tasks.passingCars
import dev.suryo.codility.tasks.permCheck
import dev.suryo.codility.tasks.permMissingElem
import dev.suryo.codility.tasks.tapeEquilibrium
import dev.suryo.codility.tasks.triangle
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

/** Codility's own examples plus edge cases. */
class TaskExamplesTest {
    @Test fun binaryGapExamples() {
        assertEquals(5, binaryGap(1041))
        assertEquals(0, binaryGap(32))
        assertEquals(4, binaryGap(529))
        assertEquals(1, binaryGap(20))
        assertEquals(0, binaryGap(15))
        assertEquals(0, binaryGap(Int.MAX_VALUE))
        assertEquals(29, binaryGap(1 + (1 shl 30)))
    }

    @Test fun cyclicRotationExamples() {
        assertContentEquals(intArrayOf(9, 7, 6, 3, 8), cyclicRotation(intArrayOf(3, 8, 9, 7, 6), 3))
        assertContentEquals(intArrayOf(0, 0, 0), cyclicRotation(intArrayOf(0, 0, 0), 1))
        assertContentEquals(intArrayOf(1, 2, 3, 4), cyclicRotation(intArrayOf(1, 2, 3, 4), 4))
        assertContentEquals(intArrayOf(), cyclicRotation(intArrayOf(), 5))
        assertContentEquals(intArrayOf(4, 1, 2, 3), cyclicRotation(intArrayOf(1, 2, 3, 4), 101))
    }

    @Test fun oddOccurrencesExamples() {
        assertEquals(7, oddOccurrencesInArray(intArrayOf(9, 3, 9, 3, 9, 7, 9)))
        assertEquals(42, oddOccurrencesInArray(intArrayOf(42)))
    }

    @Test fun frogJmpExamples() {
        assertEquals(3, frogJmp(10, 85, 30))
        assertEquals(0, frogJmp(1, 1, 5))
        assertEquals(999_999_999, frogJmp(1, 1_000_000_000, 1))
        assertEquals(1, frogJmp(1, 1_000_000_000, 1_000_000_000))
    }

    @Test fun permMissingElemExamples() {
        assertEquals(4, permMissingElem(intArrayOf(2, 3, 1, 5)))
        assertEquals(1, permMissingElem(intArrayOf()))
        assertEquals(2, permMissingElem(intArrayOf(1)))
        assertEquals(1, permMissingElem(intArrayOf(2)))
        assertEquals(100_001, permMissingElem(IntArray(100_000) { it + 1 }))
    }

    @Test fun tapeEquilibriumExamples() {
        assertEquals(1, tapeEquilibrium(intArrayOf(3, 1, 2, 4, 3)))
        assertEquals(2000, tapeEquilibrium(intArrayOf(-1000, 1000)))
    }

    @Test fun frogRiverOneExamples() {
        assertEquals(6, frogRiverOne(5, intArrayOf(1, 3, 1, 4, 2, 3, 5, 4)))
        assertEquals(-1, frogRiverOne(2, intArrayOf(2, 2, 2)))
        assertEquals(0, frogRiverOne(1, intArrayOf(1)))
    }

    @Test fun permCheckExamples() {
        assertEquals(1, permCheck(intArrayOf(4, 1, 3, 2)))
        assertEquals(0, permCheck(intArrayOf(4, 1, 3)))
        assertEquals(0, permCheck(intArrayOf(1, 1)))
        assertEquals(1, permCheck(intArrayOf(1)))
        assertEquals(0, permCheck(intArrayOf(1_000_000_000)))
    }

    @Test fun maxCountersExamples() {
        assertContentEquals(intArrayOf(3, 2, 2, 4, 2), maxCounters(5, intArrayOf(3, 4, 4, 6, 1, 4, 4)))
        assertContentEquals(intArrayOf(2), maxCounters(1, intArrayOf(2, 1, 2, 1)))
    }

    @Test fun missingIntegerExamples() {
        assertEquals(5, missingInteger(intArrayOf(1, 3, 6, 4, 1, 2)))
        assertEquals(4, missingInteger(intArrayOf(1, 2, 3)))
        assertEquals(1, missingInteger(intArrayOf(-1, -3)))
        assertEquals(1, missingInteger(intArrayOf(1_000_000)))
        assertEquals(100_001, missingInteger(IntArray(100_000) { 100_000 - it }))
    }

    @Test fun passingCarsExamples() {
        assertEquals(5, passingCars(intArrayOf(0, 1, 0, 1, 1)))
        assertEquals(0, passingCars(intArrayOf(1, 1, 0, 0)))
        assertEquals(-1, passingCars(IntArray(100_000) { if (it < 50_000) 0 else 1 }))
    }

    @Test fun sortingExamples() {
        assertEquals(3, distinct(intArrayOf(2, 1, 1, 2, 3, 1)))
        assertEquals(0, distinct(intArrayOf()))
        assertEquals(60, maxProductOfThree(intArrayOf(-3, 1, 2, -2, 5, 6)))
        assertEquals(125, maxProductOfThree(intArrayOf(-5, 5, -5, 4)))
        assertEquals(-6, maxProductOfThree(intArrayOf(-1, -2, -3)))
        assertEquals(1, triangle(intArrayOf(10, 2, 5, 1, 8, 20)))
        assertEquals(0, triangle(intArrayOf(10, 50, 5, 1)))
        assertEquals(1, triangle(intArrayOf(Int.MAX_VALUE, Int.MAX_VALUE, Int.MAX_VALUE)))
        assertEquals(0, triangle(intArrayOf(5, 3)))
    }

    @Test fun bracketsExamples() {
        assertEquals(1, brackets("{[()()]}"))
        assertEquals(0, brackets("([)()]"))
        assertEquals(1, brackets(""))
        assertEquals(0, brackets("(("))
        assertEquals(0, brackets(")("))
    }

    @Test fun leaderExamples() {
        val a = intArrayOf(3, 4, 3, 2, 3, -1, 3, 3)
        assertEquals(3, a[dominator(a)])
        assertEquals(-1, dominator(intArrayOf(1, 2, 3)))
        assertEquals(-1, dominator(intArrayOf()))
        assertEquals(-1, dominator(intArrayOf(1, 1, 2, 2)))
        assertEquals(2, equiLeader(intArrayOf(4, 3, 4, 4, 4, 2)))
        assertEquals(0, equiLeader(intArrayOf(1, 2)))
    }

    @Test fun maxSliceExamples() {
        assertEquals(356, maxProfit(intArrayOf(23171, 21011, 21123, 21366, 21013, 21367)))
        assertEquals(0, maxProfit(intArrayOf(5, 4, 3)))
        assertEquals(0, maxProfit(intArrayOf()))
        assertEquals(5, maxSliceSum(intArrayOf(3, 2, -6, 4, 0)))
        assertEquals(-10, maxSliceSum(intArrayOf(-10)))
        assertEquals(-1, maxSliceSum(intArrayOf(-2, -1, -3)))
    }

    @Test fun countFactorsExamples() {
        assertEquals(8, countFactors(24))
        assertEquals(1, countFactors(1))
        assertEquals(9, countFactors(36))
        assertEquals(2, countFactors(Int.MAX_VALUE))
    }
}

/** Each fast solution must agree with an obviously-correct slow one. */
class BruteForceTest {
    private val rnd = Random(2026)

    private fun arrays(size: IntRange, values: IntRange, block: (IntArray) -> Unit) =
        repeat(400) { block(rnd.intArray(size, values)) }

    @Test fun binaryGap() = repeat(2000) {
        val n = rnd.nextInt(1, Int.MAX_VALUE)
        val expected = n.toString(2).trimEnd('0').split('1').maxOf { it.length }
        assertEquals(expected, binaryGap(n), "N=$n")
    }

    @Test fun tapeEquilibrium() = arrays(2..12, -20..20) { a ->
        val expected = (1 until a.size).minOf { p -> abs(a.take(p).sum() - a.drop(p).sum()) }
        assertEquals(expected, tapeEquilibrium(a), a.show())
    }

    @Test fun maxCounters() = repeat(400) {
        val n = rnd.nextInt(1, 6)
        val a = rnd.intArray(1..15, 1..n + 1)
        val c = IntArray(n)
        for (op in a) if (op <= n) c[op - 1]++ else c.fill(c.max())
        assertContentEquals(c, maxCounters(n, a), "N=$n A=${a.show()}")
    }

    @Test fun missingInteger() = arrays(1..20, -5..25) { a ->
        val set = a.toSet()
        assertEquals(generateSequence(1) { it + 1 }.first { it !in set }, missingInteger(a), a.show())
    }

    @Test fun passingCars() = arrays(1..20, 0..1) { a ->
        val expected = a.indices.sumOf { p -> if (a[p] == 0) (p + 1 until a.size).count { a[it] == 1 } else 0 }
        assertEquals(expected, passingCars(a), a.show())
    }

    @Test fun frogRiverOne() = repeat(400) {
        val x = rnd.nextInt(1, 6)
        val a = rnd.intArray(1..15, 1..x)
        val expected = a.indices.firstOrNull { k -> (1..x).all { it in a.take(k + 1) } } ?: -1
        assertEquals(expected, frogRiverOne(x, a), "X=$x A=${a.show()}")
    }

    @Test fun sorting() = arrays(3..9, -15..15) { a ->
        assertEquals(a.toSet().size, distinct(a))
        var best = Int.MIN_VALUE
        var tri = 0
        for (p in a.indices) for (q in p + 1 until a.size) for (r in q + 1 until a.size) {
            best = maxOf(best, a[p] * a[q] * a[r])
            val (x, y, z) = Triple(a[p].toLong(), a[q].toLong(), a[r].toLong())
            if (x + y > z && y + z > x && z + x > y) tri = 1
        }
        assertEquals(best, maxProductOfThree(a), a.show())
        assertEquals(tri, triangle(a), a.show())
    }

    @Test fun brackets() = repeat(2000) {
        val s = CharArray(rnd.nextInt(0, 9)) { "()[]{}"[rnd.nextInt(6)] }.concatToString()
        var t = s
        while (true) {
            val u = t.replace("()", "").replace("[]", "").replace("{}", "")
            if (u == t) break
            t = u
        }
        assertEquals(if (t.isEmpty()) 1 else 0, brackets(s), s)
    }

    @Test fun leader() = arrays(1..10, 1..3) { a ->
        fun leaderOf(xs: List<Int>) = xs.groupingBy { it }.eachCount().entries.firstOrNull { it.value > xs.size / 2 }?.key
        val d = dominator(a)
        val leader = leaderOf(a.toList())
        if (leader == null) assertEquals(-1, d, a.show()) else assertEquals(leader, a[d], a.show())
        val expected = (0 until a.size - 1).count { s ->
            val l = leaderOf(a.take(s + 1))
            l != null && l == leaderOf(a.drop(s + 1))
        }
        assertEquals(expected, equiLeader(a), a.show())
    }

    @Test fun maxSlice() = arrays(1..12, -20..20) { a ->
        var bestSlice = Int.MIN_VALUE
        var bestProfit = 0
        for (p in a.indices) for (q in p until a.size) {
            bestSlice = maxOf(bestSlice, (p..q).sumOf { a[it] })
            bestProfit = maxOf(bestProfit, a[q] - a[p])
        }
        assertEquals(bestSlice, maxSliceSum(a), a.show())
        assertEquals(bestProfit, maxProfit(a), a.show())
    }

    @Test fun countFactors() = (1..2000).forEach { n ->
        assertEquals((1..n).count { n % it == 0 }, countFactors(n), "N=$n")
    }
}

/** The catalog wiring: every task has source, samples run, quiz answers check. */
class CatalogTest {
    @Test fun idsAreUniqueAndEveryTaskHasSource() {
        assertEquals(TASKS.size, TASKS.map { it.id }.toSet().size)
        for (t in TASKS) {
            val src = SOLUTION_SOURCES[t.id]
            kotlin.test.assertNotNull(src, "no source region for ${t.id}")
            kotlin.test.assertTrue(src.contains("fun "), "${t.id} source has no function")
            kotlin.test.assertFalse(src.contains("// region"), t.id)
        }
        assertEquals((TASKS.map { it.id } + COMPONENTS.map { it.id } + dev.suryo.codility.bigo.BIGO_LESSONS.map { it.id }).toSet(), SOLUTION_SOURCES.keys)
    }

    @Test fun samplesRunWithoutErrors() {
        for (t in TASKS) {
            val results = runCases(t, t.sample)
            kotlin.test.assertTrue(results.isNotEmpty(), t.id)
            results.forEach { kotlin.test.assertFalse(it.isError, "${t.id}: ${it.input} -> ${it.output}") }
        }
    }

    @Test fun quizInputsAreValidAndOwnAnswerIsAccepted() {
        val rnd = Random(7)
        for (t in TASKS) repeat(200) {
            val q = t.randomInput(rnd)
            val expected = t.solve(q)
            kotlin.test.assertTrue(t.accepts(q, expected), "${t.id}: $q -> $expected")
            kotlin.test.assertFalse(t.accepts(q, ""), "${t.id} accepted empty answer")
        }
    }

    @Test fun dominatorQuizAcceptsAnyValidIndex() {
        val t = TASKS.first { it.id == "Dominator" }
        val q = "[3, 4, 3, 2, 3, -1, 3, 3]"
        listOf(0, 2, 4, 6, 7).forEach { kotlin.test.assertTrue(t.accepts(q, "$it")) }
        listOf(1, 3, 5, -1, 8).forEach { kotlin.test.assertFalse(t.accepts(q, "$it")) }
    }

    @Test fun badInputBecomesErrorRow() {
        val t = TASKS.first { it.id == "CyclicRotation" }
        val r = runCases(t, "[1, 2, 3]\n\n  \n[1, 2, 3]; 1")
        assertEquals(listOf(true, false), r.map { it.isError })
        assertEquals("[3, 1, 2]", r[1].output)
    }

    @Test fun parsesAnyFormat() {
        val expected = intArrayOf(1, -3, 6)
        assertContentEquals(expected, parseInts("1 -3 6"))
        assertContentEquals(expected, parseInts("1,-3,6"))
        assertContentEquals(expected, parseInts("[1, -3, 6]"))
        assertContentEquals(intArrayOf(), parseInts("abc"))
    }

    @Test fun stressRunsFinish() {
        TASKS.mapNotNull { it.stress }.forEach { kotlin.test.assertTrue(it().contains("→")) }
    }

    @Test fun tokenizerFindsKeywordsCommentsAndFunctions() {
        val code = "fun solution(A: IntArray): Int { // hi\n    val n = 42\n}"
        val kinds = tokenizeKotlin(code).associate { code.substring(it.start, it.end) to it.kind }
        assertEquals(TokenKind.Keyword, kinds["fun"])
        assertEquals(TokenKind.Function, kinds["solution"])
        assertEquals(TokenKind.Type, kinds["IntArray"])
        assertEquals(TokenKind.Comment, kinds["// hi"])
        assertEquals(TokenKind.Number, kinds["42"])
    }
}

class ScoreStoreTest {
    @Test fun roundTrip() {
        val scores = mapOf("BinaryGap" to (3 to 5), "Brackets" to (0 to 2))
        assertEquals("BinaryGap=3/5;Brackets=0/2", ScoreStore.encode(scores))
        assertEquals(scores, ScoreStore.decode(ScoreStore.encode(scores)))
    }

    @Test fun dropsMalformedAndUnknownEntries() {
        assertEquals(emptyMap(), ScoreStore.decode(null))
        assertEquals(emptyMap(), ScoreStore.decode(""))
        assertEquals(
            mapOf("Triangle" to (1 to 1)),
            ScoreStore.decode("Triangle=1/1;Gone=2/3;BinaryGap=x/2;Brackets=5/2;Distinct=;junk"),
        )
    }

    @Test fun persistsThroughPlatformStorage() {
        val before = ScoreStore.load()
        try {
            ScoreStore.save(mapOf("FrogJmp" to (2 to 4)))
            assertEquals(mapOf("FrogJmp" to (2 to 4)), ScoreStore.load())
            ScoreStore.save(emptyMap())
            assertEquals(emptyMap(), ScoreStore.load())
        } finally {
            ScoreStore.save(before)
        }
    }
}

class SearchAndLanguagesTest {
    @Test fun searchMatchesAllWords() {
        kotlin.test.assertTrue(matchesQuery("", "anything"))
        kotlin.test.assertTrue(matchesQuery("  frog  ", "FrogJmp", "Minimal jumps"))
        kotlin.test.assertTrue(matchesQuery("lesson 15", "AbsDistinct", "lesson 15"))
        kotlin.test.assertFalse(matchesQuery("frog stack", "FrogJmp", "Time Complexity"))
        kotlin.test.assertEquals(listOf("FibFrog", "FrogJmp", "FrogRiverOne"), TASKS.filter { matchesQuery("frog", it.title) }.map { it.id }.sorted())
    }

    @Test fun everyTaskHasDartAndJsAndEveryComponentHasFlutterAndReact() {
        TASKS.forEach { t ->
            kotlin.test.assertTrue(ALT_SOURCES.getValue("dart")[t.id]!!.contains("solution("), "dart ${t.id}")
            kotlin.test.assertTrue(ALT_SOURCES.getValue("js")[t.id]!!.contains("function solution("), "js ${t.id}")
        }
        COMPONENTS.forEach { c ->
            kotlin.test.assertTrue(ALT_SOURCES.getValue("flutter")[c.id]!!.contains("class ${c.id} extends StatefulWidget"), "flutter ${c.id}")
            kotlin.test.assertTrue(ALT_SOURCES.getValue("react")[c.id]!!.contains("export default function ${c.id}"), "react ${c.id}")
        }
        kotlin.test.assertEquals(TASKS.size, ALT_SOURCES.getValue("dart").size)
        kotlin.test.assertEquals(COMPONENTS.size, ALT_SOURCES.getValue("react").size)
    }

    @Test fun highlighterKnowsEachLanguage() {
        val js = "function solution(A) { const s = 'x'; return `t`; } // c"
        val kinds = tokenizeCode(js, Syntax.JavaScript).associate { js.substring(it.start, it.end) to it.kind }
        assertEquals(TokenKind.Keyword, kinds["function"])
        assertEquals(TokenKind.Keyword, kinds["const"])
        assertEquals(TokenKind.String, kinds["'x'"])
        assertEquals(TokenKind.String, kinds["`t`"])
        assertEquals(TokenKind.Comment, kinds["// c"])
        val dart = "final x = a ~/ 2; int solution(List<int> a) => 0;"
        val dk = tokenizeCode(dart, Syntax.Dart).associate { dart.substring(it.start, it.end) to it.kind }
        assertEquals(TokenKind.Keyword, dk["final"])
        assertEquals(TokenKind.Keyword, dk["int"])
        assertEquals(TokenKind.Function, dk["solution"])
        assertEquals(TokenKind.Type, dk["List"])
    }
}
