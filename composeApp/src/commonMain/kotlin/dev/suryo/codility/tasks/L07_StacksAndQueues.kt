package dev.suryo.codility.tasks

// region solution:Brackets
/**
 * 1 if S is properly nested using (), [] and {}, else 0.
 * Push openers; each closer must match the top of the stack. Time O(N), space O(N).
 */
fun brackets(S: String): Int {
    val stack = ArrayDeque<Char>()
    for (c in S) {
        when (c) {
            '(', '[', '{' -> stack.addLast(c)
            ')' -> if (stack.removeLastOrNull() != '(') return 0
            ']' -> if (stack.removeLastOrNull() != '[') return 0
            '}' -> if (stack.removeLastOrNull() != '{') return 0
        }
    }
    return if (stack.isEmpty()) 1 else 0
}
// endregion

// region solution:Fish
/**
 * Fish P has size A[P] and swims upstream (B = 0) or downstream (B = 1). When
 * a downstream fish meets an upstream one, the bigger eats the smaller. Count
 * survivors. Stack holds downstream fish still alive. Time O(N).
 */
fun fish(A: IntArray, B: IntArray): Int {
    val downstream = ArrayDeque<Int>()
    var survivorsUp = 0
    for (i in A.indices) {
        if (B[i] == 1) {
            downstream.addLast(A[i])
        } else {
            while (downstream.isNotEmpty() && downstream.last() < A[i]) downstream.removeLast()
            if (downstream.isEmpty()) survivorsUp++
        }
    }
    return survivorsUp + downstream.size
}
// endregion

// region solution:Nesting
/**
 * 1 if a string of ( and ) is properly nested. Only one bracket type, so a
 * depth counter replaces the stack. Time O(N), space O(1).
 */
fun nesting(S: String): Int {
    var depth = 0
    for (c in S) {
        if (c == '(') depth++ else if (--depth < 0) return 0
    }
    return if (depth == 0) 1 else 0
}
// endregion

// region solution:StoneWall
/**
 * Minimum rectangular blocks to build a wall with heights H. Keep a stack of
 * open block heights: drop taller ones, reuse an equal one, else open a new
 * block. Time O(N).
 */
fun stoneWall(H: IntArray): Int {
    val stack = ArrayDeque<Int>()
    var blocks = 0
    for (h in H) {
        while (stack.isNotEmpty() && stack.last() > h) stack.removeLast()
        if (stack.isEmpty() || stack.last() < h) {
            stack.addLast(h)
            blocks++
        }
    }
    return blocks
}
// endregion
