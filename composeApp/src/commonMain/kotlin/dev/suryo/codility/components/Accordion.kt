package dev.suryo.codility.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp

val ACCORDION_SECTIONS = listOf(
    "Shipping" to "Orders ship within 2 business days. Tracking is emailed once the parcel leaves.",
    "Returns" to "Return unused items within 30 days for a full refund.",
    "Warranty" to "Hardware is covered for 12 months against manufacturing defects.",
)

// region component:Accordion
/**
 * Accordion where at most one section is open. Tapping a closed header opens
 * it (closing any other); tapping the open header closes it.
 */
@Composable
fun Accordion(sections: List<Pair<String, String>> = ACCORDION_SECTIONS) {
    var openIndex by remember { mutableStateOf<Int?>(null) }
    Column(Modifier.fillMaxWidth()) {
        sections.forEachIndexed { i, (title, body) ->
            val open = openIndex == i
            Row(
                Modifier
                    .fillMaxWidth()
                    .testTag("accordion-header-$i")
                    .semantics { stateDescription = if (open) "expanded" else "collapsed" }
                    .clickable(role = Role.Button) { openIndex = if (open) null else i }
                    .padding(vertical = 14.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(if (open) "−" else "+", style = MaterialTheme.typography.titleMedium)
            }
            AnimatedVisibility(open) {
                Text(
                    body,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 14.dp).testTag("accordion-body-$i"),
                )
            }
            if (i < sections.lastIndex) HorizontalDivider()
        }
    }
}
// endregion
