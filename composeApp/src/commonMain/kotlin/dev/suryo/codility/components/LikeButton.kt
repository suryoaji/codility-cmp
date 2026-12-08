package dev.suryo.codility.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// region component:LikeButton
/**
 * Toggleable like button. Starts at [initialCount] likes, not liked.
 * Tap: liked, count + 1. Tap again: back to the start.
 */
@Composable
fun LikeButton(initialCount: Int = 100) {
    var liked by remember { mutableStateOf(false) }
    val count = initialCount + if (liked) 1 else 0
    val container by animateColorAsState(
        if (liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
    )
    val content = if (liked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        onClick = { liked = !liked },
        shape = CircleShape,
        color = container,
        contentColor = content,
        modifier = Modifier.testTag("like-button").semantics { selected = liked },
    ) {
        Row(Modifier.padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (liked) "♥" else "♡", fontSize = 20.sp)
            Spacer(Modifier.width(8.dp))
            Text(if (liked) "Liked" else "Like", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(12.dp))
            Text("$count", modifier = Modifier.testTag("like-counter"))
        }
    }
}
// endregion
