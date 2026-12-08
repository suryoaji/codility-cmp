package dev.suryo.codility.bigo

import kotlin.math.ln
import kotlin.math.pow
import kotlin.random.Random

/** The six growth classes the lessons and quiz use. */
enum class Complexity(val label: String) {
    Constant("O(1)"),
    Log("O(log n)"),
    Linear("O(n)"),
    NLogN("O(n log n)"),
    Quadratic("O(n²)"),
    Exponential("O(2ⁿ)"),
}

/**
 * One implementation measured in a lesson. [input] builds the arguments for
 * size n (deterministic, so every run and every language sees the same data);
 * [call] runs it with a step counter. [kinds] tells the Dart/JS harness how to
 * pass the arguments (a = int array, i = int), like the algorithm tasks.
 */
class Variant(
    val fn: String,
    val name: String,
    val notation: String,
    val kinds: String,
    val input: (n: Int) -> List<Any>,
    val call: (args: List<Any>, ops: Ops) -> Any,
)

/** A pure growth curve, for the intro lesson's side-by-side table. */
class Curve(val name: String, val notation: String, val steps: (n: Int) -> Double)

class BigOLesson(
    val id: String,
    val title: String,
    val notation: String,
    val summary: String,
    /** Heading → paragraph. */
    val sections: List<Pair<String, String>>,
    val sizes: List<Int>,
    val variants: List<Variant> = emptyList(),
    val curves: List<Curve> = emptyList(),
    /** Extra functions shown in the Code tab but not measured (intro lesson). */
    val examples: List<Variant> = emptyList(),
) {
    /** Everything with real code: what the Dart/JS check compares. */
    val functions: List<Variant> get() = variants + examples
}

data class Measurement(val n: Int, val steps: List<Double>)

/** Runs every variant (or curve) of a lesson at every size. */
fun measure(lesson: BigOLesson): List<Measurement> = lesson.sizes.map { n ->
    if (lesson.curves.isNotEmpty()) {
        Measurement(n, lesson.curves.map { it.steps(n) })
    } else {
        Measurement(n, lesson.variants.map { v -> Ops().also { v.call(v.input(n), it) }.count.toDouble() })
    }
}

/** Steps as short text: 950, 12.4K, 3.1M, 2.0B, 1.8e19. */
fun formatSteps(x: Double): String = when {
    x < 1_000 -> if (x == kotlin.math.floor(x)) x.toLong().toString() else oneDecimal(x)
    x < 1e6 -> oneDecimal(x / 1e3) + "K"
    x < 1e9 -> oneDecimal(x / 1e6) + "M"
    x < 1e12 -> oneDecimal(x / 1e9) + "B"
    else -> {
        val exp = kotlin.math.floor(kotlin.math.log10(x)).toInt()
        oneDecimal(x / 10.0.pow(exp)) + "e" + exp
    }
}

/** Non-negative number with exactly one decimal, without platform formatting. */
fun oneDecimal(v: Double): String {
    val tenths = kotlin.math.round(v * 10).toLong()
    return "${tenths / 10}.${tenths % 10}"
}

private fun log2(n: Int): Double = if (n <= 1) 0.0 else ln(n.toDouble()) / ln(2.0)

private fun randomArray(n: Int, range: IntRange, seed: Int = n): IntArray {
    val r = Random(seed)
    return IntArray(n) { r.nextInt(range.first, range.last + 1) }
}

private fun arr(args: List<Any>, i: Int = 0) = args[i] as IntArray
private fun int(args: List<Any>, i: Int) = args[i] as Int

private val DOUBLING = listOf(16, 64, 256, 1024, 4096, 16_384, 65_536)
private val SMALLER = listOf(16, 32, 64, 128, 256, 512, 1024, 2048, 4096)

