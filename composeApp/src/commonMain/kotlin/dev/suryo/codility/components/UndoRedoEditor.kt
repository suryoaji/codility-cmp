package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp

// region component:UndoRedoEditor
/**
 * Text editor with undo/redo using two stacks of snapshots. Every edit
 * pushes the previous text onto undo and clears redo (a new edit makes the
 * old future unreachable). Undo/redo move the current text between stacks
 * and put the cursor at the end (otherwise the next keystroke lands at 0).
 */
@Composable
fun UndoRedoEditor() {
    var field by remember { mutableStateOf(TextFieldValue("")) }
    fun show(text: String) {
        field = TextFieldValue(text, selection = TextRange(text.length))
    }
    val undo = remember { mutableStateListOf<String>() }
    val redo = remember { mutableStateListOf<String>() }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = field,
            onValueChange = { new ->
                if (new.text != field.text) {
                    undo.add(field.text)
                    redo.clear()
                }
                field = new // cursor/selection moves are not history entries
            },
            label = { Text("Notes") },
            modifier = Modifier.fillMaxWidth().testTag("ur-input"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { redo.add(field.text); show(undo.removeAt(undo.lastIndex)) },
                enabled = undo.isNotEmpty(),
                modifier = Modifier.testTag("ur-undo"),
            ) { Text("Undo") }
            OutlinedButton(
                onClick = { undo.add(field.text); show(redo.removeAt(redo.lastIndex)) },
                enabled = redo.isNotEmpty(),
                modifier = Modifier.testTag("ur-redo"),
            ) { Text("Redo") }
        }
        Text("Undo ${undo.size} · Redo ${redo.size}", modifier = Modifier.testTag("ur-count"))
    }
}
// endregion
