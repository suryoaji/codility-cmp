package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

val FRUITS = listOf(
    "Apple", "Apricot", "Banana", "Blackberry", "Blueberry", "Cherry",
    "Grape", "Mango", "Orange", "Papaya", "Pineapple", "Strawberry",
)

/** Case-insensitive substring filter on the trimmed query. */
fun filterItems(items: List<String>, query: String): List<String> {
    val q = query.trim()
    return if (q.isEmpty()) items else items.filter { it.contains(q, ignoreCase = true) }
}

// region component:SearchFilter
/**
 * Live search over a fixed list. Matches are case-insensitive on the trimmed
 * query, the matched part is bold, a counter shows "N results", and an empty
 * state names the query.
 */
@Composable
fun SearchFilter(items: List<String> = FRUITS) {
    var query by remember { mutableStateOf("") }
    val results = filterItems(items, query)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search fruit") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("search-input"),
        )
        Text(
            if (results.size == 1) "1 result" else "${results.size} results",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.testTag("search-count"),
        )
        if (results.isEmpty()) {
            Text(
                "No results for “${query.trim()}”",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("search-empty"),
            )
        }
        results.forEach { item ->
            Text(highlight(item, query.trim()), modifier = Modifier.testTag("search-result"))
        }
    }
}

private fun highlight(item: String, query: String): AnnotatedString = buildAnnotatedString {
    append(item)
    if (query.isNotEmpty()) {
        val start = item.indexOf(query, ignoreCase = true)
        if (start >= 0) addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, start + query.length)
    }
}
// endregion
