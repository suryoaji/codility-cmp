package dev.suryo.codility

import java.io.File
import dev.suryo.codility.bigo.BIGO_LESSONS
import dev.suryo.codility.bigo.Ops
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * How each task's text input splits into solution() arguments for the Dart and
 * JS harnesses (tools/cross). Parts are separated by ';':
 * a = int array, i = int, s = string, I = several ints in one part.
 */
val ARG_KINDS: Map<String, String> = mapOf(
    "BinaryGap" to "i", "CyclicRotation" to "a;i", "OddOccurrencesInArray" to "a", "FrogJmp" to "I",
    "PermMissingElem" to "a", "TapeEquilibrium" to "a", "FrogRiverOne" to "i;a", "PermCheck" to "a",
    "MaxCounters" to "i;a", "MissingInteger" to "a", "PassingCars" to "a", "Distinct" to "a",
    "MaxProductOfThree" to "a", "Triangle" to "a", "Brackets" to "s", "Dominator" to "a", "EquiLeader" to "a",
    "MaxProfit" to "a", "MaxSliceSum" to "a", "CountFactors" to "i", "CountDiv" to "I",
    "GenomicRangeQuery" to "s;a;a", "MinAvgTwoSlice" to "a", "NumberOfDiscIntersections" to "a",
    "Fish" to "a;a", "Nesting" to "s", "StoneWall" to "a", "MaxDoubleSliceSum" to "a",
    "MinPerimeterRectangle" to "i", "CountSemiprimes" to "i;a;a", "ChocolatesByNumbers" to "I",
    "CommonPrimeDivisors" to "a;a", "FibFrog" to "a", "MinMaxDivision" to "i;i;a", "AbsDistinct" to "a",
    "CountTriangles" to "a", "MinAbsSumOfTwo" to "a", "MaxNonoverlappingSegments" to "a;a", "TieRopes" to "i;a",
    "NumberSolitaire" to "a", "Peaks" to "a", "Flags" to "a", "CountNonDivisible" to "a", "Ladder" to "a;a",
    "NailingPlanks" to "a;a;a", "CountDistinctSlices" to "i;a", "MinAbsSum" to "a", "ArrayInversionCount" to "a",
    "TwoSum" to "a;i", "GroupAnagrams" to "s", "TopKFrequent" to "a;i", "LongestSubstring" to "s",
    "MergeIntervals" to "a;a", "RateLimiter" to "i;i;a", "NumberOfIslands" to "s", "CourseSchedule" to "i;a",
    "Dijkstra" to "i;a;i", "LRUCache" to "i;s", "Autocomplete" to "s;s",
)

private fun format(v: Any?): String = if (v is IntArray) v.show() else v.toString()

private fun json(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

/** Writes build/cross-lang/cases.json: sample + random inputs with Kotlin's answers. */
class CrossLanguageExport {
    @Test fun everyTaskHasArgKinds() = assertEquals(TASKS.map { it.id }.toSet(), ARG_KINDS.keys)

    @Test fun exportCases() {
        val rnd = Random(2026)
        val tasks = TASKS.joinToString(",\n") { t ->
            val inputs = t.sample.lines().map { it.trim() }.filter { it.isNotEmpty() } + List(150) { t.randomInput(rnd) }
            val cases = inputs.mapNotNull { line ->
                runCatching { t.solve(line) }.getOrNull()?.let { "[${json(line)}, ${json(it)}]" }
            }
            "  ${json(t.id)}: {\"kinds\": ${json(ARG_KINDS.getValue(t.id))}, \"cases\": [${cases.joinToString(", ")}]}"
        }
        // Big O functions: result AND step count must match, proving the ports run the same algorithm.
        val bigo = BIGO_LESSONS.flatMap { lesson ->
            lesson.functions.map { v ->
                val sizes = (listOf(1, 2, 3, 5, 8, 13) + lesson.sizes.filter { it <= 256 }).distinct()
                val cases = sizes.joinToString(", ") { n ->
                    val args = v.input(n)
                    val ops = Ops()
                    val result = format(v.call(args, ops))
                    "[${json(args.joinToString(";") { format(it) })}, ${json("$result|${ops.count}")}]"
                }
                "    {\"file\": ${json(lesson.id)}, \"fn\": ${json(v.fn)}, \"kinds\": ${json(v.kinds)}, \"cases\": [$cases]}"
            }
        }.joinToString(",\n")
        File("build/cross-lang").mkdirs()
        File("build/cross-lang/cases.json").writeText("{\"tasks\": {\n$tasks\n},\n\"bigo\": [\n$bigo\n]}\n")
    }
}
