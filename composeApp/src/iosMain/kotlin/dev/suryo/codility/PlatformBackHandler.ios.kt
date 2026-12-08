package dev.suryo.codility

import androidx.compose.runtime.Composable

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // No system back here; the "‹ All tasks" button handles navigation.
}
