package dev.suryo.codility

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.suryo.codility.bigo.BIGO_LESSONS
import dev.suryo.codility.bigo.BIGO_QUIZ_ID
import dev.suryo.codility.bigo.BIGO_SNIPPETS
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun App() {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            var selectedId by remember { mutableStateOf<String?>(null) }
            // Per-task state survives navigating back to the list.
            val inputs = remember { mutableStateMapOf<String, String>() }
            val codes = remember { mutableStateMapOf<String, String>() }
            // Quiz scores persist across launches.
            val scores = remember { mutableStateMapOf<String, Pair<Int, Int>>().apply { putAll(ScoreStore.load()) } }

            var homeTab by remember { mutableIntStateOf(0) }
            var query by remember { mutableStateOf("") }
            var openInInterview by remember { mutableStateOf(false) }

            // Mock interviews, one per task. Kept here so the timer runs on any tab; ticked once a second
            // only while one is running (no idle loop).
            val sessions = remember { HashMap<String, InterviewSession>() }
            var runningIds by remember { mutableStateOf(emptySet<String>()) }
            fun session(id: String) = sessions.getOrPut(id) {
                InterviewSession(id) { sid, phase ->
                    runningIds = if (phase == InterviewPhase.Running) runningIds + sid else runningIds - sid
                }
            }
            val anyRunning = runningIds.isNotEmpty()
            LaunchedEffect(anyRunning) {
                while (anyRunning) {
                    delay(1_000)
                    sessions.values.forEach { it.tick() }
                }
            }

            val task = TASKS.firstOrNull { it.id == selectedId }
            val component = COMPONENTS.firstOrNull { it.id == selectedId }
            val bigo = BIGO_LESSONS.firstOrNull { it.id == selectedId }
            PlatformBackHandler(enabled = selectedId != null) { selectedId = null }

            // Keyboard dismissal: multi-line fields (test cases, code editor) have no Done key,
            // so a tap anywhere outside a text field clears focus, and so does changing screen.
            val focusManager = LocalFocusManager.current
            LaunchedEffect(selectedId) { focusManager.clearFocus() }

            Column(
                Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) { detectTapGestures(onTap = { focusManager.clearFocus() }) }
                    .testTag("app-root")
                    .safeDrawingPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                when {
                    task != null -> TaskScreen(
                        task = task,
                        input = inputs[task.id] ?: task.sample,
                        onInputChange = { inputs[task.id] = it },
                        codes = codes,
                        session = session(task.id),
                        startInInterview = openInInterview,
                        score = scores[task.id] ?: (0 to 0),
                        onScore = {
                            scores[task.id] = it
                            ScoreStore.save(scores)
                        },
                        onBack = { selectedId = null },
                    )
                    bigo != null -> BigOScreen(bigo, codes, onBack = { selectedId = null })
                    selectedId == BIGO_QUIZ_ID -> BigOQuizScreen(
                        score = scores[BIGO_QUIZ_ID] ?: (0 to 0),
                        onScore = {
                            scores[BIGO_QUIZ_ID] = it
                            ScoreStore.save(scores)
                        },
                        onBack = { selectedId = null },
                    )
                    component != null -> ComponentScreen(
                        component = component,
                        codes = codes,
                        session = session(component.id),
                        startInInterview = openInInterview,
                        onBack = { selectedId = null },
                    )
                    else -> TaskList(
                        tab = homeTab,
                        onTabChange = { homeTab = it },
                        query = query,
                        onQueryChange = { query = it },
                        scores = scores,
                        onOpen = {
                            openInInterview = false
                            selectedId = it
                        },
                        onOpenInterview = {
                            openInInterview = true
                            selectedId = it
                        },
                        onResetScores = {
                            scores.clear()
                            ScoreStore.save(scores)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskList(
    tab: Int,
    onTabChange: (Int) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    scores: Map<String, Pair<Int, Int>>,
    onOpen: (String) -> Unit,
    onOpenInterview: (String) -> Unit,
    onResetScores: () -> Unit,
) {
    val totalRight = scores.values.sumOf { it.first }
    val totalAsked = scores.values.sumOf { it.second }
    var confirmReset by remember { mutableStateOf(false) }
    val tasks = TASKS.filter { matchesQuery(query, it.title, it.summary, it.lessonName, "lesson ${it.lesson}", it.id) }
    val components = COMPONENTS.filter { matchesQuery(query, it.title, it.summary, it.id, it.group, "ui component widget") }
    val lessons = BIGO_LESSONS.filter { l ->
        matchesQuery(query, l.title, l.summary, l.notation, "big o complexity", l.sections.joinToString(" ") { it.first })
    }
    val showQuiz = matchesQuery(query, "spot the complexity quiz big o")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Codility practice", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search tasks, lessons, widgets…") },
            leadingIcon = { Text("⌕", style = MaterialTheme.typography.titleLarge) },
            trailingIcon = {
                if (query.isNotEmpty()) TextButton(onClick = { onQueryChange("") }) { Text("Clear") }
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search, autoCorrectEnabled = false),
            modifier = Modifier.fillMaxWidth().testTag("home-search"),
        )
        PrimaryTabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { onTabChange(0) }, text = { Text("Algo · ${tasks.size}", maxLines = 1) })
            Tab(selected = tab == 1, onClick = { onTabChange(1) }, text = { Text("UI · ${components.size}") })
            Tab(
                selected = tab == 2,
                onClick = { onTabChange(2) },
                text = { Text("Big O · ${lessons.size}") },
                modifier = Modifier.testTag("home-tab-bigo"),
            )
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (tab == 0) {
                item {
                    Text(
                        "Lessons 1–17, Future Training and live-coding interview sets · run cases, take a quiz, read the code",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (query.isBlank()) {
                        InterviewModeCard(
                            "Interview mode",
                            "A timed mock round: problem, blank editor with the signatures, hint and reveal.",
                            listOf(
                                "Random live-coding task" to { onOpenInterview(INTERVIEW_TASKS.random().id) },
                                "Random any task" to { onOpenInterview(TASKS.random().id) },
                            ),
                        )
                    }
                    if (totalAsked > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Quiz total $totalRight/$totalAsked",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.weight(1f),
                            )
                            if (confirmReset) {
                                TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
                                TextButton(onClick = {
                                    confirmReset = false
                                    onResetScores()
                                }) { Text("Reset all", color = MaterialTheme.colorScheme.error) }
                            } else {
                                TextButton(onClick = { confirmReset = true }) { Text("Reset scores") }
                            }
                        }
                    }
                }
                if (tasks.isEmpty()) item { NoMatches(query) }
                tasks.groupBy { it.lesson }.entries.sortedBy { it.key }.forEach { (lesson, group) ->
                    item(key = "lesson-$lesson") {
                        Text(
                            if (lesson >= 99) group.first().lessonName else "Lesson $lesson · ${group.first().lessonName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 12.dp, bottom = 2.dp),
                        )
                    }
                    items(group, key = { it.id }) { t ->
                        ListCard(t.title, t.summary, scores[t.id]?.let { (r, a) -> "$r/$a" }) { onOpen(t.id) }
                    }
                }
            } else if (tab == 2) {
                item {
                    Text(
                        "How running time grows with input size. Each lesson explains one growth class, then " +
                            "measures real implementations step by step.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                if (lessons.isEmpty() && !showQuiz) item { NoMatches(query) }
                items(lessons, key = { it.id }) { l ->
                    ListCard(l.title, "${l.notation} · ${l.summary}", null) { onOpen(l.id) }
                }
                if (showQuiz) {
                    item(key = "bigo-quiz") {
                        val s = scores[BIGO_QUIZ_ID]
                        ListCard(
                            "Spot the complexity",
                            "Quiz · ${BIGO_SNIPPETS.size} snippets, pick the Big O",
                            s?.let { (r, a) -> "$r/$a" },
                        ) { onOpen(BIGO_QUIZ_ID) }
                    }
                }
            } else {
                item {
                    Text(
                        "Build-a-widget tasks like Codility's front-end / mobile tests: a spec, test tags, " +
                            "and Compose UI tests that grade behaviour.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                if (query.isBlank()) {
                    item {
                        InterviewModeCard(
                            "Interview mode",
                            "Build a widget against the clock from its spec, in Compose, Flutter or React.",
                            listOf(
                                "Random interview widget" to {
                                    onOpenInterview(COMPONENTS.filter { it.group.startsWith("Interview") }.random().id)
                                },
                            ),
                        )
                    }
                }
                if (components.isEmpty()) item { NoMatches(query) }
                components.groupBy { it.group }.forEach { (group, list) ->
                    item(key = "group-$group") {
                        Text(
                            group,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 12.dp, bottom = 2.dp),
                        )
                    }
                    items(list, key = { it.id }) { c ->
                        ListCard(c.title, c.summary, null) { onOpen(c.id) }
                    }
                }
            }
        }
    }
}

