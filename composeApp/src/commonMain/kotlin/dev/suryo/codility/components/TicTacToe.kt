package dev.suryo.codility.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val WIN_LINES = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
    listOf(0, 4, 8), listOf(2, 4, 6),
)

/** The winning line, or null. Pure function: easy to unit test. */
fun winningLine(board: List<String>): List<Int>? =
    WIN_LINES.firstOrNull { (a, b, c) -> board[a].isNotEmpty() && board[a] == board[b] && board[b] == board[c] }

// region component:TicTacToe
/**
 * Two-player tic-tac-toe. X starts; players alternate. Taps on a filled
 * cell or after the game ends are ignored. Status shows whose turn it is,
 * the winner (winning line highlighted) or a draw. Whose turn it is is
 * derived from the board (count of marks), so it can never get out of sync.
 */
@Composable
fun TicTacToe() {
    val board = remember { mutableStateListOf("", "", "", "", "", "", "", "", "") }
    val line = winningLine(board)
    val filled = board.count { it.isNotEmpty() }
    val next = if (filled % 2 == 0) "X" else "O"
    val status = when {
        line != null -> "${board[line[0]]} wins"
        filled == 9 -> "Draw"
        else -> "$next's turn"
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(status, style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("ttt-status"))
        for (row in 0 until 3) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (col in 0 until 3) {
                    val i = row * 3 + col
                    val highlight = line != null && i in line
                    Box(
                        Modifier
                            .size(64.dp)
                            .background(if (highlight) Color(0x552E7D32) else Color.Transparent)
                            .border(1.dp, MaterialTheme.colorScheme.outline)
                            .clickable(enabled = board[i].isEmpty() && line == null) { board[i] = next }
                            .testTag("ttt-cell-$i"),
                        contentAlignment = Alignment.Center,
                    ) { Text(board[i], fontSize = 28.sp) }
                }
            }
        }
        TextButton(onClick = { for (i in board.indices) board[i] = "" }, modifier = Modifier.testTag("ttt-reset")) { Text("New game") }
    }
}
// endregion
