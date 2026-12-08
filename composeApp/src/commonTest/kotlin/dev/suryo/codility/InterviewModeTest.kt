package dev.suryo.codility

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StarterTest {
    private fun check(id: String, lang: CodeLang) {
        val source = lang.source(id)
        val starter = starterCode(source, lang)
        assertTrue(
            listOf("TODO", "UnimplementedError").any { it in starter },
            "$id/${lang.name} has no TODO:\n$starter",
        )
        assertTrue(starter.length < source.length + 120, "$id/${lang.name} starter is not shorter than the reference")
    }

    @Test fun everyAlgorithmHasAStarterInEveryLanguage() {
        for (t in TASKS) for (l in CodeLang.ALGORITHM) check(t.id, l)
        // The entry point survives: Codility signature for Dart/JS, the named function for Kotlin.
        for (t in TASKS) {
            assertTrue("solution(" in starterCode(CodeLang.Dart.source(t.id), CodeLang.Dart), t.id)
            assertTrue("function solution(" in starterCode(CodeLang.JavaScript.source(t.id), CodeLang.JavaScript), t.id)
        }
        val lru = starterCode(CodeLang.Kotlin.source("LRUCache"), CodeLang.Kotlin)
        assertTrue("class LRUCache(private val capacity: Int) {" in lru && "fun lruCache(capacity: Int, ops: String): IntArray {" in lru)
        assertTrue("unlink" !in lru, "implementation leaked:\n$lru")
    }

    @Test fun everyWidgetHasAStarterAndKeepsGivenCode() {
        for (c in COMPONENTS) for (l in CodeLang.COMPONENT) check(c.id, l)
        val flutter = starterCode(CodeLang.Flutter.source("DebouncedSearch"), CodeLang.Flutter)
        assertTrue("Future<List<String>> search(String query) async {" in flutter, "fake API must be given in full")
        assertTrue("class DebouncedSearch extends StatefulWidget" in flutter && "return const Placeholder();" in flutter)
        assertTrue("_generation" !in flutter, "implementation leaked")
        val react = starterCode(CodeLang.React.source("PaginatedList"), CodeLang.React)
        assertTrue("export function createFakePageApi" in react && "export default function PaginatedList(" in react)
        assertTrue("inFlight" !in react, "implementation leaked")
        val compose = starterCode(CodeLang.Compose.source("DebouncedSearch"), CodeLang.Compose)
        assertTrue("fun DebouncedSearch(api: SearchApi" in compose && "LaunchedEffect" !in compose)
    }

    @Test fun hints() {
        assertTrue(hintFrom(CodeLang.Kotlin.source("TwoSum")).startsWith("Indices [i, j]"))
        assertTrue("Kahn" in hintFrom(CodeLang.JavaScript.source("CourseSchedule")))
        assertTrue("debounce" in hintFrom(CodeLang.Flutter.source("DebouncedSearch")))
    }

    @Test fun sessionTimer() {
        val s = InterviewSession("x")
        s.minutes = 15
        s.start()
        repeat(60) { s.tick() }
        assertEquals("14:00", formatClock(s.remaining))
        s.phase = InterviewPhase.Paused
        repeat(100) { s.tick() }
        assertEquals(14 * 60, s.remaining)
        s.phase = InterviewPhase.Running
        repeat(10_000) { s.tick() }
        assertEquals(InterviewPhase.Finished, s.phase)
        assertTrue(s.timeUp)
        assertEquals(0, s.remaining)
    }
}

@OptIn(ExperimentalTestApi::class)
class InterviewModeUiTest {
    @Test fun fullMockInterview() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { App() }
        onNodeWithTag("home-search").performTextInput("two sum")
        mainClock.advanceTimeByFrame()
        onNodeWithText("Two Sum").performClick()
        mainClock.advanceTimeByFrame()
        onNodeWithTag("tab-interview").performClick()
        mainClock.advanceTimeByFrame()
        onNodeWithTag("itv-minutes-15").performClick()
        onNodeWithTag("itv-lang-JavaScript").performClick()
        onNodeWithTag("itv-start").performClick()
        mainClock.advanceTimeByFrame()
        onNodeWithTag("itv-timer").assertTextEquals("15:00")
        onNodeWithText("function solution(A, target) {", substring = true).assertExists() // starter, not the answer
        onNodeWithText("firstIndex", substring = true).assertDoesNotExist()
        mainClock.advanceTimeBy(61_000)
        onNodeWithTag("itv-timer").assertTextEquals("13:59")
        // The timer keeps running on other tabs; the tab label shows it.
        onNodeWithText("Run").performClick()
        mainClock.advanceTimeBy(60_000)
        onNodeWithTag("tab-interview").assertTextContains("12:59")
        onNodeWithTag("tab-interview").performClick()
        mainClock.advanceTimeByFrame()
        // Pause stops the clock.
        onNodeWithTag("itv-pause").performClick()
        mainClock.advanceTimeBy(30_000)
        onNodeWithTag("itv-timer").assertTextEquals("12:59")
        onNodeWithTag("itv-pause").performClick()
        // Hint, then reveal needs two taps.
        onNodeWithTag("itv-hint").performClick()
        mainClock.advanceTimeByFrame()
        onNodeWithTag("itv-hint-text").assertTextContains("one pass with a map", substring = true, ignoreCase = true)
        onNodeWithTag("itv-reveal").performClick()
        mainClock.advanceTimeByFrame()
        onNodeWithTag("itv-view-ref").assertDoesNotExist()
        onNodeWithTag("itv-reveal").performClick()
        mainClock.advanceTimeByFrame()
        onNodeWithTag("itv-view-ref").performClick()
        mainClock.advanceTimeByFrame()
        onNodeWithText("firstIndex", substring = true).assertExists()
        // End early.
        onNodeWithTag("itv-end").performClick()
        mainClock.advanceTimeByFrame()
        onNodeWithTag("itv-finished").assertExists()
        onNodeWithText("Finished in 02:0", substring = true).assertExists()
    }
}
