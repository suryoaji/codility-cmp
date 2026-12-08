package dev.suryo.codility

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test

/** Tapping outside a text field must clear focus (hides the keyboard on iOS / Android). */
@OptIn(ExperimentalTestApi::class)
class KeyboardDismissTest {
    @Test fun tapOutsideSearchClearsFocus() = runComposeUiTest {
        setContent { App() }
        onNodeWithTag("home-search").performClick().performTextInput("frog")
        onNodeWithTag("home-search").assertIsFocused()
        onNodeWithText("Codility practice").performClick() // plain text, not a control
        onNodeWithTag("home-search").assertIsNotFocused()
    }

    @Test fun tapOutsideMultiLineFieldClearsFocus() = runComposeUiTest {
        setContent { App() }
        onNodeWithText("BinaryGap").performClick()
        val field = onNode(hasSetTextAction())
        field.performClick()
        field.assertIsFocused()
        onNodeWithText("Lesson 1 · Iterations").performClick()
        field.assertIsNotFocused()
    }
}
