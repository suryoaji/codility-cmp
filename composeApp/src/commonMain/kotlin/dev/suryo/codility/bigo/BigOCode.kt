package dev.suryo.codility.bigo

// Every function takes an Ops counter and bumps it once per "basic step"
// (one comparison / one element visited). Counting steps instead of timing
// makes the growth exact and identical on every device and language.

// region bigo:WhatIsBigO
/** Counts basic steps. Big O describes how this count grows with n. */
class Ops {
    var count = 0L
}

/** O(n): one step per element. Double the input, double the steps. */
fun sumAll(a: IntArray, ops: Ops): Long {
    var sum = 0L
    for (x in a) {
        ops.count++
        sum += x
    }
    return sum
}

/** O(n²): one step per pair (i, j). Double the input, four times the steps. */
fun sumAllPairs(a: IntArray, ops: Ops): Long {
    var sum = 0L
    for (x in a) {
        for (y in a) {
            ops.count++
            sum += x.toLong() * y
        }
    }
    return sum
}
// endregion

// region bigo:Constant
/** O(1): Gauss's formula does the same single step for any n. */
fun sumToNFormula(n: Int, ops: Ops): Long {
    ops.count++
    return n.toLong() * (n + 1) / 2
}

/** O(n): the same answer by adding 1..n one at a time. */
fun sumToNLoop(n: Int, ops: Ops): Long {
    var sum = 0L
    for (i in 1..n) {
        ops.count++
        sum += i
    }
    return sum
}
// endregion

// region bigo:Logarithmic
/** O(log n): each comparison throws away half of what is left. */
fun binarySearch(a: IntArray, target: Int, ops: Ops): Int {
    var lo = 0
    var hi = a.size - 1
    while (lo <= hi) {
        ops.count++
        val mid = (lo + hi) / 2
        when {
            a[mid] == target -> return mid
            a[mid] < target -> lo = mid + 1
            else -> hi = mid - 1
        }
    }
    return -1
}

/** O(n): checks elements one by one. Same answer, no use of sortedness. */
fun linearSearch(a: IntArray, target: Int, ops: Ops): Int {
    for (i in a.indices) {
        ops.count++
        if (a[i] == target) return i
    }
    return -1
}
// endregion

// region bigo:Linear
/** O(n): look at each element exactly once. */
fun maxValue(a: IntArray, ops: Ops): Int {
    var best = a[0]
    for (x in a) {
        ops.count++
        if (x > best) best = x
    }
    return best
}

/** 2n steps, still O(n): constant factors are dropped. */
fun minPlusMaxTwoPasses(a: IntArray, ops: Ops): Int {
    var min = a[0]
    for (x in a) {
        ops.count++
        if (x < min) min = x
    }
    var max = a[0]
    for (x in a) {
        ops.count++
        if (x > max) max = x
    }
    return min + max
}
// endregion

// region bigo:Linearithmic
/** O(n log n): log n levels of halving, n steps of merging per level. */
fun mergeSort(a: IntArray, ops: Ops): IntArray {
    if (a.size <= 1) return a.copyOf()
    val mid = a.size / 2
    val left = mergeSort(a.copyOfRange(0, mid), ops)
    val right = mergeSort(a.copyOfRange(mid, a.size), ops)
    val out = IntArray(a.size)
    var i = 0
    var j = 0
    for (k in out.indices) {
        ops.count++
        if (j >= right.size || (i < left.size && left[i] <= right[j])) {
            out[k] = left[i++]
        } else {
            out[k] = right[j++]
        }
    }
    return out
}

/** O(n²) on random input: each element may shift past everything before it. */
fun insertionSort(a: IntArray, ops: Ops): IntArray {
    val s = a.copyOf()
    for (i in 1 until s.size) {
        val x = s[i]
        var j = i - 1
        ops.count++
        while (j >= 0 && s[j] > x) {
            ops.count++
            s[j + 1] = s[j]
            j--
        }
        s[j + 1] = x
    }
    return s
}
// endregion

// region bigo:Quadratic
/** O(n²): compares every pair, n(n-1)/2 steps. */
fun countEqualPairsNaive(a: IntArray, ops: Ops): Long {
    var count = 0L
    for (i in a.indices) {
        for (j in i + 1 until a.size) {
            ops.count++
            if (a[i] == a[j]) count++
        }
    }
    return count
}

/** O(n): a hash map remembers how often each value was seen. O(n) extra memory. */
fun countEqualPairsHash(a: IntArray, ops: Ops): Long {
    val seen = HashMap<Int, Int>()
    var count = 0L
    for (x in a) {
        ops.count++
        val k = seen[x] ?: 0
        count += k
        seen[x] = k + 1
    }
    return count
}
// endregion

// region bigo:Exponential
/** O(2ⁿ): every element is either in or out, so 2ⁿ subsets are tried. */
fun subsetSumCount(a: IntArray, target: Int, ops: Ops): Long {
    fun go(i: Int, sum: Int): Long {
        if (i == a.size) {
            ops.count++
            return if (sum == target) 1 else 0
        }
        return go(i + 1, sum + a[i]) + go(i + 1, sum)
    }
    return go(0, 0)
}

/** O(n · target): dynamic programming counts the same subsets without listing them. */
fun subsetSumCountDp(a: IntArray, target: Int, ops: Ops): Long {
    val ways = LongArray(target + 1)
    ways[0] = 1
    for (x in a) {
        for (s in target downTo x) {
            ops.count++
            ways[s] += ways[s - x]
        }
    }
    return ways[target]
}
// endregion

// region bigo:MissingIntegerThreeWays
/** O(n²): for k = 1, 2, … scan the whole array looking for k. */
fun missingIntegerBrute(a: IntArray, ops: Ops): Int {
    var k = 1
    while (true) {
        var found = false
        for (x in a) {
            ops.count++
            if (x == k) {
                found = true
                break
            }
        }
        if (!found) return k
        k++
    }
}

/** O(n log n): sort (mergeSort from the O(n log n) lesson), then one pass. */
fun missingIntegerSorted(a: IntArray, ops: Ops): Int {
    val s = mergeSort(a, ops)
    var want = 1
    for (x in s) {
        ops.count++
        if (x == want) {
            want++
        } else if (x > want) {
            break
        }
    }
    return want
}

/** O(n) time, O(n) memory: mark what is present in 1..n+1, then find the gap. */
fun missingIntegerTable(a: IntArray, ops: Ops): Int {
    val seen = BooleanArray(a.size + 2)
    for (x in a) {
        ops.count++
        if (x in 1..a.size + 1) seen[x] = true
    }
    for (k in 1..a.size + 1) {
        ops.count++
        if (!seen[k]) return k
    }
    return a.size + 1
}
// endregion
