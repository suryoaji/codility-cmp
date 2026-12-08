package dev.suryo.codility.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

val TAB_PANELS = listOf(
    "Overview" to "A quick summary of the product.",
    "Specs" to "Weight 1.2 kg · Battery 18 h · 14\" display.",
    "Reviews" to "4.6 average from 312 reviews.",
)

// region component:Tabs
/**
 * Tab bar with one panel per tab. The first tab starts selected; tapping a tab
 * selects it and shows only its panel.
 */
@Composable
fun Tabs(panels: List<Pair<String, String>> = TAB_PANELS) {
    var selected by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxWidth()) {
        PrimaryTabRow(selectedTabIndex = selected) {
            panels.forEachIndexed { i, (title, _) ->
                Tab(
                    selected = selected == i,
                    onClick = { selected = i },
                    text = { Text(title) },
                    modifier = Modifier.testTag("tab-$i"),
                )
            }
        }
        Text(
            panels[selected].second,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 16.dp).testTag("tab-content"),
        )
    }
}
// endregion
