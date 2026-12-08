package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// region component:BoundedCounter
/**
 * Counter limited to [min]..[max]. "−" is disabled at min, "+" at max,
 * Reset returns to min and is disabled when already there.
 */
@Composable
fun BoundedCounter(min: Int = 0, max: Int = 10) {
    var value by remember { mutableIntStateOf(min) }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            FilledTonalButton(onClick = { value-- }, enabled = value > min, modifier = Modifier.testTag("decrement")) {
                Text("−")
            }
            Text(
                "$value",
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 64.dp).testTag("counter-value"),
            )
            FilledTonalButton(onClick = { value++ }, enabled = value < max, modifier = Modifier.testTag("increment")) {
                Text("+")
            }
        }
        Text("Range $min–$max", style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { value = min }, enabled = value != min, modifier = Modifier.testTag("reset")) {
            Text("Reset")
        }
    }
}
// endregion