/** Every whitespace-separated word of the query must appear in one of the fields. */
fun matchesQuery(query: String, vararg fields: String): Boolean {
    val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val haystack = fields.joinToString(" ").lowercase()
    return words.all { it in haystack }
}

@Composable
private fun NoMatches(query: String) {
    Text(
        "No tasks match “${query.trim()}”",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 24.dp).testTag("search-no-matches"),
    )
}

@Composable
private fun ListCard(title: String, summary: String, trailing: String?, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            trailing?.let { Text(it, style = MaterialTheme.typography.labelLarge) }
        }
    }
}

/** The 4th tab: shows the remaining time while an interview is running. */
@Composable
private fun InterviewTabLabel(selected: Boolean, session: InterviewSession, onClick: () -> Unit) {
    Tab(
        selected = selected,
        onClick = onClick,
        text = {
            Text(
                when (session.phase) {
                    InterviewPhase.Running, InterviewPhase.Paused -> formatClock(session.remaining)
                    else -> "Mock"
                },
                maxLines = 1,
            )
        },
        modifier = Modifier.testTag("tab-interview"),
    )
}

@Composable
private fun ComponentScreen(
    component: ComponentTask,
    codes: MutableMap<String, String>,
    session: InterviewSession,
    startInInterview: Boolean,
    onBack: () -> Unit,
) {
    var tab by remember(component.id) { mutableIntStateOf(if (startInInterview) 3 else 0) }
    var resetKey by remember(component.id) { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text("‹ All tasks") }
        Text(component.title, style = MaterialTheme.typography.headlineSmall)
        Text("UI component", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        PrimaryTabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Preview") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Spec") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Code") })
            InterviewTabLabel(selected = tab == 3, session = session) { tab = 3 }
        }
        when (tab) {
            0 -> Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(component.summary, style = MaterialTheme.typography.bodyMedium)
                Card(Modifier.fillMaxWidth()) {
                    Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        key(resetKey) { component.content() }
                    }
                }
                TextButton(onClick = { resetKey++ }) { Text("Reset component") }
            }
            1 -> Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Requirements", style = MaterialTheme.typography.titleSmall)
                component.requirements.forEachIndexed { i, req ->
                    Row {
                        Text("${i + 1}.", fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                        Text(req, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Text("Test tags", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
                component.testTags.forEach { (tag, what) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tag, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                        Text(what, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    }
                }
                Text(
                    "Graded by Compose UI tests in ComponentTasksTest (desktop and iOS).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            2 -> CodeTab(component.id, CodeLang.COMPONENT, codes)
            else -> InterviewTab(component.id, CodeLang.COMPONENT, session, codes) { ComponentProblem(component) }
        }
    }
}

@Composable
private fun TaskScreen(
    task: CodilityTask,
    input: String,
    onInputChange: (String) -> Unit,
    codes: MutableMap<String, String>,
    session: InterviewSession,
    startInInterview: Boolean,
    score: Pair<Int, Int>,
    onScore: (Pair<Int, Int>) -> Unit,
    onBack: () -> Unit,
) {
    var tab by remember(task.id) { mutableIntStateOf(if (startInInterview) 3 else 0) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text("‹ All tasks") }
        Text(task.title, style = MaterialTheme.typography.headlineSmall)
        Text(
            if (task.lesson >= 99) task.lessonName else "Lesson ${task.lesson} · ${task.lessonName}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        PrimaryTabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Run") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Quiz") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Code") })
            InterviewTabLabel(selected = tab == 3, session = session) { tab = 3 }
        }
        when (tab) {
            0 -> RunTab(task, input, onInputChange)
            1 -> QuizTab(task, score, onScore)
            2 -> CodeTab(task.id, CodeLang.ALGORITHM, codes)
            else -> InterviewTab(task.id, CodeLang.ALGORITHM, session, codes) { AlgorithmProblem(task) }
        }
    }
}

