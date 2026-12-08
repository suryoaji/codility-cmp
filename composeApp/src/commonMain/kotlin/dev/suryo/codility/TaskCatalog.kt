package dev.suryo.codility

import dev.suryo.codility.tasks.binaryGap
import dev.suryo.codility.tasks.arrayInversionCount
import dev.suryo.codility.tasks.countDistinctSlices
import dev.suryo.codility.tasks.countNonDivisible
import dev.suryo.codility.tasks.flags
import dev.suryo.codility.tasks.ladder
import dev.suryo.codility.tasks.minAbsSum
import dev.suryo.codility.tasks.nailingPlanks
import dev.suryo.codility.tasks.peaks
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
import kotlin.random.Random

/** Codility lessons 1–17 plus Future Training. */
/** Codility lessons first, then the live-coding interview tasks. */
val TASKS: List<CodilityTask> by lazy { LESSON_TASKS + INTERVIEW_TASKS }

private val LESSON_TASKS: List<CodilityTask> = listOf(
    CodilityTask(
        id = "BinaryGap", title = "BinaryGap", lesson = 1, lessonName = "Iterations",
        summary = "Longest zero run between ones in binary N",
        statement = "Given a positive integer N, return the length of its longest binary gap: the longest " +
            "sequence of consecutive zeros surrounded by ones at both ends in the binary form of N. " +
            "Return 0 if there is none. N is in 1..2,147,483,647.",
        inputHint = "N", sample = "1041\n32\n529\n15",
        solve = { binaryGap(int(it, "N")).toString() },
        randomInput = { r -> r.nextInt(1, 2048).toString() },
    ),
    CodilityTask(
        id = "CyclicRotation", title = "CyclicRotation", lesson = 2, lessonName = "Arrays",
        summary = "Rotate an array right K times",
        statement = "Rotate array A to the right K times: each element moves one index right and the last " +
            "element moves to the front. N and K are in 0..100.",
        inputHint = "A; K", sample = "[3, 8, 9, 7, 6]; 3\n[0, 0, 0]; 1\n[1, 2, 3, 4]; 4",
        solve = {
            val (a, k) = parts(it, 2, "A; K")
            cyclicRotation(parseInts(a), int(k, "K")).show()
        },
        randomInput = { r -> "${r.intArray(3..6, 0..9).show()}; ${r.nextInt(0, 8)}" },
    ),
    CodilityTask(
        id = "OddOccurrencesInArray", title = "OddOccurrencesInArray", lesson = 2, lessonName = "Arrays",
        summary = "Find the value with no pair",
        statement = "A has an odd number of elements. Every value can be paired with another equal value " +
            "except one. Return that unpaired value.",
        inputHint = "A", sample = "[9, 3, 9, 3, 9, 7, 9]\n[42]",
        solve = { oddOccurrencesInArray(ints(it)).toString() },
        randomInput = { r ->
            val pairs = List(r.nextInt(1, 4)) { r.nextInt(1, 10) }
            (pairs + pairs + r.nextInt(1, 10)).shuffled(r).toIntArray().show()
        },
        stress = {
            val a = IntArray(999_999) { if (it == 999_998) 7 else it / 2 + 100 }
            stressRun("N=999,999") { oddOccurrencesInArray(a) }
        },
    ),
    CodilityTask(
        id = "FrogJmp", title = "FrogJmp", lesson = 3, lessonName = "Time Complexity",
        summary = "Minimal jumps from X to at least Y",
        statement = "A frog at position X wants to reach a position >= Y, jumping a fixed distance D each " +
            "time. Return the minimal number of jumps. 1 <= X <= Y <= 1,000,000,000, D >= 1.",
        inputHint = "X Y D", sample = "10 85 30\n1 1 5\n1 1000000000 1",
        solve = {
            val v = parseInts(it)
            require(v.size == 3) { "expected X Y D" }
            frogJmp(v[0], v[1], v[2]).toString()
        },
        randomInput = { r ->
            val x = r.nextInt(1, 20)
            "$x ${r.nextInt(x, 100)} ${r.nextInt(1, 30)}"
        },
    ),
    CodilityTask(
        id = "PermMissingElem", title = "PermMissingElem", lesson = 3, lessonName = "Time Complexity",
        summary = "Missing number in 1..N+1",
        statement = "A holds N different integers from 1..N+1, so exactly one is missing. Return it. " +
            "N is in 0..100,000.",
        inputHint = "A", sample = "[2, 3, 1, 5]\n[1]\n[2]",
        solve = { permMissingElem(parseInts(it)).toString() },
        randomInput = { r ->
            val n = r.nextInt(2, 9)
            val missing = r.nextInt(1, n + 2)
            (1..n + 1).filter { it != missing }.shuffled(r).toIntArray().show()
        },
        stress = {
            val a = (1..100_001).filter { it != 54_321 }.toIntArray()
            stressRun("N=100,000") { permMissingElem(a) }
        },
    ),
    CodilityTask(
        id = "TapeEquilibrium", title = "TapeEquilibrium", lesson = 3, lessonName = "Time Complexity",
        summary = "Split point with the smallest sum difference",
        statement = "Split non-empty A (N >= 2) at P, 0 < P < N, into A[0..P-1] and A[P..N-1]. Return the " +
            "minimal |sum(left) - sum(right)|.",
        inputHint = "A", sample = "[3, 1, 2, 4, 3]\n[-1000, 1000]",
        solve = {
            val a = ints(it)
            require(a.size >= 2) { "A: need at least 2 elements" }
            tapeEquilibrium(a).toString()
        },
        randomInput = { r -> r.intArray(2..6, -10..10).show() },
        stress = {
            val a = IntArray(100_000) { if (it % 2 == 0) 1000 else -999 }
            stressRun("N=100,000") { tapeEquilibrium(a) }
        },
    ),
    CodilityTask(
        id = "FrogRiverOne", title = "FrogRiverOne", lesson = 4, lessonName = "Counting Elements",
        summary = "Earliest time every position 1..X has a leaf",
        statement = "Leaf A[K] falls at position A[K] at second K. The frog can cross once every position " +
            "1..X has a leaf. Return the earliest such second, or -1.",
        inputHint = "X; A", sample = "5; [1, 3, 1, 4, 2, 3, 5, 4]\n2; [2, 2, 2]\n1; [1]",
        solve = {
            val (x, a) = parts(it, 2, "X; A")
            frogRiverOne(int(x, "X"), ints(a)).toString()
        },
        randomInput = { r ->
            val x = r.nextInt(2, 6)
            "$x; ${r.intArray(4..9, 1..x).show()}"
        },
        stress = {
            val a = Random(1).permutation(100_000)
            stressRun("X=100,000, N=100,000") { frogRiverOne(100_000, a) }
        },
    ),
    CodilityTask(
        id = "PermCheck", title = "PermCheck", lesson = 4, lessonName = "Counting Elements",
        summary = "Is A a permutation of 1..N?",
        statement = "Return 1 if A contains each of 1..N exactly once (N = size of A), else 0.",
        inputHint = "A", sample = "[4, 1, 3, 2]\n[4, 1, 3]\n[1, 1]",
        solve = { permCheck(ints(it)).toString() },
        randomInput = { r ->
            val p = r.permutation(r.nextInt(3, 7))
            if (r.nextBoolean()) p[r.nextInt(p.size)] = r.nextInt(1, p.size + 2)
            p.show()
        },
    ),
    CodilityTask(
        id = "MaxCounters", title = "MaxCounters", lesson = 4, lessonName = "Counting Elements",
        summary = "Increment / max-all counter operations",
        statement = "N counters start at 0. For each A[K]: if 1 <= A[K] <= N, increase counter A[K] by 1; " +
            "if A[K] = N + 1, set every counter to the current maximum. Return the counters.",
        inputHint = "N; A", sample = "5; [3, 4, 4, 6, 1, 4, 4]\n1; [2, 1, 2, 1]",
        solve = {
            val (n, a) = parts(it, 2, "N; A")
            maxCounters(int(n, "N"), ints(a)).show()
        },
        randomInput = { r ->
            val n = r.nextInt(2, 5)
            "$n; ${r.intArray(4..8, 1..n + 1).show()}"
        },
        stress = {
            val n = 100_000
            val a = IntArray(100_000) { if (it % 1000 == 999) n + 1 else it % n + 1 }
            stressRun("N=100,000, M=100,000") { maxCounters(n, a).max() }
        },
    ),
    CodilityTask(
        id = "MissingInteger", title = "MissingInteger", lesson = 4, lessonName = "Counting Elements",
        summary = "Smallest positive integer not in A",
        statement = "Return the smallest positive integer (> 0) that does not occur in A. " +
            "N is in 1..100,000; elements in -1,000,000..1,000,000.",
        inputHint = "A", sample = "[1, 3, 6, 4, 1, 2]\n1 2 3\n-1, -3",
        solve = { missingInteger(ints(it)).toString() },
        randomInput = { r -> r.intArray(3..7, -3..8).show() },
        stress = {
            val a = IntArray(100_000) { it + 1 }
            stressRun("N=100,000 (1..N)") { missingInteger(a) }
        },
    ),
    CodilityTask(
        id = "PassingCars", title = "PassingCars", lesson = 5, lessonName = "Prefix Sums",
        summary = "Count east/west passing pairs",
        statement = "0 is a car travelling east, 1 a car travelling west. Count pairs (P, Q), P < Q, where " +
            "A[P] = 0 and A[Q] = 1. Return -1 if the count exceeds 1,000,000,000.",
        inputHint = "A", sample = "[0, 1, 0, 1, 1]\n[1, 1, 0, 0]",
        solve = { passingCars(ints(it)).toString() },
        randomInput = { r -> r.intArray(3..8, 0..1).show() },
        stress = {
            val a = IntArray(100_000) { if (it < 50_000) 0 else 1 }
            stressRun("N=100,000 (25e8 pairs)") { passingCars(a) }
        },
    ),
    CodilityTask(
        id = "Distinct", title = "Distinct", lesson = 6, lessonName = "Sorting",
        summary = "Number of distinct values",
        statement = "Return the number of distinct values in A. N is in 0..100,000.",
        inputHint = "A", sample = "[2, 1, 1, 2, 3, 1]\n[5]",
        solve = { distinct(parseInts(it)).toString() },
        randomInput = { r -> r.intArray(3..8, 0..5).show() },
        stress = {
            val a = IntArray(100_000) { (it * 7919) % 50_000 }
            stressRun("N=100,000") { distinct(a) }
        },
    ),
    CodilityTask(
        id = "MaxProductOfThree", title = "MaxProductOfThree", lesson = 6, lessonName = "Sorting",
        summary = "Largest product of any triplet",
        statement = "Return the maximal product A[P] * A[Q] * A[R] over triplets P < Q < R. N >= 3, " +
            "elements in -1,000..1,000.",
        inputHint = "A", sample = "[-3, 1, 2, -2, 5, 6]\n[-5, 5, -5, 4]",
        solve = {
            val a = ints(it)
            require(a.size >= 3) { "A: need at least 3 elements" }
            maxProductOfThree(a).toString()
        },
        randomInput = { r -> r.intArray(3..6, -10..10).show() },
    ),
    CodilityTask(
        id = "Triangle", title = "Triangle", lesson = 6, lessonName = "Sorting",
        summary = "Can any three values form a triangle?",
        statement = "Return 1 if there are indices P, Q, R with A[P] + A[Q] > A[R], A[Q] + A[R] > A[P] " +
            "and A[R] + A[P] > A[Q]; otherwise 0.",
        inputHint = "A", sample = "[10, 2, 5, 1, 8, 20]\n[10, 50, 5, 1]\n[2147483647, 2147483647, 2147483647]",
        solve = { triangle(parseInts(it)).toString() },
        randomInput = { r -> r.intArray(3..6, 1..20).show() },
    ),
    CodilityTask(
        id = "Brackets", title = "Brackets", lesson = 7, lessonName = "Stacks and Queues",
        summary = "Is a bracket string properly nested?",
        statement = "S consists of ( ) [ ] { }. Return 1 if S is properly nested, else 0. " +
            "Length is in 0..200,000. Enter the string itself (no quotes).",
        inputHint = "S", sample = "{[()()]}\n([)()]\n((",
        solve = { brackets(it.trim()).toString() },
        randomInput = { r -> randomBrackets(r) },
        stress = {
            val s = "(".repeat(100_000) + ")".repeat(100_000)
            stressRun("|S|=200,000") { brackets(s) }
        },
    ),
    CodilityTask(
        id = "Dominator", title = "Dominator", lesson = 8, lessonName = "Leader",
        summary = "Index of a value in more than half of A",
        statement = "The dominator is a value occurring in more than half of A. Return the index of any " +
            "element equal to it, or -1 if there is none. (This solution returns the first index.)",
        inputHint = "A", sample = "[3, 4, 3, 2, 3, -1, 3, 3]\n[1, 2, 3]",
        solve = { dominator(parseInts(it)).toString() },
        randomInput = { r -> leaderArray(r) },
        accepts = { input, answer ->
            val a = parseInts(input)
            val expected = dominator(a)
            val given = parseInts(answer).singleOrNull()
            when {
                given == null -> false
                expected == -1 -> given == -1
                else -> given in a.indices && a[given] == a[expected]
            }
        },
    ),
    CodilityTask(
        id = "EquiLeader", title = "EquiLeader", lesson = 8, lessonName = "Leader",
        summary = "Splits where both halves share a leader",
        statement = "An equi leader is an index S where A[0..S] and A[S+1..N-1] have the same leader " +
            "(a value in more than half of each part). Count them.",
        inputHint = "A", sample = "[4, 3, 4, 4, 4, 2]\n[1, 2]",
        solve = { equiLeader(ints(it)).toString() },
        randomInput = { r -> leaderArray(r) },
        stress = {
            val a = IntArray(100_000) { if (it % 3 == 0) 1 else 5 }
            stressRun("N=100,000") { equiLeader(a) }
        },
    ),
    CodilityTask(
        id = "MaxProfit", title = "MaxProfit", lesson = 9, lessonName = "Maximum Slice",
        summary = "Best single buy-then-sell profit",
        statement = "A[i] is a share price on day i. Return the maximum profit from buying once and " +
            "selling on a later day, or 0 if no profit is possible.",
        inputHint = "A", sample = "[23171, 21011, 21123, 21366, 21013, 21367]\n[5, 4, 3]",
        solve = { maxProfit(parseInts(it)).toString() },
        randomInput = { r -> r.intArray(3..7, 1..20).show() },
    ),
    CodilityTask(
        id = "MaxSliceSum", title = "MaxSliceSum", lesson = 9, lessonName = "Maximum Slice",
        summary = "Largest sum of a non-empty slice",
        statement = "Return the maximum sum of any non-empty contiguous slice of A. N is in " +
            "1..1,000,000; elements in -1,000,000..1,000,000.",
        inputHint = "A", sample = "[3, 2, -6, 4, 0]\n[-10]\n[-2, -1, -3]",
        solve = { maxSliceSum(ints(it)).toString() },
        randomInput = { r -> r.intArray(3..7, -9..9).show() },
        stress = {
            val a = IntArray(1_000_000) { if (it % 3 == 0) -5 else 7 }
            stressRun("N=1,000,000") { maxSliceSum(a) }
        },
    ),
    CodilityTask(
        id = "CountFactors", title = "CountFactors", lesson = 10, lessonName = "Prime and Composite Numbers",
        summary = "Number of divisors of N",
        statement = "Return the number of positive divisors of N. N is in 1..2,147,483,647.",
        inputHint = "N", sample = "24\n1\n36\n2147483647",
        solve = { countFactors(int(it, "N")).toString() },
        randomInput = { r -> r.nextInt(1, 101).toString() },
        stress = { stressRun("N=2,147,483,647") { countFactors(Int.MAX_VALUE) } },
    ),
    // ---- Lesson 5–17 additions ----
    CodilityTask(
        id = "CountDiv", title = "CountDiv", lesson = 5, lessonName = "Prefix Sums",
        summary = "Integers in A..B divisible by K",
        statement = "Return how many integers in the range A..B (inclusive) are divisible by K. " +
            "0 <= A <= B <= 2,000,000,000; 1 <= K <= 2,000,000,000.",
        inputHint = "A B K", sample = "6 11 2\n0 0 11\n0 2000000000 1\n11 345 17",
        solve = {
            val v = parseInts(it)
            require(v.size == 3) { "expected A B K" }
            countDiv(v[0], v[1], v[2]).toString()
        },
        randomInput = { r ->
            val a = r.nextInt(0, 30)
            "$a ${r.nextInt(a, 60)} ${r.nextInt(1, 10)}"
        },
    ),
    CodilityTask(
        id = "GenomicRangeQuery", title = "GenomicRangeQuery", lesson = 5, lessonName = "Prefix Sums",
        summary = "Minimal nucleotide impact per range",
        statement = "S is a DNA string of A, C, G, T with impact factors 1, 2, 3, 4. For each query K " +
            "return the minimal impact factor in S[P[K]..Q[K]].",
        inputHint = "S; P; Q", sample = "CAGCCTA; [2, 5, 0]; [4, 5, 6]\nTTTT; [0, 1]; [3, 2]",
        solve = {
            val (dna, p, q) = parts(it, 3, "S; P; Q")
            val s = dna.trim()
            require(s.isNotEmpty() && s.all { c -> c in "ACGT" }) { "S: only A, C, G, T" }
            val pa = ints(p, "P")
            val qa = ints(q, "Q")
            require(pa.size == qa.size) { "P and Q must have the same length" }
            require(pa.indices.all { i -> pa[i] in 0..qa[i] && qa[i] < s.length }) { "need 0 <= P[i] <= Q[i] < |S|" }
            genomicRangeQuery(s, pa, qa).show()
        },
        randomInput = { r ->
            val s = CharArray(r.nextInt(3, 8)) { "ACGT"[r.nextInt(4)] }.concatToString()
            val m = r.nextInt(1, 4)
            val p = IntArray(m) { r.nextInt(s.length) }
            val q = IntArray(m) { r.nextInt(p[it], s.length) }
            "$s; ${p.show()}; ${q.show()}"
        },
    ),
    CodilityTask(
        id = "MinAvgTwoSlice", title = "MinAvgTwoSlice", lesson = 5, lessonName = "Prefix Sums",
        summary = "Start of the slice with minimal average",
        statement = "A slice (P, Q) has P < Q, so at least two elements. Return the starting index of " +
            "the slice with the minimal average; if several, the smallest such index.",
        inputHint = "A", sample = "[4, 2, 2, 5, 1, 5, 8]\n[-3, -5, -8, -4, -10]",
        solve = {
            val a = ints(it)
            require(a.size >= 2) { "A: need at least 2 elements" }
            minAvgTwoSlice(a).toString()
        },
        randomInput = { r -> r.intArray(2..7, -5..9).show() },
        stress = {
            val a = IntArray(100_000) { (it * 37) % 101 - 50 }
            stressRun("N=100,000") { minAvgTwoSlice(a) }
        },
    ),
    CodilityTask(
        id = "NumberOfDiscIntersections", title = "NumberOfDiscIntersections", lesson = 6, lessonName = "Sorting",
        summary = "Count intersecting disc pairs",
        statement = "Disc J is centred at (J, 0) with radius A[J]. Count unordered pairs of discs that " +
            "share at least one point. Return -1 if the count exceeds 10,000,000.",
        inputHint = "A", sample = "[1, 5, 2, 1, 4, 0]\n[0, 0]\n[1, 1]",
        solve = { numberOfDiscIntersections(parseInts(it)).toString() },
        randomInput = { r -> r.intArray(2..6, 0..3).show() },
        stress = {
            val a = IntArray(100_000) { it % 7 }
            stressRun("N=100,000") { numberOfDiscIntersections(a) }
        },
    ),
    CodilityTask(
        id = "Fish", title = "Fish", lesson = 7, lessonName = "Stacks and Queues",
        summary = "Surviving fish after up/downstream fights",
        statement = "Fish P has a unique size A[P] and swims upstream (B[P] = 0) or downstream " +
            "(B[P] = 1). When a downstream fish meets an upstream fish further along, the bigger one " +
            "eats the smaller. Return how many fish stay alive.",
        inputHint = "A; B", sample = "[4, 3, 2, 1, 5]; [0, 1, 0, 0, 0]\n[1, 2]; [1, 0]",
        solve = {
            val (a, b) = parts(it, 2, "A; B")
            val sizes = ints(a, "A")
            val dirs = ints(b, "B")
            require(sizes.size == dirs.size) { "A and B must have the same length" }
            require(dirs.all { d -> d == 0 || d == 1 }) { "B: only 0 or 1" }
            fish(sizes, dirs).toString()
        },
        randomInput = { r ->
            val n = r.nextInt(2, 7)
            "${(1..9).shuffled(r).take(n).toIntArray().show()}; ${r.intArray(n..n, 0..1).show()}"
        },
        stress = {
            val a = IntArray(100_000) { it + 1 }
            val b = IntArray(100_000) { it % 2 }
            stressRun("N=100,000") { fish(a, b) }
        },
    ),
    CodilityTask(
        id = "Nesting", title = "Nesting", lesson = 7, lessonName = "Stacks and Queues",
        summary = "Properly nested parentheses?",
        statement = "S contains only ( and ). Return 1 if it is properly nested, else 0. " +
            "Length is in 0..1,000,000. Enter the string itself.",
        inputHint = "S", sample = "(()(())())\n())\n)(",
        solve = { nesting(it.trim()).toString() },
        randomInput = { r -> CharArray(r.nextInt(2, 9)) { if (r.nextBoolean()) '(' else ')' }.concatToString() },
        stress = {
            val s = "(".repeat(500_000) + ")".repeat(500_000)
            stressRun("|S|=1,000,000") { nesting(s) }
        },
    ),
    CodilityTask(
        id = "StoneWall", title = "StoneWall", lesson = 7, lessonName = "Stacks and Queues",
        summary = "Fewest blocks to build a skyline",
        statement = "H[I] is the wall height I to I+1 metres from its left end. Build it from " +
            "rectangular stone blocks; return the minimum number of blocks needed.",
        inputHint = "H", sample = "[8, 8, 5, 7, 9, 8, 7, 4, 8]\n[1, 2, 3, 2, 1]",
        solve = { stoneWall(ints(it, "H")).toString() },
        randomInput = { r -> r.intArray(3..7, 1..5).show() },
        stress = {
            val h = IntArray(100_000) { (it * 7919) % 1000 + 1 }
            stressRun("N=100,000") { stoneWall(h) }
        },
    ),
    CodilityTask(
        id = "MaxDoubleSliceSum", title = "MaxDoubleSliceSum", lesson = 9, lessonName = "Maximum Slice",
        summary = "Best sum of two slices around a gap",
        statement = "A double slice (X, Y, Z), 0 <= X < Y < Z < N, sums A[X+1..Y-1] + A[Y+1..Z-1]. " +
            "Return the maximal sum of any double slice. N >= 3.",
        inputHint = "A", sample = "[3, 2, 6, -1, 4, 5, -1, 2]\n[5, 5, 5]\n[-2, -3, -4, -5]",
        solve = {
            val a = ints(it)
            require(a.size >= 3) { "A: need at least 3 elements" }
            maxDoubleSliceSum(a).toString()
        },
        randomInput = { r -> r.intArray(3..7, -5..9).show() },
        stress = {
            val a = IntArray(100_000) { if (it % 4 == 0) -3 else 5 }
            stressRun("N=100,000") { maxDoubleSliceSum(a) }
        },
    ),
    CodilityTask(
        id = "MinPerimeterRectangle", title = "MinPerimeterRectangle", lesson = 10,
        lessonName = "Prime and Composite Numbers",
        summary = "Smallest perimeter for area N",
        statement = "Return the minimal perimeter of a rectangle with integer sides and area N. " +
            "N is in 1..1,000,000,000.",
        inputHint = "N", sample = "30\n1\n36\n1000000000",
        solve = { minPerimeterRectangle(int(it, "N")).toString() },
        randomInput = { r -> r.nextInt(1, 61).toString() },
    ),
    CodilityTask(
        id = "CountSemiprimes", title = "CountSemiprimes", lesson = 11, lessonName = "Sieve of Eratosthenes",
        summary = "Semiprimes in each query range",
        statement = "A semiprime is a product of two (not necessarily distinct) primes: 4, 6, 9, 10, … " +
            "For each query K return how many semiprimes lie in P[K]..Q[K], with 1 <= P <= Q <= N.",
        inputHint = "N; P; Q", sample = "26; [1, 4, 16]; [26, 10, 20]\n1; [1]; [1]",
        solve = {
            val (n, p, q) = parts(it, 3, "N; P; Q")
            val nn = int(n, "N")
            val pa = ints(p, "P")
            val qa = ints(q, "Q")
            require(nn in 1..50_000) { "N: 1..50,000" }
            require(pa.size == qa.size && pa.indices.all { i -> pa[i] in 1..qa[i] && qa[i] <= nn }) {
                "need 1 <= P[i] <= Q[i] <= N"
            }
            countSemiprimes(nn, pa, qa).show()
        },
        randomInput = { r ->
            val n = r.nextInt(4, 31)
            val m = r.nextInt(1, 3)
            val p = IntArray(m) { r.nextInt(1, n + 1) }
            val q = IntArray(m) { r.nextInt(p[it], n + 1) }
            "$n; ${p.show()}; ${q.show()}"
        },
        stress = {
            val p = IntArray(30_000) { it % 50_000 + 1 }
            val q = IntArray(30_000) { 50_000 }
            stressRun("N=50,000, M=30,000") { countSemiprimes(50_000, p, q)[0] }
        },
    ),
    CodilityTask(
        id = "ChocolatesByNumbers", title = "ChocolatesByNumbers", lesson = 12, lessonName = "Euclidean Algorithm",
        summary = "Chocolates eaten walking a circle by M",
        statement = "N chocolates sit in a circle numbered 0..N-1. Eat chocolate 0, then keep moving M " +
            "positions and eating, until you reach an already-eaten wrapper. Return how many you eat.",
        inputHint = "N M", sample = "10 4\n1 1\n947853 4453\n1000000000 1",
        solve = {
            val v = parseInts(it)
            require(v.size == 2 && v[0] >= 1 && v[1] >= 1) { "expected N M (both >= 1)" }
            chocolatesByNumbers(v[0], v[1]).toString()
        },
        randomInput = { r -> "${r.nextInt(1, 21)} ${r.nextInt(1, 11)}" },
    ),
    CodilityTask(
        id = "CommonPrimeDivisors", title = "CommonPrimeDivisors", lesson = 12, lessonName = "Euclidean Algorithm",
        summary = "Pairs with the same prime divisors",
        statement = "Count indices K where A[K] and B[K] have exactly the same set of prime divisors " +
            "(e.g. 15 = 3·5 and 75 = 3·5·5 do).",
        inputHint = "A; B", sample = "[15, 10, 3]; [75, 30, 5]\n[1]; [1]\n[2, 9]; [8, 12]",
        solve = {
            val (a, b) = parts(it, 2, "A; B")
            val aa = ints(a, "A")
            val bb = ints(b, "B")
            require(aa.size == bb.size && (aa + bb).all { x -> x >= 1 }) { "A, B: same length, values >= 1" }
            commonPrimeDivisors(aa, bb).toString()
        },
        randomInput = { r ->
            val n = r.nextInt(1, 4)
            "${r.intArray(n..n, 1..30).show()}; ${r.intArray(n..n, 1..30).show()}"
        },
    ),
    CodilityTask(
        id = "FibFrog", title = "FibFrog", lesson = 13, lessonName = "Fibonacci Numbers",
        summary = "Fewest Fibonacci jumps across a river",
        statement = "A frog starts at -1 and wants to reach N. A[i] = 1 means a leaf at position i. Each " +
            "jump covers a Fibonacci distance (1, 2, 3, 5, 8, …) and must land on a leaf or the far bank. " +
            "Return the minimal number of jumps, or -1.",
        inputHint = "A", sample = "[0, 0, 0, 1, 1, 0, 1, 0, 0, 0, 0]\n[]\n[0, 0, 0, 0]",
        solve = {
            val a = parseInts(it)
            require(a.all { x -> x == 0 || x == 1 }) { "A: only 0 or 1" }
            fibFrog(a).toString()
        },
        randomInput = { r -> r.intArray(3..10, 0..1).show() },
        stress = {
            val a = IntArray(100_000) { if (it % 3 == 0) 1 else 0 }
            stressRun("N=100,000") { fibFrog(a) }
        },
    ),
    CodilityTask(
        id = "MinMaxDivision", title = "MinMaxDivision", lesson = 14, lessonName = "Binary Search",
        summary = "Split into K blocks, minimise the largest sum",
        statement = "Divide A (values 0..M) into K contiguous blocks, empty blocks allowed. Return the " +
            "minimal possible large sum (the largest block sum).",
        inputHint = "K; M; A", sample = "3; 5; [2, 1, 5, 1, 2, 2, 2]\n1; 10; [5, 3]\n5; 3; [3, 3]",
        solve = {
            val (k, m, a) = parts(it, 3, "K; M; A")
            val kk = int(k, "K")
            val arr = ints(a)
            require(kk >= 1 && arr.all { x -> x >= 0 }) { "K >= 1, A values >= 0" }
            minMaxDivision(kk, int(m, "M"), arr).toString()
        },
        randomInput = { r ->
            val a = r.intArray(2..6, 0..6)
            "${r.nextInt(1, 4)}; 6; ${a.show()}"
        },
        stress = {
            val a = IntArray(100_000) { it % 10_000 }
            stressRun("N=100,000, K=50") { minMaxDivision(50, 10_000, a) }
        },
    ),
    CodilityTask(
        id = "AbsDistinct", title = "AbsDistinct", lesson = 15, lessonName = "Caterpillar Method",
        summary = "Distinct absolute values in a sorted array",
        statement = "A is sorted in non-decreasing order. Return the number of distinct absolute values " +
            "among its elements.",
        inputHint = "A (sorted)", sample = "[-5, -3, -1, 0, 3, 6]\n[-2147483648, 2147483647]\n[-1, -1, 1, 1]",
        solve = {
            val a = ints(it)
            require((1 until a.size).all { i -> a[i - 1] <= a[i] }) { "A must be sorted" }
            absDistinct(a).toString()
        },
        randomInput = { r -> r.intArray(3..7, -6..6).sortedArray().show() },
        stress = {
            val a = IntArray(100_000) { it - 50_000 }
            stressRun("N=100,000") { absDistinct(a) }
        },
    ),
    CodilityTask(
        id = "CountTriangles", title = "CountTriangles", lesson = 15, lessonName = "Caterpillar Method",
        summary = "Number of triangular triplets",
        statement = "Count triplets P < Q < R such that A[P] + A[Q] > A[R], A[Q] + A[R] > A[P] and " +
            "A[R] + A[P] > A[Q]. N is in 0..1,000; values 1..1,000,000,000.",
        inputHint = "A", sample = "[10, 2, 5, 1, 8, 12]\n[1, 1, 1]\n[1, 2]",
        solve = { countTriangles(parseInts(it)).toString() },
        randomInput = { r -> r.intArray(3..6, 1..12).show() },
        stress = {
            val a = IntArray(1_000) { it % 300 + 1 }
            stressRun("N=1,000") { countTriangles(a) }
        },
    ),
    CodilityTask(
        id = "MinAbsSumOfTwo", title = "MinAbsSumOfTwo", lesson = 15, lessonName = "Caterpillar Method",
        summary = "Pair sum closest to zero",
        statement = "Return the minimal |A[P] + A[Q]| over 0 <= P <= Q < N (P may equal Q).",
        inputHint = "A", sample = "[1, 4, -3]\n[-8, 4, 5, -10, 3]\n[7]",
        solve = { minAbsSumOfTwo(ints(it)).toString() },
        randomInput = { r -> r.intArray(1..6, -12..12).show() },
        stress = {
            val a = IntArray(100_000) { (it * 7919) % 200_001 - 100_000 }
            stressRun("N=100,000") { minAbsSumOfTwo(a) }
        },
    ),
    CodilityTask(
        id = "MaxNonoverlappingSegments", title = "MaxNonoverlappingSegments", lesson = 16,
        lessonName = "Greedy Algorithms",
        summary = "Largest set of non-overlapping segments",
        statement = "Segment I is [A[I], B[I]], and segments are sorted by end B. Return the size of the " +
            "largest set of pairwise non-overlapping segments (sharing an endpoint counts as overlap).",
        inputHint = "A; B", sample = "[1, 3, 7, 9, 9]; [5, 6, 8, 9, 10]\n[]; []",
        solve = {
            val (a, b) = parts(it, 2, "A; B")
            val aa = parseInts(a)
            val bb = parseInts(b)
            require(aa.size == bb.size) { "A and B must have the same length" }
            require(aa.indices.all { i -> aa[i] <= bb[i] }) { "need A[i] <= B[i]" }
            require((1 until bb.size).all { i -> bb[i - 1] <= bb[i] }) { "B must be sorted" }
            maxNonoverlappingSegments(aa, bb).toString()
        },
        randomInput = { r ->
            val n = r.nextInt(2, 6)
            val b = r.intArray(n..n, 1..12).sortedArray()
            val a = IntArray(n) { r.nextInt(maxOf(0, b[it] - 4), b[it] + 1) }
            "${a.show()}; ${b.show()}"
        },
    ),
    CodilityTask(
        id = "TieRopes", title = "TieRopes", lesson = 16, lessonName = "Greedy Algorithms",
        summary = "Most ropes of length >= K by tying neighbours",
        statement = "Adjacent ropes can be tied into one rope of combined length. Return the maximum " +
            "number of ropes of length >= K you can make.",
        inputHint = "K; A", sample = "4; [1, 2, 3, 4, 1, 1, 3]\n10; [1, 2]",
        solve = {
            val (k, a) = parts(it, 2, "K; A")
            tieRopes(int(k, "K"), ints(a)).toString()
        },
        randomInput = { r -> "${r.nextInt(2, 8)}; ${r.intArray(3..7, 1..5).show()}" },
        stress = {
            val a = IntArray(100_000) { it % 9 + 1 }
            stressRun("N=100,000") { tieRopes(17, a) }
        },
    ),
    CodilityTask(
        id = "NumberSolitaire", title = "NumberSolitaire", lesson = 17, lessonName = "Dynamic Programming",
        summary = "Max score moving 1–6 squares per throw",
        statement = "Start on square 0 of N squares, end on square N-1. Each turn move forward 1 to 6 " +
            "squares (die throw). Return the maximal possible sum of the numbers on visited squares.",
        inputHint = "A", sample = "[1, -2, 0, 9, -1, -2]\n[-1, -9, -9, -9, -9, -9, -9, -1]\n[5, 5]",
        solve = {
            val a = ints(it)
            require(a.size >= 2) { "A: need at least 2 elements" }
            numberSolitaire(a).toString()
        },
        randomInput = { r -> r.intArray(2..8, -5..9).show() },
        stress = {
            val a = IntArray(100_000) { (it * 31) % 21 - 10 }
            stressRun("N=100,000") { numberSolitaire(a) }
        },
    ),
    // ---- Harder lesson tasks ----
    CodilityTask(
        id = "Peaks", title = "Peaks", lesson = 10, lessonName = "Prime and Composite Numbers",
        summary = "Most equal blocks that each contain a peak",
        statement = "A peak is an index P (0 < P < N-1) with A[P-1] < A[P] > A[P+1]. Divide A into the most " +
            "blocks of equal size such that every block contains at least one peak. Return the number of " +
            "blocks, or 0 if impossible.",
        inputHint = "A", sample = "[1, 2, 3, 4, 3, 4, 1, 2, 3, 4, 6, 2]\n[1, 2, 1]\n[1, 1, 1]",
        solve = { peaks(ints(it)).toString() },
        randomInput = { r -> r.intArray(3..10, 1..6).show() },
        stress = {
            val a = IntArray(100_000) { if (it % 4 == 1) 5 else 1 }
            stressRun("N=100,000") { peaks(a) }
        },
    ),
    CodilityTask(
        id = "Flags", title = "Flags", lesson = 10, lessonName = "Prime and Composite Numbers",
        summary = "Most flags on peaks, K apart for K flags",
        statement = "Flags may only be set on peaks, and if you take K flags, any two must be at least K " +
            "indices apart. Return the maximum number of flags that can be set.",
        inputHint = "A", sample = "[1, 5, 3, 4, 3, 4, 1, 2, 3, 4, 6, 2]\n[1, 3, 2]\n[1, 1]",
        solve = { flags(ints(it)).toString() },
        randomInput = { r -> r.intArray(3..12, 1..6).show() },
        stress = {
            val a = IntArray(400_000) { if (it % 2 == 1) 5 else 1 }
            stressRun("N=400,000") { flags(a) }
        },
    ),
    CodilityTask(
        id = "CountNonDivisible", title = "CountNonDivisible", lesson = 11, lessonName = "Sieve of Eratosthenes",
        summary = "For each element, how many others don't divide it",
        statement = "For every A[i], count the elements of A that are not divisors of A[i]. Values are in " +
            "1..2N. Return the counts as an array.",
        inputHint = "A", sample = "[3, 1, 2, 3, 6]\n[2]\n[4, 4, 2]",
        solve = {
            val a = ints(it)
            require(a.all { x -> x >= 1 }) { "A: values >= 1" }
            countNonDivisible(a).show()
        },
        randomInput = { r -> r.intArray(2..6, 1..8).show() },
        stress = {
            val a = IntArray(50_000) { it % 100_000 + 1 }
            stressRun("N=50,000") { countNonDivisible(a).sum() }
        },
    ),
    CodilityTask(
        id = "Ladder", title = "Ladder", lesson = 13, lessonName = "Fibonacci Numbers",
        summary = "Ways up an A-rung ladder, mod 2^B",
        statement = "You climb a ladder of A[i] rungs taking 1 or 2 rungs per step. Return, for each i, the " +
            "number of different ways modulo 2^B[i]. A[i] in 1..L, B[i] in 1..30.",
        inputHint = "A; B", sample = "[4, 4, 5, 5, 1]; [3, 2, 4, 3, 1]\n[30]; [30]",
        solve = {
            val (a, b) = parts(it, 2, "A; B")
            val aa = ints(a, "A")
            val bb = ints(b, "B")
            require(aa.size == bb.size) { "A and B must have the same length" }
            require(aa.all { x -> x >= 1 } && bb.all { x -> x in 1..30 }) { "A >= 1, B in 1..30" }
            ladder(aa, bb).show()
        },
        randomInput = { r ->
            val n = r.nextInt(1, 4)
            "${r.intArray(n..n, 1..8).show()}; ${r.intArray(n..n, 1..4).show()}"
        },
    ),
    CodilityTask(
        id = "NailingPlanks", title = "NailingPlanks", lesson = 14, lessonName = "Binary Search",
        summary = "Fewest nails, in order, to nail every plank",
        statement = "Plank K covers positions A[K]..B[K]; nail J is hammered at C[J]. A plank is nailed if " +
            "some nail lies within it. Return the minimum number of nails, used in the given order, that " +
            "nail all planks, or -1.",
        inputHint = "A; B; C", sample = "[1, 4, 5, 8]; [4, 5, 9, 10]; [4, 6, 7, 10, 2]\n[2]; [2]; [1]",
        solve = {
            val (a, b, c) = parts(it, 3, "A; B; C")
            val aa = ints(a, "A")
            val bb = ints(b, "B")
            val cc = ints(c, "C")
            require(aa.size == bb.size && aa.indices.all { i -> aa[i] in 1..bb[i] } && cc.all { x -> x >= 1 }) {
                "need 1 <= A[i] <= B[i], C >= 1"
            }
            nailingPlanks(aa, bb, cc).toString()
        },
        randomInput = { r ->
            val n = r.nextInt(1, 4)
            val a = IntArray(n) { r.nextInt(1, 8) }
            val b = IntArray(n) { r.nextInt(a[it], a[it] + 3) }
            "${a.show()}; ${b.show()}; ${r.intArray(1..5, 1..10).show()}"
        },
        stress = {
            val a = IntArray(30_000) { it + 1 }
            val b = IntArray(30_000) { it + 2 }
            val c = IntArray(30_000) { 30_001 - it }
            stressRun("N=M=30,000") { nailingPlanks(a, b, c) }
        },
    ),
    CodilityTask(
        id = "CountDistinctSlices", title = "CountDistinctSlices", lesson = 15, lessonName = "Caterpillar Method",
        summary = "Slices made only of distinct values",
        statement = "A holds values in 0..M. Count the slices (P, Q) whose elements are all distinct. " +
            "Return 1,000,000,000 if the count is larger.",
        inputHint = "M; A", sample = "6; [3, 4, 5, 5, 2]\n1; [0, 0, 0]",
        solve = {
            val (m, a) = parts(it, 2, "M; A")
            val mm = int(m, "M")
            val aa = ints(a)
            require(aa.all { x -> x in 0..mm }) { "A values must be in 0..M" }
            countDistinctSlices(mm, aa).toString()
        },
        randomInput = { r -> "5; ${r.intArray(2..7, 0..5).show()}" },
        stress = {
            val a = IntArray(100_000) { it % 1000 }
            stressRun("N=100,000") { countDistinctSlices(100_000, a) }
        },
    ),
    CodilityTask(
        id = "MinAbsSum", title = "MinAbsSum", lesson = 17, lessonName = "Dynamic Programming",
        summary = "Pick signs to bring the sum closest to 0",
        statement = "Choose S[i] in {-1, 1} for every element to minimise |sum(A[i] * S[i])|. Elements are " +
            "in -100..100, N up to 20,000. Return that minimum.",
        inputHint = "A", sample = "[1, 5, 2, -2]\n[]\n[3, 3, 3, 4, 5]",
        solve = { minAbsSum(parseInts(it).also { a -> require(a.all { x -> x in -100..100 }) { "values in -100..100" } }).toString() },
        randomInput = { r -> r.intArray(1..6, -9..9).show() },
        stress = {
            val a = IntArray(20_000) { (it * 37) % 201 - 100 }
            stressRun("N=20,000") { minAbsSum(a) }
        },
    ),
    CodilityTask(
        id = "ArrayInversionCount", title = "ArrayInversionCount", lesson = 99, lessonName = "Future Training",
        summary = "Count out-of-order pairs",
        statement = "An inversion is a pair P < Q with A[Q] < A[P]. Return the number of inversions, or -1 " +
            "if it exceeds 1,000,000,000.",
        inputHint = "A", sample = "[-1, 6, 3, 4, 7, 4]\n[1, 2, 3]\n[3, 2, 1]",
        solve = { arrayInversionCount(parseInts(it)).toString() },
        randomInput = { r -> r.intArray(2..7, 0..9).show() },
        stress = {
            val a = IntArray(100_000) { 100_000 - it }
            stressRun("N=100,000 reversed") { arrayInversionCount(a) }
        },
    ),
)

private fun randomBrackets(r: Random): String {
    val pairs = listOf("()", "[]", "{}")
    val sb = StringBuilder()
    val stack = ArrayDeque<Char>()
    repeat(r.nextInt(2, 6)) {
        if (stack.isNotEmpty() && r.nextBoolean()) {
            sb.append(stack.removeLast())
        } else {
            val p = pairs.random(r)
            sb.append(p[0])
            stack.addLast(p[1])
        }
    }
    while (stack.isNotEmpty()) sb.append(stack.removeLast())
    if (r.nextBoolean() && sb.length > 1) {
        // Break it half of the time: swap two characters.
        val i = r.nextInt(sb.length - 1)
        val c = sb[i]
        sb[i] = sb[i + 1]
        sb[i + 1] = c
    }
    return sb.toString()
}

private fun leaderArray(r: Random): String {
    val n = r.nextInt(3, 9)
    return if (r.nextBoolean()) {
        val v = r.nextInt(1, 6)
        IntArray(n) { if (r.nextInt(100) < 65) v else r.nextInt(1, 6) }.show()
    } else {
        r.intArray(n..n, 1..4).show()
    }
}
