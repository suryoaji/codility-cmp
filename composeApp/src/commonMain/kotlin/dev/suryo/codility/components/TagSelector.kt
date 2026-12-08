package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

val TAG_OPTIONS = listOf("Kotlin", "Dart", "Swift", "JavaScript", "Rust", "Go")

// region component:TagSelector
/**
 * Pick up to [max] tags. Tapping toggles a tag; once [max] are chosen the
 * rest are disabled. Shows "n/max selected" and a Clear action.
 */
@Composable
fun TagSelector(options: List<String> = TAG_OPTIONS, max: Int = 3) {
    val chosen = remember { mutableStateListOf<String>() }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { tag ->
                val isChosen = tag in chosen
                FilterChip(
                    selected = isChosen,
                    onClick = { if (isChosen) chosen.remove(tag) else chosen.add(tag) },
                    enabled = isChosen || chosen.size < max,
                    label = { Text(tag) },
                    modifier = Modifier.testTag("tag-$tag"),
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${chosen.size}/$max selected",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f).testTag("tag-count"),
            )
            TextButton(onClick = { chosen.clear() }, enabled = chosen.isNotEmpty(), modifier = Modifier.testTag("tag-clear")) {
                Text("Clear")
            }
        }
    }
}
// endregion