@Composable
private fun RunTab(task: CodilityTask, input: String, onInputChange: (String) -> Unit) {
    var results by remember(task.id) { mutableStateOf(runCases(task, input)) }
    var stressResult by remember(task.id) { mutableStateOf<String?>(null) }

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(task.statement, style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            value = input,
            onValueChange = onInputChange,
            label = { Text("Test cases · one per line · ${task.inputHint}") },
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, autoCorrectEnabled = false),
            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 220.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { results = runCases(task, input) }) { Text("Run") }
            OutlinedButton(onClick = {
                onInputChange(task.sample)
                results = runCases(task, task.sample)
            }) { Text("Sample") }
            task.stress?.let { stress ->
                OutlinedButton(onClick = { stressResult = stress() }) { Text("Stress") }
            }
        }
        stressResult?.let {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Text("Worst case: $it", fontFamily = FontFamily.Monospace, modifier = Modifier.padding(12.dp))
            }
        }
        if (results.isEmpty()) Text("No cases. Enter one test case per line.")
        results.forEach { r ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp)) {
                    Text("#${r.index}", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))
                    Text(r.preview, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        if (r.isError) "⚠ ${r.output}" else "→ ${r.output}",
                        fontWeight = FontWeight.Bold,
                        color = if (r.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            }
        }
    }
}

