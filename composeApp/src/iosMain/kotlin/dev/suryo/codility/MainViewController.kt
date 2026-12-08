package dev.suryo.codility

import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.window.ComposeUIViewController

// DoNothing: don't pan the whole screen when the keyboard opens. App() uses
// safeDrawingPadding (includes IME insets), so the editor shrinks above the keyboard.
fun MainViewController() = ComposeUIViewController(
    configure = { onFocusBehavior = OnFocusBehavior.DoNothing },
) { App() }
