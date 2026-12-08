package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// region component:StarRating
/**
 * Five-star rating. Tapping star k sets the rating to k; tapping the current
 * rating's star again clears it to 0. Stars 1..rating render filled.
 */
@Composable
fun StarRating(max: Int = 5) {
    var rating by remember { mutableIntStateOf(0) }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (star in 1..max) {
                val filled = star <= rating
                Text(
                    if (filled) "★" else "☆",
                    fontSize = 36.sp,
                    textAlign = TextAlign.Center,
                    color = if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("star-$star")
                        .selectable(selected = filled, role = Role.RadioButton) {
                            rating = if (rating == star) 0 else star
                        },
                )
            }
        }
        Text(
            if (rating == 0) "No rating" else "$rating/$max",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.testTag("rating-label"),
        )
    }
}
// endregion