private enum class Verdict { None, Right, Wrong }

@Composable
private fun QuizTab(task: CodilityTask, score: Pair<Int, Int>, onScore: (Pair<Int, Int>) -> Unit) {
    var question by remember(task.id) { mutableStateOf(task.randomInput(Random.Default)) }
    var answer by remember(task.id) { mutableStateOf("") }
    var verdict by remember(task.id) { mutableStateOf(Verdict.None) }
    val focusManager = LocalFocusManager.current

    fun check() {
        if (verdict != Verdict.None || answer.isBlank()) return
        focusManager.clearFocus() // hide the keyboard so the verdict card is visible
        val ok = task.accepts(question, answer)
        verdict = if (ok) Verdict.Right else Verdict.Wrong
        onScore((score.first + if (ok) 1 else 0) to score.second + 1)
    }

    fun next() {
        question = task.randomInput(Random.Default)
        answer = ""
        verdict = Verdict.None
    }

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "What does the solution return?",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
            Text("Score ${score.first}/${score.second}", style = MaterialTheme.typography.labelLarge)
        }
        Text(
            task.summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    task.inputHint,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(question, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.titleMedium)
            }
        }
        OutlinedTextField(
            value = answer,
            onValueChange = { if (verdict == Verdict.None) answer = it },
            label = { Text("Your answer") },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Done,
                autoCorrectEnabled = false,
            ),
            keyboardActions = KeyboardActions(onDone = { if (verdict == Verdict.None) check() else next() }),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = verdict == Verdict.None && answer.isNotBlank(), onClick = ::check) { Text("Check") }
            OutlinedButton(onClick = ::next) { Text(if (verdict == Verdict.None) "Skip" else "Next") }
        }
        when (verdict) {
            Verdict.None -> {}
            Verdict.Right -> FeedbackCard(true, "Correct · ${task.solve(question)}")
            Verdict.Wrong -> FeedbackCard(false, "Expected ${task.solve(question)}")
        }
    }
}

@Composable
private fun FeedbackCard(right: Boolean, text: String) {
    val container = if (right) Color(0xFF1B5E20) else MaterialTheme.colorScheme.errorContainer
    val content = if (right) Color.White else MaterialTheme.colorScheme.onErrorContainer
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = container, contentColor = content)) {
        Text(
            (if (right) "✓ " else "✗ ") + text,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(14.dp),
        )
    }
}

@Composable
internal fun CodeTab(
    id: String,
    langs: List<CodeLang>,
    codes: MutableMap<String, String>,
) {
    var lang by remember(id) { mutableStateOf(langs.first()) }
    val key = "$id:${lang.name}"
    val source = lang.source(id)
    val code = codes[key] ?: source
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val modified = code != source

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            langs.forEachIndexed { i, l ->
                SegmentedButton(
                    selected = l == lang,
                    onClick = { lang = l },
                    shape = SegmentedButtonDefaults.itemShape(i, langs.size),
                    label = { Text(l.label, maxLines = 1) },
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (modified) "$id · edited" else id,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { clipboard.setText(AnnotatedString(code)) }) { Text("Copy") }
            TextButton(enabled = modified, onClick = { codes.remove(key) }) { Text("Reset") }
        }
        Text(
            when (lang) {
                CodeLang.Kotlin, CodeLang.Compose -> "This is the code the app runs. Edits are a scratchpad."
                CodeLang.Dart, CodeLang.JavaScript ->
                    "Same algorithm in ${lang.label}, checked against the Kotlin answers by tools/cross/verify.sh."
                CodeLang.Flutter, CodeLang.React ->
                    "Same widget in ${lang.label}, same test ids, tested by tools/ui_check/run.sh."
                CodeLang.BigOKotlin -> "The code Measure runs. Each ops.count++ is one counted step."
                CodeLang.BigODart, CodeLang.BigOJs ->
                    "Same code in ${lang.label}; tools/cross/verify.sh checks it returns the same result " +
                        "and counts exactly the same steps as Kotlin."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CodeEditor(
            code = code,
            onCodeChange = { codes[key] = it },
            syntax = lang.syntax,
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
    }
}
