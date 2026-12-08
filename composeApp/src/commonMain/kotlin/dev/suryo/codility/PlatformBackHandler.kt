package dev.suryo.codility

import androidx.compose.runtime.Composable

/** System back (Android back button/gesture). No-op where the platform has none. */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
