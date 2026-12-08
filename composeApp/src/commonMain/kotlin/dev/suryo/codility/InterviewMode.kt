package dev.suryo.codility

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class InterviewPhase { Setup, Running, Paused, Finished }

/**
 * One mock interview for one task. Lives in App (not in the tab), so the
 * timer keeps running while you look at the Run or Spec tab. App ticks every
 * running session once per second.
 */
class InterviewSession(
    val taskId: String,
    /** Told about every phase change, so App knows when to run its 1 s ticker. */
    private val onPhaseChange: (String, InterviewPhase) -> Unit = { _, _ -> },
) {
    var minutes by mutableIntStateOf(45)
    var remaining by mutableIntStateOf(45 * 60) // seconds
    private var _phase by mutableStateOf(InterviewPhase.Setup)
    var phase: InterviewPhase
        get() = _phase
        set(value) {
            _phase = value
            onPhaseChange(taskId, value)
        }
    var timeUp by mutableStateOf(false)
    var hintShown by mutableStateOf(false)
    var revealed by mutableStateOf(false)
    var revealArmed by mutableStateOf(false)
    var langIndex by mutableIntStateOf(0)

    val used: Int get() = minutes * 60 - remaining

    fun start() {
        remaining = minutes * 60
        phase = InterviewPhase.Running
        timeUp = false
        hintShown = false
        revealed = false
        revealArmed = false
    }

    fun tick() {
        if (phase != InterviewPhase.Running) return
        remaining = maxOf(0, remaining - 1)
        if (remaining == 0) {
            phase = InterviewPhase.Finished
            timeUp = true
        }
    }

    fun end() {
        phase = InterviewPhase.Finished
    }

    fun reset() {
        phase = InterviewPhase.Setup
        timeUp = false
        revealed = false
        revealArmed = false
        hintShown = false
    }
}

fun formatClock(seconds: Int): String =
    "${(seconds / 60).toString().padStart(2, '0')}:${(seconds % 60).toString().padStart(2, '0')}"