val BIGO_LESSONS: List<BigOLesson> = listOf(
    BigOLesson(
        id = "WhatIsBigO", title = "What is Big O?", notation = "f(n)",
        summary = "How work grows as the input grows",
        sections = listOf(
            "The idea" to "Big O describes how the number of steps an algorithm takes grows as the input size n " +
                "grows. It ignores the machine, the language and small details, and keeps only the shape of the " +
                "growth: does doubling n double the work, quadruple it, or barely change it?",
            "Counting steps" to "Pick a basic step (a comparison, visiting one element) and count how many happen " +
                "for input size n. sumAll visits each element once: n steps, O(n). sumAllPairs visits every pair: " +
                "n × n steps, O(n²). The Code tab shows both with a step counter.",
            "Rules of thumb" to "1) Drop constants: 3n + 5 is O(n). 2) Keep the biggest term: n² + n is O(n²). " +
                "3) Loops in sequence add (n + n = O(n)); loops nested multiply (n × n = O(n²)). " +
                "4) Halving the problem each step gives log n.",
            "Worst case" to "Unless stated otherwise, Big O means the worst case: the input that makes the " +
                "algorithm do the most work. Linear search is O(n) because the target may be last or missing.",
            "Space too" to "The same notation measures extra memory. A boolean table of size n is O(n) space; " +
                "a few counters are O(1) space. Codility lists both limits in many tasks.",
            "Why Codility cares" to "Codility's score is half correctness, half performance. A correct O(n²) " +
                "answer passes small tests and times out on N = 100,000: that is 10¹⁰ steps versus 10⁵ for O(n). " +
                "Read the constraints first: N up to 100,000 usually needs O(n) or O(n log n).",
        ),
        sizes = listOf(1, 2, 4, 8, 16, 32, 64),
        curves = listOf(
            Curve("Constant", "O(1)") { 1.0 },
            Curve("Logarithmic", "O(log n)") { log2(it) },
            Curve("Linear", "O(n)") { it.toDouble() },
            Curve("Linearithmic", "O(n log n)") { it * log2(it) },
            Curve("Quadratic", "O(n²)") { it.toDouble() * it },
            Curve("Exponential", "O(2ⁿ)") { 2.0.pow(it) },
        ),
        examples = listOf(
            Variant("sumAll", "Sum of elements", "O(n)", "a", { n -> listOf(randomArray(n, -50..50)) }) { a, o ->
                sumAll(arr(a), o)
            },
            Variant("sumAllPairs", "Sum of all pair products", "O(n²)", "a", { n -> listOf(randomArray(n, -50..50)) }) { a, o ->
                sumAllPairs(arr(a), o)
            },
        ),
    ),
    BigOLesson(
        id = "Constant", title = "Constant time", notation = "O(1)",
        summary = "Same work for any input size",
        sections = listOf(
            "Meaning" to "The number of steps does not depend on n. Reading a[i], pushing to a stack, a hash map " +
                "lookup (on average) and arithmetic formulas are all O(1).",
            "Example" to "The sum 1 + 2 + … + n can be computed by a loop (n steps) or by Gauss's formula " +
                "n(n + 1) / 2 (one step). Same answer, different growth. Measure shows the formula stays at 1 step " +
                "while the loop grows with n.",
            "Spot it in code" to "No loop that depends on n, no recursion on n. A loop with a fixed bound " +
                "(for i in 0 until 26) is still O(1).",
            "Codility tip" to "Several tasks (FrogJmp, CountDiv) look like loops but have a one-line formula. " +
                "If the answer is arithmetic on the inputs, look for the formula.",
        ),
        sizes = DOUBLING,
        variants = listOf(
            Variant("sumToNFormula", "Formula", "O(1)", "i", { listOf(it) }) { a, o -> sumToNFormula(int(a, 0), o) },
            Variant("sumToNLoop", "Loop", "O(n)", "i", { listOf(it) }) { a, o -> sumToNLoop(int(a, 0), o) },
        ),
    ),
    BigOLesson(
        id = "Logarithmic", title = "Logarithmic time", notation = "O(log n)",
        summary = "Halve the problem every step",
        sections = listOf(
            "Meaning" to "Each step cuts the remaining work by a constant factor, usually half. Going from n to 1 " +
                "by halving takes log₂ n steps: about 17 steps for 100,000 and 30 for a billion.",
            "Example" to "Binary search on a sorted array compares with the middle element and discards half. " +
                "Linear search ignores the order and checks every element. Measure searches for a missing value " +
                "(the worst case): multiplying n by 4 adds only 2 steps to binary search.",
            "Spot it in code" to "A loop variable that is halved or doubled (i /= 2, i *= 2), or a lo/hi range " +
                "that shrinks by half each iteration.",
            "Codility tip" to "Lesson 14 (Binary Search) uses this on the answer itself: MinMaxDivision and " +
                "NailingPlanks binary-search the result and check each guess in O(n), giving O(n log n).",
        ),
        sizes = DOUBLING,
        variants = listOf(
            Variant("binarySearch", "Binary search", "O(log n)", "a;i", { n -> listOf(IntArray(n) { 2 * it }, 2 * n - 1) }) { a, o ->
                binarySearch(arr(a), int(a, 1), o)
            },
            Variant("linearSearch", "Linear search", "O(n)", "a;i", { n -> listOf(IntArray(n) { 2 * it }, 2 * n - 1) }) { a, o ->
                linearSearch(arr(a), int(a, 1), o)
            },
        ),
    ),
    BigOLesson(
        id = "Linear", title = "Linear time", notation = "O(n)",
        summary = "One pass over the input",
        sections = listOf(
            "Meaning" to "Work grows in direct proportion to n: twice the input, twice the steps. Usually one " +
                "loop over the data, or a fixed number of loops one after another.",
            "Constants are dropped" to "maxValue makes one pass (n steps); minPlusMaxTwoPasses makes two (2n " +
                "steps). Both are O(n). Measure shows both columns grow ×4 when n grows ×4; only the starting " +
                "level differs. Big O compares growth, not exact counts.",
            "Spot it in code" to "A single for loop over the array, or several loops in sequence. Watch out for " +
                "hidden loops inside a loop: list.contains, indexOf or remove are O(n) each.",
            "Codility tip" to "Most Codility tasks with N ≤ 100,000 expect O(n): prefix sums, counting arrays, " +
                "a stack, or a single sweep with a few variables (MaxProfit, PassingCars, MaxCounters).",
        ),
        sizes = DOUBLING,
        variants = listOf(
            Variant("maxValue", "One pass", "O(n)", "a", { n -> listOf(randomArray(n, -1000..1000)) }) { a, o ->
                maxValue(arr(a), o)
            },
            Variant("minPlusMaxTwoPasses", "Two passes", "O(2n) = O(n)", "a", { n -> listOf(randomArray(n, -1000..1000)) }) { a, o ->
                minPlusMaxTwoPasses(arr(a), o)
            },
        ),
    ),
    BigOLesson(
        id = "Linearithmic", title = "Linearithmic time", notation = "O(n log n)",
        summary = "Divide and conquer, efficient sorting",
        sections = listOf(
            "Meaning" to "n log n appears when you split the input in half log n times and do O(n) work at each " +
                "level. It is only slightly worse than O(n): for n = 100,000 it is about 1.7 million steps.",
            "Example" to "Merge sort splits the array, sorts each half and merges them: log n levels × n merge " +
                "steps. Insertion sort shifts each element left past larger ones: about n²/4 steps on random " +
                "data. Measure shows the gap growing from ~2× to hundreds of times.",
            "Spot it in code" to "Sorting (sorted(), sort()), or an O(log n) step (binary search, heap " +
                "operation) done once per element.",
            "Codility tip" to "When the O(n) idea is not obvious, sorting first is often good enough. Distinct, " +
                "Triangle and NumberOfDiscIntersections are all sort-then-scan.",
        ),
        sizes = SMALLER,
        variants = listOf(
            Variant("mergeSort", "Merge sort", "O(n log n)", "a", { n -> listOf(randomArray(n, 0..1_000_000)) }) { a, o ->
                mergeSort(arr(a), o)
            },
            Variant("insertionSort", "Insertion sort", "O(n²)", "a", { n -> listOf(randomArray(n, 0..1_000_000)) }) { a, o ->
                insertionSort(arr(a), o)
            },
        ),
    ),
    BigOLesson(
        id = "Quadratic", title = "Quadratic time", notation = "O(n²)",
        summary = "Every element against every other",
        sections = listOf(
            "Meaning" to "Work grows with the square of n: twice the input, four times the steps. Typical of " +
                "two nested loops over the same data.",
            "Example" to "Counting pairs of equal values by comparing every pair takes n(n − 1)/2 steps. A hash " +
                "map that remembers how many times each value was seen does it in one pass, O(n) time at the " +
                "cost of O(n) memory. Trading memory for time is the most common Codility speed-up.",
            "Spot it in code" to "A loop inside a loop over the same input, even if the inner one starts at i + 1 " +
                "(n²/2 is still O(n²)). Also a loop that calls an O(n) operation each time.",
            "Codility tip" to "N = 100,000 means n² = 10¹⁰: far too slow. If your first idea is nested loops, ask " +
                "what the inner loop is searching for and whether a counting array, hash map or prefix sum can " +
                "answer it in O(1).",
        ),
        sizes = SMALLER,
        variants = listOf(
            Variant("countEqualPairsNaive", "Nested loops", "O(n²)", "a", { n -> listOf(randomArray(n, 0..maxOf(1, n / 4))) }) { a, o ->
                countEqualPairsNaive(arr(a), o)
            },
            Variant("countEqualPairsHash", "Hash map", "O(n)", "a", { n -> listOf(randomArray(n, 0..maxOf(1, n / 4))) }) { a, o ->
                countEqualPairsHash(arr(a), o)
            },
        ),
    ),
    BigOLesson(
        id = "Exponential", title = "Exponential time", notation = "O(2ⁿ)",
        summary = "Trying every combination",
        sections = listOf(
            "Meaning" to "Each extra element doubles the work. n = 20 is about a million steps, n = 40 about a " +
                "trillion. Only usable for very small inputs.",
            "Example" to "Counting subsets that add up to a target by trying every subset is 2ⁿ: each element is " +
                "either in or out. Dynamic programming counts the same subsets with a table indexed by sum, in " +
                "n × target steps. Measure grows n by 2 at a time: the brute force grows ×4 each row.",
            "Spot it in code" to "Recursion that calls itself twice on a problem only one smaller (naive " +
                "Fibonacci f(n−1) + f(n−2)), or a loop over all bitmasks 0 until (1 shl n).",
            "Codility tip" to "If brute force means \"try every subset or sequence\", look for overlapping " +
                "subproblems and use DP (Lesson 17: NumberSolitaire, MinAbsSum).",
        ),
        sizes = listOf(4, 6, 8, 10, 12, 14, 16, 18, 20),
        variants = listOf(
            Variant("subsetSumCount", "Try every subset", "O(2ⁿ)", "a;i", { n -> subsetInput(n) }) { a, o ->
                subsetSumCount(arr(a), int(a, 1), o)
            },
            Variant("subsetSumCountDp", "Dynamic programming", "O(n · target)", "a;i", { n -> subsetInput(n) }) { a, o ->
                subsetSumCountDp(arr(a), int(a, 1), o)
            },
        ),
    ),
    BigOLesson(
        id = "MissingIntegerThreeWays", title = "One task, three complexities", notation = "MissingInteger",
        summary = "O(n²) vs O(n log n) vs O(n) on a real Codility task",
        sections = listOf(
            "The task" to "MissingInteger: return the smallest positive integer not in A. N up to 100,000.",
            "Brute force, O(n²)" to "Try k = 1, 2, 3, … and scan the whole array for each k. The answer can be " +
                "n + 1, so up to n + 1 scans of n elements. Correct, but scores about 50% on Codility because " +
                "the large tests time out.",
            "Sort first, O(n log n)" to "Sort, then walk the sorted values counting up from 1 until a gap. " +
                "Passes Codility's performance tests.",
            "Counting table, O(n)" to "The answer is in 1..n+1, so mark which of those values appear in a " +
                "boolean array and return the first unmarked one. Two passes, O(n) time, O(n) memory. This is " +
                "the solution in the Algorithms tab.",
            "Reading the table" to "Measure uses the worst case for brute force (a shuffled 1..n, answer n + 1). " +
                "Compare the last row: at n = 4,096 the gap is already several hundred times.",
        ),
        sizes = SMALLER,
        variants = listOf(
            Variant("missingIntegerBrute", "Brute force", "O(n²)", "a", { n -> listOf(shuffledPermutation(n)) }) { a, o ->
                missingIntegerBrute(arr(a), o)
            },
            Variant("missingIntegerSorted", "Sort + scan", "O(n log n)", "a", { n -> listOf(shuffledPermutation(n)) }) { a, o ->
                missingIntegerSorted(arr(a), o)
            },
            Variant("missingIntegerTable", "Counting table", "O(n)", "a", { n -> listOf(shuffledPermutation(n)) }) { a, o ->
                missingIntegerTable(arr(a), o)
            },
        ),
    ),
)

