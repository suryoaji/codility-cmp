package dev.suryo.codility

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import dev.suryo.codility.components.DebouncedSearch
import dev.suryo.codility.components.FakeFeedApi
import dev.suryo.codility.components.FakePageApi
import dev.suryo.codility.components.FakeSearchApi
import dev.suryo.codility.components.FormWizard
import dev.suryo.codility.components.OtpInput
import dev.suryo.codility.components.PaginatedList
import dev.suryo.codility.components.RefreshableFeed
import dev.suryo.codility.components.Stopwatch
import dev.suryo.codility.components.TicTacToe
import dev.suryo.codility.components.UndoRedoEditor
import dev.suryo.codility.components.formatStopwatch
import dev.suryo.codility.components.winningLine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Hidden tests for the interview widgets. Async ones run on a manual test clock. */
@OptIn(ExperimentalTestApi::class)
class InterviewWidgetsTest {

    @Test fun debouncedSearchSendsOneRequestAfterTyping() = runComposeUiTest {
        val api = FakeSearchApi(latencyMs = 400)
        mainClock.autoAdvance = false
        setContent { DebouncedSearch(api) }
        onNodeWithTag("dsearch-hint").assertExists()
        onNodeWithTag("dsearch-input").performTextInput("i")
        mainClock.advanceTimeBy(500)
        assertEquals(emptyList(), api.queries, "1 letter: no request")
        onNodeWithTag("dsearch-input").performTextInput("n")
        mainClock.advanceTimeBy(100)
        onNodeWithTag("dsearch-input").performTextInput("d")
        mainClock.advanceTimeBy(200)
        assertEquals(emptyList(), api.queries, "still inside the 300 ms debounce")
        mainClock.advanceTimeBy(150)
        assertEquals(listOf("ind"), api.queries, "exactly one request, for the final text")
        onNodeWithTag("dsearch-loading").assertExists()
        mainClock.advanceTimeBy(450)
        onAllNodesWithTag("dsearch-result").assertCountEquals(2) // India, Indonesia
    }

    @Test fun debouncedSearchIgnoresStaleResponse() = runComposeUiTest {
        val api = FakeSearchApi(latencyMs = 400)
        mainClock.autoAdvance = false
        setContent { DebouncedSearch(api) }
        onNodeWithTag("dsearch-input").performTextInput("ind")
        mainClock.advanceTimeBy(350) // request for "ind" is in flight
        onNodeWithTag("dsearch-input").performTextInput("o")
        mainClock.advanceTimeBy(1_000)
        assertEquals(listOf("ind", "indo"), api.queries)
        onAllNodesWithTag("dsearch-result").assertCountEquals(1)
        onNodeWithTag("dsearch-result").assertTextEquals("Indonesia")
    }

    @Test fun debouncedSearchEmptyErrorAndRetry() = runComposeUiTest {
        val api = FakeSearchApi(latencyMs = 400)
        mainClock.autoAdvance = false
        setContent { DebouncedSearch(api) }
        onNodeWithTag("dsearch-input").performTextInput("zz")
        mainClock.advanceTimeBy(1_000)
        onNodeWithTag("dsearch-empty").assertExists()
        api.failNext = true
        onNodeWithTag("dsearch-input").performTextReplacement("spa")
        mainClock.advanceTimeBy(1_000)
        onNodeWithTag("dsearch-error").assertTextEquals("Network error")
        onNodeWithTag("dsearch-retry").performClick()
        mainClock.advanceTimeBy(1_000)
        onNodeWithTag("dsearch-result").assertTextEquals("Spain")
    }

    @Test fun paginatedListLoadsPagesWithoutDuplicatesAndRetries() = runComposeUiTest {
        val api = FakePageApi(total = 45, latencyMs = 500, failOnce = setOf(1))
        mainClock.autoAdvance = false
        setContent { PaginatedList(api) }
        mainClock.advanceTimeBy(600)
        onNodeWithTag("page-count").assertTextEquals("20 items loaded")
        // Reach the end: page 2 (index 1) is requested once even though we keep scrolling.
        onNodeWithTag("page-list").performScrollToIndex(18)
        mainClock.advanceTimeBy(50)
        onNodeWithTag("page-list").performScrollToIndex(20)
        mainClock.advanceTimeBy(600)
        assertEquals(listOf(0, 1), api.requested)
        onNodeWithTag("page-list").performScrollToIndex(20)
        onNodeWithTag("page-error").assertExists()
        mainClock.advanceTimeBy(2_000)
        assertEquals(listOf(0, 1), api.requested, "no automatic retry loop")
        onNodeWithTag("page-retry").performClick()
        mainClock.advanceTimeBy(600)
        onNodeWithTag("page-count").assertTextEquals("40 items loaded")
        onNodeWithTag("page-list").performScrollToIndex(39)
        mainClock.advanceTimeBy(600)
        onNodeWithTag("page-count").assertTextEquals("45 items loaded")
        onNodeWithTag("page-list").performScrollToIndex(45)
        mainClock.advanceTimeBy(100)
        onNodeWithTag("page-end").assertExists()
        assertEquals(listOf(0, 1, 1, 2), api.requested)
    }