/** The problem text shown above the editor during an algorithm interview. */
@Composable
fun AlgorithmProblem(task: CodilityTask) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(task.statement, style = MaterialTheme.typography.bodyMedium)
        Text("Input: ${task.inputHint}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text("Examples", style = MaterialTheme.typography.labelMedium)
        task.sample.lines().filter { it.isNotBlank() }.forEach { line ->
            val out = runCatching { task.solve(line.trim()) }.getOrNull() ?: "?"
            Text("$line  →  $out", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** The spec shown above the editor during a widget interview. */
@Composable
fun ComponentProblem(component: ComponentTask) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(component.summary, style = MaterialTheme.typography.bodyMedium)
        component.requirements.forEachIndexed { i, r -> Text("${i + 1}. $r", style = MaterialTheme.typography.bodySmall) }
        Text(
            "Test tags: " + component.testTags.joinToString(", ") { it.first },
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun InterviewTab(
    id: String,
    langs: List<CodeLang>,
    session: InterviewSession,
    codes: MutableMap<String, String>,
    problem: @Composable () -> Unit,
) {
    val lang = langs[session.langIndex.coerceIn(langs.indices)]
    val reference = lang.source(id)
    val draftKey = "itv:$id:${lang.name}"
    val draft = codes[draftKey] ?: starterCode(reference, lang)
    var showReference by remember(id) { mutableStateOf(false) }

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (session.phase == InterviewPhase.Setup) {
            Text(
                "Mock live-coding round: a timer, the problem, and an editor that starts from the signatures " +
                    "only. Talk through your approach as you type. A hint and the reference are there if you get stuck.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text("Time limit", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 30, 45, 60).forEach { m ->
                    FilterChip(
                        selected = session.minutes == m,
                        onClick = { session.minutes = m },
                        label = { Text("$m min") },
                        modifier = Modifier.testTag("itv-minutes-$m"),
                    )
                }
            }
            Text("Language", style = MaterialTheme.typography.titleSmall)
            LanguagePicker(langs, session)
            Button(onClick = { session.start() }, modifier = Modifier.testTag("itv-start")) { Text("Start interview") }
            return@Column
        }

        // Timer bar
        val low = session.remaining <= 5 * 60
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (low) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
            ),
        ) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    formatClock(session.remaining),
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("itv-timer"),
                )
                Text(
                    "  of ${session.minutes}:00",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.weight(1f),
                )
                when (session.phase) {
                    InterviewPhase.Running -> TextButton(
                        onClick = { session.phase = InterviewPhase.Paused },
                        modifier = Modifier.testTag("itv-pause"),
                    ) { Text("Pause") }
                    InterviewPhase.Paused -> TextButton(
                        onClick = { session.phase = InterviewPhase.Running },
                        modifier = Modifier.testTag("itv-pause"),
                    ) { Text("Resume") }
                    else -> {}
                }
                if (session.phase != InterviewPhase.Finished) {
                    TextButton(onClick = { session.end() }, modifier = Modifier.testTag("itv-end")) { Text("End") }
                }
            }
        }
        if (session.phase == InterviewPhase.Finished) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth().testTag("itv-finished"),
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        if (session.timeUp) "Time's up" else "Finished in ${formatClock(session.used)}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        "Compare with the reference: correctness first, then complexity, then edge cases " +
                            "(empty input, duplicates, limits).",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { session.reset() }, modifier = Modifier.testTag("itv-reset")) { Text("New attempt") }
                        TextButton(onClick = { codes.remove(draftKey) }, modifier = Modifier.testTag("itv-clear-draft")) { Text("Clear my code") }
                    }
                }
            }
        }

        problem()

        // Hint and reveal
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { session.hintShown = true }, enabled = !session.hintShown, modifier = Modifier.testTag("itv-hint")) {
                Text("Hint")
            }
            val canReveal = session.revealed || session.phase == InterviewPhase.Finished
            if (!canReveal) {
                OutlinedButton(
                    onClick = {
                        if (session.revealArmed) session.revealed = true else session.revealArmed = true
                    },
                    modifier = Modifier.testTag("itv-reveal"),
                ) { Text(if (session.revealArmed) "Tap again to reveal" else "Reveal solution") }
            }
        }
        if (session.hintShown) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Text(
                    "Hint: " + hintFrom(reference),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp).testTag("itv-hint-text"),
                )
            }
        }

        val revealAvailable = session.revealed || session.phase == InterviewPhase.Finished
        if (revealAvailable) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !showReference,
                    onClick = { showReference = false },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    label = { Text("Your code") },
                    modifier = Modifier.testTag("itv-view-mine"),
                )
                SegmentedButton(
                    selected = showReference,
                    onClick = { showReference = true },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    label = { Text("Reference") },
                    modifier = Modifier.testTag("itv-view-ref"),
                )
            }
        }
        Text(
            if (showReference && revealAvailable) "Reference · ${lang.label}" else "Your ${lang.label} code",
            style = MaterialTheme.typography.titleSmall,
        )
        if (showReference && revealAvailable) {
            CodeEditor(
                code = reference,
                onCodeChange = {},
                readOnly = true,
                syntax = lang.syntax,
                modifier = Modifier.fillMaxWidth().heightIn(min = 200.dp, max = 460.dp).testTag("itv-reference"),
            )
        } else {
            CodeEditor(
                code = draft,
                onCodeChange = { codes[draftKey] = it },
                readOnly = session.phase == InterviewPhase.Finished && session.timeUp,
                syntax = lang.syntax,
                modifier = Modifier.fillMaxWidth().heightIn(min = 200.dp, max = 460.dp).testTag("itv-editor"),
            )
        }
    }
}

@Composable
private fun LanguagePicker(langs: List<CodeLang>, session: InterviewSession) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        langs.forEachIndexed { i, l ->
            SegmentedButton(
                selected = session.langIndex == i,
                onClick = { session.langIndex = i },
                shape = SegmentedButtonDefaults.itemShape(i, langs.size),
                label = { Text(l.label, maxLines = 1) },
                modifier = Modifier.testTag("itv-lang-${l.label}"),
            )
        }
    }
}

/** Home card: jump straight into an interview on a random task. */
@Composable
fun InterviewModeCard(title: String, body: String, buttons: List<Pair<String, () -> Unit>>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodySmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                buttons.forEach { (label, onClick) ->
                    Button(onClick = onClick, modifier = Modifier.testTag("itv-random-${label.substringAfterLast(' ').lowercase()}")) {
                        Text(label)
                    }
                }
            }
        }
    }
}
