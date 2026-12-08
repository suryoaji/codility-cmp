package dev.suryo.codility

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.suryo.codility.bigo.BIGO_SNIPPETS
import dev.suryo.codility.bigo.BigOLesson
import dev.suryo.codility.bigo.Complexity
import dev.suryo.codility.bigo.Measurement
import dev.suryo.codility.bigo.formatSteps
import dev.suryo.codility.bigo.measure
import dev.suryo.codility.bigo.oneDecimal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.ln
import kotlin.math.max

@Composable
fun BigOScreen(lesson: BigOLesson, codes: MutableMap<String, String>, onBack: () -> Unit) {
    var tab by remember(lesson.id) { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text("‹ All tasks") }
        Text(lesson.title, style = MaterialTheme.typography.headlineSmall)
        Text(
            "Big O · ${lesson.notation}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        PrimaryTabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Learn") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Measure") }, modifier = Modifier.testTag("bigo-measure-tab"))
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Code") })
        }
        when (tab) {
            0 -> LearnTab(lesson)
            1 -> MeasureTab(lesson)
            else -> CodeTab(lesson.id, CodeLang.BIGO, codes)
        }
    }
}

@Composable
private fun LearnTab(lesson: BigOLesson) {
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        lesson.sections.forEach { (heading, body) ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(heading, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text(body, style = MaterialTheme.typography.bodyMedium)
            }
        }
        val compared = lesson.curves.ifEmpty { null }?.joinToString(", ") { it.notation }
            ?: lesson.variants.joinToString(" vs ") { "${it.name} ${it.notation}" }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
            Text(
                "Measure compares $compared on growing input. Code shows each version in Kotlin, Dart and JavaScript.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp),
            )
        }
    }
}

private val SERIES_COLORS = listOf(
    Color(0xFF2E7D32), Color(0xFF1565C0), Color(0xFFEF6C00), Color(0xFF6A1B9A), Color(0xFFC62828), Color(0xFF00838F),
)

@Composable
private fun MeasureTab(lesson: BigOLesson) {
    val names = lesson.curves.map { "${it.name} ${it.notation}" }.ifEmpty { lesson.variants.map { "${it.name} ${it.notation}" } }
    var rows by remember(lesson.id) { mutableStateOf<List<Measurement>?>(null) }
    LaunchedEffect(lesson.id) {
        rows = withContext(Dispatchers.Default) { measure(lesson) }
    }

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            if (lesson.curves.isNotEmpty()) {
                "Steps each growth class needs as n doubles."
            } else {
                "Real runs with a step counter (one step = one comparison or element visited). Counting steps, " +
                    "not milliseconds, gives the same numbers on every device."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            names.forEachIndexed { i, name ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).background(SERIES_COLORS[i % SERIES_COLORS.size], CircleShape))
                    Spacer(Modifier.width(6.dp))
                    Text(name, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        val data = rows
        if (data == null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(Modifier.size(24.dp))
                Text("Running…")
            }
            return@Column
        }
        GrowthChart(data, Modifier.fillMaxWidth().height(200.dp))
        StepsTable(data, names, lesson)
        GrowthNote(data, names)
    }
}

