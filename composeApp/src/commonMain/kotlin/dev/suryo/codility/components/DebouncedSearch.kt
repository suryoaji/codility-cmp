package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

// region component:DebouncedSearch
sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data class Results(val items: List<String>) : SearchState
    data class Empty(val query: String) : SearchState
    data class Failed(val message: String) : SearchState
}

/**
 * Search-as-you-type against a slow API. Waits [debounceMs] after the last
 * keystroke, needs 2+ characters, shows loading / results / empty / error
 * with retry. Keying the effect on the query cancels the previous wait AND
 * any in-flight request, so a stale response can never overwrite a newer one.
 */
@Composable
fun DebouncedSearch(api: SearchApi = remember { FakeSearchApi() }, debounceMs: Long = 300) {
    var query by remember { mutableStateOf("") }
    var retry by remember { mutableIntStateOf(0) }
    var state by remember { mutableStateOf<SearchState>(SearchState.Idle) }

    LaunchedEffect(query, retry) {
        val q = query.trim()
        if (q.length < 2) {
            state = SearchState.Idle
            return@LaunchedEffect
        }
        delay(debounceMs)
        state = SearchState.Loading
        state = try {
            val items = api.search(q)
            if (items.isEmpty()) SearchState.Empty(q) else SearchState.Results(items)
        } catch (e: CancellationException) {
            throw e // a newer query took over; don't touch state
        } catch (e: Exception) {
            SearchState.Failed(e.message ?: "Something went wrong")
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search countries") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("dsearch-input"),
        )
        when (val s = state) {
            SearchState.Idle -> Text("Type at least 2 letters", modifier = Modifier.testTag("dsearch-hint"))
            SearchState.Loading -> CircularProgressIndicator(Modifier.size(24.dp).testTag("dsearch-loading"))
            is SearchState.Results -> s.items.forEach { Text(it, modifier = Modifier.testTag("dsearch-result")) }
            is SearchState.Empty -> Text("No matches for “${s.query}”", modifier = Modifier.testTag("dsearch-empty"))
            is SearchState.Failed -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(s.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f).testTag("dsearch-error"))
                TextButton(onClick = { retry++ }, modifier = Modifier.testTag("dsearch-retry")) { Text("Retry") }
            }
        }
    }
}
// endregion
