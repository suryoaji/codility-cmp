package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

data class Todo(val id: Int, val text: String, val done: Boolean = false)

// region component:TodoList
/**
 * Todo list. Add trims the text and ignores blanks; items toggle done and can
 * be deleted. Footer shows "N left", "All done" or an empty state.
 * Item ids start at 1 and are never reused.
 */
@Composable
fun TodoList() {
    val todos = remember { mutableStateListOf<Todo>() }
    var input by remember { mutableStateOf("") }
    var nextId by remember { mutableIntStateOf(1) }

    fun add() {
        val text = input.trim()
        if (text.isEmpty()) return
        todos += Todo(nextId++, text)
        input = ""
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("What needs doing?") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { add() }),
                modifier = Modifier.weight(1f).testTag("todo-input"),
            )
            Button(onClick = ::add, enabled = input.isNotBlank(), modifier = Modifier.testTag("todo-add")) {
                Text("Add")
            }
        }
        if (todos.isEmpty()) {
            Text("Nothing to do", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.testTag("todo-empty"))
        }
        todos.forEachIndexed { index, todo ->
            Row(Modifier.fillMaxWidth().testTag("todo-item-${todo.id}"), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = todo.done,
                    onCheckedChange = { todos[index] = todo.copy(done = it) },
                    modifier = Modifier.testTag("todo-toggle-${todo.id}"),
                )
                Text(
                    todo.text,
                    textDecoration = if (todo.done) TextDecoration.LineThrough else null,
                    color = if (todo.done) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { todos.removeAt(index) }, modifier = Modifier.testTag("todo-delete-${todo.id}")) {
                    Text("Delete")
                }
            }
        }
        if (todos.isNotEmpty()) {
            val left = todos.count { !it.done }
            Text(
                if (left == 0) "All done" else "$left left",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.testTag("todo-remaining"),
            )
        }
    }
}
// endregion