/** Log-scale line chart: equal vertical distance = equal multiplication of steps. */
@Composable
private fun GrowthChart(rows: List<Measurement>, modifier: Modifier) {
    val grid = MaterialTheme.colorScheme.outlineVariant
    val series = rows.first().steps.indices
    val maxLog = rows.maxOf { r -> r.steps.maxOf { log2p(it) } }.coerceAtLeast(1.0)
    Column {
        Card(Modifier.fillMaxWidth()) {
            Canvas(modifier.padding(12.dp).testTag("bigo-chart")) {
                val w = size.width
                val h = size.height
                for (g in 0..4) {
                    val y = h * g / 4f
                    drawLine(grid, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                }
                fun point(i: Int, v: Double) = Offset(
                    if (rows.size == 1) w / 2 else w * i / (rows.size - 1),
                    (h - h * (log2p(v) / maxLog)).toFloat(),
                )
                for (s in series) {
                    val color = SERIES_COLORS[s % SERIES_COLORS.size]
                    for (i in 1 until rows.size) {
                        drawLine(color, point(i - 1, rows[i - 1].steps[s]), point(i, rows[i].steps[s]), strokeWidth = 5f)
                    }
                    rows.forEachIndexed { i, r -> drawCircle(color, 7f, point(i, r.steps[s])) }
                }
            }
        }
        Text(
            "x: n = ${rows.first().n} … ${rows.last().n}   ·   y: steps, log scale",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

private fun log2p(v: Double) = ln(v + 1) / ln(2.0)

@Composable
private fun StepsTable(rows: List<Measurement>, names: List<String>, lesson: BigOLesson) {
    val cell = Modifier.width(92.dp).padding(vertical = 4.dp)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp).horizontalScroll(rememberScrollState())) {
            Row {
                Text("n", fontWeight = FontWeight.Bold, modifier = Modifier.width(64.dp).padding(vertical = 4.dp))
                names.forEachIndexed { i, name ->
                    val label = lesson.curves.getOrNull(i)?.notation ?: lesson.variants[i].notation
                    Text(label, fontWeight = FontWeight.Bold, color = SERIES_COLORS[i % SERIES_COLORS.size], modifier = cell)
                }
            }
            rows.forEach { r ->
                Row(Modifier.testTag("bigo-row-${r.n}")) {
                    Text("${r.n}", fontFamily = FontFamily.Monospace, modifier = Modifier.width(64.dp).padding(vertical = 4.dp))
                    r.steps.forEach { Text(formatSteps(it), fontFamily = FontFamily.Monospace, modifier = cell) }
                }
            }
        }
    }
}

/** "n ×4 → steps ×16": the growth factor between the last two rows is the whole lesson. */
@Composable
private fun GrowthNote(rows: List<Measurement>, names: List<String>) {
    if (rows.size < 2) return
    val a = rows[rows.size - 2]
    val b = rows.last()
    val nFactor = b.n.toDouble() / a.n
    val sameStep = b.n - a.n == rows[1].n - rows[0].n && nFactor < 1.9
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                if (sameStep) "From n = ${a.n} to ${b.n} (+${b.n - a.n}):" else "When n grows ×${oneDecimal(nFactor)} (${a.n} → ${b.n}):",
                style = MaterialTheme.typography.titleSmall,
            )
            names.forEachIndexed { i, name ->
                val before = a.steps[i]
                val after = b.steps[i]
                val text = when {
                    before == after -> "unchanged"
                    after / max(before, 1.0) < 1.5 -> "+${formatSteps(after - before)} steps"
                    else -> "×${oneDecimal(after / max(before, 1.0))} steps"
                }
                Text("$name: $text", style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

private enum class QuizState { Asking, Right, Wrong }

@Composable
fun BigOQuizScreen(score: Pair<Int, Int>, onScore: (Pair<Int, Int>) -> Unit, onBack: () -> Unit) {
    val order = remember { BIGO_SNIPPETS.indices.shuffled() }
    var index by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Complexity?>(null) }
    var state by remember { mutableStateOf(QuizState.Asking) }
    val snippet = BIGO_SNIPPETS[order[index % order.size]]

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TextButton(onClick = onBack) { Text("‹ All tasks") }
        Text("Spot the complexity", style = MaterialTheme.typography.headlineSmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Question ${index % order.size + 1} of ${order.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            Text("Score ${score.first}/${score.second}", style = MaterialTheme.typography.labelLarge)
        }
        Text("What is the time complexity, in terms of n (the input size)?", style = MaterialTheme.typography.bodyMedium)
        CodeEditor(
            code = snippet.code,
            onCodeChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp).testTag("bigo-snippet"),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Complexity.entries.forEach { c ->
                val colors = when {
                    state != QuizState.Asking && c == snippet.answer -> CardDefaults.cardColors(containerColor = Color(0xFF2E7D32), contentColor = Color.White)
                    state == QuizState.Wrong && c == picked -> CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    )
                    else -> CardDefaults.cardColors()
                }
                Card(
                    onClick = {
                        if (state == QuizState.Asking) {
                            picked = c
                            val ok = c == snippet.answer
                            state = if (ok) QuizState.Right else QuizState.Wrong
                            onScore((score.first + if (ok) 1 else 0) to score.second + 1)
                        }
                    },
                    colors = colors,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.testTag("bigo-option-${c.name}"),
                ) {
                    Text(c.label, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                }
            }
        }
        if (state != QuizState.Asking) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (state == QuizState.Right) Color(0xFF1B5E20) else MaterialTheme.colorScheme.errorContainer,
                    contentColor = if (state == QuizState.Right) Color.White else MaterialTheme.colorScheme.onErrorContainer,
                ),
                modifier = Modifier.fillMaxWidth().testTag("bigo-verdict"),
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        if (state == QuizState.Right) "✓ ${snippet.answer.label}" else "✗ It's ${snippet.answer.label}",
                        fontWeight = FontWeight.Bold,
                    )
                    Text(snippet.why, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Button(onClick = {
                index++
                picked = null
                state = QuizState.Asking
            }, modifier = Modifier.testTag("bigo-next")) { Text("Next") }
        } else {
            OutlinedButton(onClick = { index++ }) { Text("Skip") }
        }
    }
}
