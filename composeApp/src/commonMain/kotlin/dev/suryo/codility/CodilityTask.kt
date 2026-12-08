package dev.suryo.codility

import kotlin.random.Random
import kotlin.time.measureTimedValue

/**
 * One Codility task: how to run it on a line of text input, how to make a
 * random quiz input, and (optionally) a worst-case stress run.
 */
class CodilityTask(
    val id: String,
    val title: String,
    val lesson: Int,
    val lessonName: String,
    val summary: String,
    val statement: String,
    val inputHint: String,
    val sample: String,
    val solve: (String) -> String,
    val randomInput: (Random) -> String,
    val stress: (() -> String)? = null,
    /** Some tasks accept several answers (e.g. Dominator: any matching index). */
    val accepts: (input: String, answer: String) -> Boolean = { input, answer -> sameInts(solve(input), answer) },
) {
    val source: String get() = SOLUTION_SOURCES[id] ?: "// source not found for $id"
}

private val intPattern = Regex("-?\\d+")

/**
 * Pulls integers out of text regardless of format: "1 3 6", "1,3,6" and
 * "[1, 3, 6]" all parse to [1, 3, 6]. Numbers that overflow Int are skipped.
 */
fun parseInts(text: String): IntArray =
    intPattern.findAll(text).mapNotNull { it.value.toIntOrNull() }.toList().toIntArray()

/** Integers of a single input part; fails with a readable message when empty. */
fun ints(part: String, name: String = "A"): IntArray =
    parseInts(part).also { require(it.isNotEmpty()) { "$name: expected at least one integer" } }

fun int(part: String, name: String): Int =
    parseInts(part).singleOrNull() ?: throw IllegalArgumentException("$name: expected one integer")

/** Splits "A; K"-style input. */
fun parts(line: String, count: Int, format: String): List<String> =
    line.split(';').also { require(it.size == count) { "expected $format" } }

fun IntArray.show(): String = joinToString(", ", "[", "]")

fun sameInts(a: String, b: String): Boolean {
    val x = parseInts(a)
    return x.isNotEmpty() && x.contentEquals(parseInts(b))
}

data class CaseResult(val index: Int, val input: String, val output: String, val isError: Boolean = false) {
    val preview: String get() = if (input.length > 60) input.take(57) + "…" else input
}

/** Each non-blank line is one test case. Bad input becomes an error row, not a crash. */
fun runCases(task: CodilityTask, text: String): List<CaseResult> =
    text.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .mapIndexed { i, line ->
            try {
                CaseResult(i + 1, line, task.solve(line))
            } catch (e: IllegalArgumentException) {
                CaseResult(i + 1, line, e.message ?: "invalid input", isError = true)
            } catch (e: IndexOutOfBoundsException) {
                CaseResult(i + 1, line, "input outside task constraints", isError = true)
            }
        }
        .toList()

/** Runs [block] and reports its result with wall time. */
inline fun stressRun(label: String, block: () -> Any): String {
    val (value, duration) = measureTimedValue(block)
    return "$label → $value · ${duration.inWholeMilliseconds} ms"
}

// Small random-input helpers for quiz generators.
fun Random.intArray(size: IntRange, values: IntRange): IntArray =
    IntArray(nextInt(size.first, size.last + 1)) { nextInt(values.first, values.last + 1) }

fun Random.permutation(n: Int): IntArray = (1..n).shuffled(this).toIntArray()