private fun subsetInput(n: Int): List<Any> {
    val a = randomArray(n, 1..9)
    return listOf(a, a.sum() / 2)
}

private fun shuffledPermutation(n: Int): IntArray = (1..n).shuffled(Random(n)).toIntArray()

/** A code snippet to classify in the "Spot the complexity" quiz. */
class Snippet(val code: String, val answer: Complexity, val why: String)

const val BIGO_QUIZ_ID = "BigOQuiz"

val BIGO_SNIPPETS: List<Snippet> = listOf(
    Snippet(
        "fun middle(a: IntArray): Int =\n    a[a.size / 2]",
        Complexity.Constant, "One array read, whatever the size of a.",
    ),
    Snippet(
        "var sum = 0\nfor (x in a) sum += x",
        Complexity.Linear, "One loop over n elements.",
    ),
    Snippet(
        "for (i in a.indices)\n    for (j in a.indices)\n        if (a[i] + a[j] == k) count++",
        Complexity.Quadratic, "Nested loops over the same input: n × n.",
    ),
    Snippet(
        "var i = n\nwhile (i > 1) {\n    i /= 2\n    steps++\n}",
        Complexity.Log, "i halves every iteration, so the loop runs log₂ n times.",
    ),
    Snippet(
        "val s = a.sorted()\nfor (i in 1 until s.size)\n    if (s[i] == s[i - 1]) dup++",
        Complexity.NLogN, "Sorting is O(n log n); the loop after it is O(n), which is smaller.",
    ),
    Snippet(
        "fun fib(n: Int): Long =\n    if (n < 2) n.toLong()\n    else fib(n - 1) + fib(n - 2)",
        Complexity.Exponential, "Two recursive calls on a problem only one smaller: the call tree doubles each level.",
    ),
    Snippet(
        "for (i in 0 until n) {\n    var j = 1\n    while (j < n) j *= 2\n}",
        Complexity.NLogN, "n outer iterations, each with a doubling (log n) inner loop.",
    ),
    Snippet(
        "for (x in a) if (x > max) max = x\nfor (x in a) if (x < min) min = x",
        Complexity.Linear, "Two loops one after another add: n + n = 2n = O(n).",
    ),
    Snippet(
        "fun has(seen: HashSet<Int>, x: Int) =\n    x in seen",
        Complexity.Constant, "A hash set lookup is O(1) on average.",
    ),
    Snippet(
        "for (i in 0 until n)\n    for (j in 0 until 10)\n        work(i, j)",
        Complexity.Linear, "The inner loop has a fixed bound of 10, a constant: 10n = O(n).",
    ),
    Snippet(
        "var lo = 0; var hi = a.size - 1\nwhile (lo <= hi) {\n    val mid = (lo + hi) / 2\n" +
            "    if (a[mid] < x) lo = mid + 1 else hi = mid - 1\n}",
        Complexity.Log, "Binary search: the lo..hi range halves every iteration.",
    ),
    Snippet(
        "for (i in 0 until n)\n    for (j in i until n)\n        total += a[j]",
        Complexity.Quadratic, "The inner loop shrinks, but the total is n(n+1)/2, still O(n²).",
    ),
    Snippet(
        "for (mask in 0 until (1 shl n)) {\n    val sum = (0 until n)\n        .filter { mask shr it and 1 == 1 }\n" +
            "        .sumOf { a[it] }\n}",
        Complexity.Exponential, "1 shl n = 2ⁿ masks. (Strictly O(n · 2ⁿ) with the inner sum; the 2ⁿ dominates.)",
    ),
    Snippet(
        "val list = mutableListOf<Int>()\nfor (x in a)\n    if (!list.contains(x)) list.add(x)",
        Complexity.Quadratic, "list.contains is itself an O(n) scan, done n times. A HashSet would make it O(n).",
    ),
)
