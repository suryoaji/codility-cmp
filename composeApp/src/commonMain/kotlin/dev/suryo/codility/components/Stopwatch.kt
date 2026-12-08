package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

fun formatStopwatch(ms: Long): String {
    val tenths = ms / 100
    val minutes = tenths / 600
    val seconds = (tenths / 10) % 60
    return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}.${tenths % 10}"
}

// region component:Stopwatch
/**
 * Start / Pause / Resume / Lap / Reset. Elapsed time is measured from the
 * frame clock: banked time from earlier runs + (now − start of this run).
 * Counting ticks instead drifts, and forgetting the banked part is the
 * classic "resets after pause" bug. A frame that lands just after Pause
 * must be ignored, or the time briefly doubles.
 */
@Composable
fun Stopwatch() {
    var running by remember { mutableStateOf(false) }
    var banked by remember { mutableLongStateOf(0L) } // ms from finished runs
    var elapsed by remember { mutableLongStateOf(0L) } // what is displayed
    val laps = remember { mutableStateListOf<Long>() }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        val base = banked // captured: Pause rewrites `banked` before this effect is cancelled
        val start = withFrameMillis { it }
        while (true) {
            // A frame can still arrive after Pause was tapped; ignore it or the time jumps.
            withFrameMillis { now -> if (running) elapsed = base + (now - start) }
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            formatStopwatch(elapsed),
            style = MaterialTheme.typography.displaySmall,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.testTag("sw-time"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    if (running) banked = elapsed // pause: bank what has run so far
                    running = !running
                },
                modifier = Modifier.testTag("sw-start"),
            ) { Text(if (running) "Pause" else if (elapsed > 0) "Resume" else "Start") }
            OutlinedButton(onClick = { laps.add(0, elapsed) }, enabled = running, modifier = Modifier.testTag("sw-lap")) { Text("Lap") }
            OutlinedButton(
                onClick = {
                    banked = 0
                    elapsed = 0
                    laps.clear()
                },
                enabled = !running && elapsed > 0,
                modifier = Modifier.testTag("sw-reset"),
            ) { Text("Reset") }
        }
        laps.forEachIndexed { i, lap ->
            Text("Lap ${laps.size - i}  ${formatStopwatch(lap)}", fontFamily = FontFamily.Monospace, modifier = Modifier.testTag("sw-lap-${laps.size - i}"))
        }
    }
}
// endregion