    @Test fun refreshableFeedStates() = runComposeUiTest {
        val api = FakeFeedApi(outcomes = listOf(false, true, false), latencyMs = 600)
        mainClock.autoAdvance = false
        setContent { RefreshableFeed(api) }
        mainClock.advanceTimeBy(50)
        onNodeWithTag("feed-loading").assertExists()
        mainClock.advanceTimeBy(700)
        onNodeWithTag("feed-error").assertTextEquals("Server error (500)")
        onNodeWithTag("feed-retry").performClick()
        mainClock.advanceTimeBy(700)
        onAllNodesWithTag("feed-post").assertCountEquals(5)
        onAllNodesWithTag("feed-post")[0].assertTextEquals("Post 1 · version 2")
        // Refresh that fails: old posts stay, small error appears.
        onNodeWithTag("feed-refresh").performClick()
        mainClock.advanceTimeBy(100)
        onNodeWithTag("feed-refreshing").assertExists()
        onAllNodesWithTag("feed-post").assertCountEquals(5)
        mainClock.advanceTimeBy(700)
        onNodeWithTag("feed-refresh-error").assertTextContains("Couldn't refresh", substring = true)
        onAllNodesWithTag("feed-post")[0].assertTextEquals("Post 1 · version 2")
        // Refresh that works replaces the posts and clears the error.
        onNodeWithTag("feed-refresh").performClick()
        mainClock.advanceTimeBy(700)
        onAllNodesWithTag("feed-post")[0].assertTextEquals("Post 1 · version 4")
        onNodeWithTag("feed-refresh-error").assertDoesNotExist()
    }

    @Test fun otpTypingBackspacePasteAndVerify() = runComposeUiTest {
        setContent { OtpInput() }
        val field = onNodeWithTag("otp-field")
        field.performTextInput("1")
        field.performTextInput("2")
        onNodeWithTag("otp-box-0", useUnmergedTree = true).assertTextEquals("1")
        onNodeWithTag("otp-box-1", useUnmergedTree = true).assertTextEquals("2")
        field.performTextReplacement("1") // backspace
        onNodeWithTag("otp-box-1", useUnmergedTree = true).assertTextEquals("")
        field.performTextReplacement("9a9 999-9") // paste with junk: digits only, max 6
        onNodeWithTag("otp-status").assertTextEquals("Wrong code, try again")
        onNodeWithTag("otp-box-0", useUnmergedTree = true).assertTextEquals("")
        field.performTextReplacement("123456")
        onNodeWithTag("otp-status").assertTextEquals("Verified")
        onNodeWithTag("otp-box-5", useUnmergedTree = true).assertTextEquals("6")
    }

    @Test fun stopwatchPauseKeepsTime() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { Stopwatch() }
        fun seconds(): Double {
            val text = onNodeWithTag("sw-time").fetchSemanticsNode().config[SemanticsProperties.Text].first().text
            val (m, s) = text.split(":")
            return m.toInt() * 60 + s.toDouble()
        }
        onNodeWithTag("sw-reset").assertIsNotEnabled()
        onNodeWithTag("sw-start").performClick()
        mainClock.advanceTimeBy(1_500)
        assertTrue(seconds() in 1.4..1.5, "running: ${seconds()}")
        onNodeWithTag("sw-lap").performClick()
        mainClock.advanceTimeByFrame()
        onNodeWithTag("sw-lap-1").assertExists()
        onNodeWithTag("sw-start").performClick() // pause
        val paused = seconds()
        mainClock.advanceTimeBy(5_000)
        assertEquals(paused, seconds(), "paused time must not move")
        onNodeWithTag("sw-lap").assertIsNotEnabled()
        onNodeWithTag("sw-start").assertTextEquals("Resume")
        onNodeWithTag("sw-start").performClick() // resume
        mainClock.advanceTimeBy(1_000)
        assertTrue(seconds() in (paused + 0.8)..(paused + 1.1), "resumed from $paused: ${seconds()}")
        onNodeWithTag("sw-start").performClick()
        mainClock.advanceTimeByFrame()
        onNodeWithTag("sw-reset").assertIsEnabled().performClick()
        mainClock.advanceTimeByFrame()
        onNodeWithTag("sw-time").assertTextEquals("00:00.0")
        onNodeWithTag("sw-lap-1").assertDoesNotExist()
        assertEquals("01:05.3", formatStopwatch(65_340))
    }

    @Test fun formWizardValidatesAndKeepsData() = runComposeUiTest {
        setContent { FormWizard() }
        onNodeWithTag("wiz-step").assertTextEquals("Step 1 of 3")
        onNodeWithTag("wiz-next").assertIsNotEnabled()
        onNodeWithTag("wiz-email").performTextInput("ryo@")
        onNodeWithTag("wiz-error").assertExists()
        onNodeWithTag("wiz-email").performTextInput("mail.dev")
        onNodeWithTag("wiz-next").assertIsEnabled().performClick()
        onNodeWithTag("wiz-step").assertTextEquals("Step 2 of 3")
        onNodeWithTag("wiz-name").performTextInput("Ryo")
        onNodeWithTag("wiz-age").performTextInput("15")
        onNodeWithTag("wiz-next").assertIsNotEnabled()
        onNodeWithTag("wiz-age").performTextReplacement("30")
        onNodeWithTag("wiz-back").performClick()
        onNodeWithTag("wiz-email").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("ryo@mail.dev")))
        onNodeWithTag("wiz-next").performClick()
        onNodeWithTag("wiz-age").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("30")))
        onNodeWithTag("wiz-next").performClick()
        onNodeWithTag("wiz-summary").assertTextEquals("Email: ryo@mail.dev\nName: Ryo\nAge: 30")
        onNodeWithTag("wiz-submit").performClick()
        onNodeWithTag("wiz-done").assertTextEquals("Account created for Ryo")
    }

    @Test fun undoRedoStacks() = runComposeUiTest {
        setContent { UndoRedoEditor() }
        val input = onNodeWithTag("ur-input")
        fun text() = input.fetchSemanticsNode().config[SemanticsProperties.EditableText].text
        onNodeWithTag("ur-undo").assertIsNotEnabled()
        input.performTextInput("a")
        input.performTextInput("b")
        assertEquals("ab", text())
        onNodeWithTag("ur-undo").performClick()
        assertEquals("a", text())
        onNodeWithTag("ur-undo").performClick()
        assertEquals("", text())
        onNodeWithTag("ur-undo").assertIsNotEnabled()
        onNodeWithTag("ur-redo").performClick()
        assertEquals("a", text())
        onNodeWithTag("ur-count").assertTextEquals("Undo 1 · Redo 1")
        input.performTextInput("c")
        onNodeWithTag("ur-redo").assertIsNotEnabled()
        onNodeWithTag("ur-count").assertTextEquals("Undo 2 · Redo 0")
        input.performTextClearance()
        onNodeWithTag("ur-undo").performClick()
        assertEquals("ac", text())
    }

    @Test fun ticTacToeWinDrawAndIgnoredTaps() = runComposeUiTest {
        setContent { TicTacToe() }
        fun play(vararg cells: Int) = cells.forEach { onNodeWithTag("ttt-cell-$it").performClick() }
        onNodeWithTag("ttt-status").assertTextEquals("X's turn")
        play(0)
        play(0) // filled: ignored
        onNodeWithTag("ttt-status").assertTextEquals("O's turn")
        play(3, 1, 4, 2) // X: 0,1,2
        onNodeWithTag("ttt-status").assertTextEquals("X wins")
        play(8) // after win: ignored
        onNodeWithTag("ttt-status").assertTextEquals("X wins")
        onNodeWithTag("ttt-reset").performClick()
        onNodeWithTag("ttt-status").assertTextEquals("X's turn")
        play(0, 1, 2, 4, 3, 5, 7, 6, 8) // a full board, no line
        onNodeWithTag("ttt-status").assertTextEquals("Draw")
        assertEquals(listOf(2, 4, 6), winningLine(listOf("", "", "O", "", "O", "", "O", "", "")))
    }
}
