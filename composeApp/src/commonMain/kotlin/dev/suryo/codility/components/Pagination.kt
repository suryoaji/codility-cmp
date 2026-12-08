package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

// region component:Pagination
/**
 * Pages through "Item 1".."Item [total]", [pageSize] per page. Prev is
 * disabled on the first page, Next on the last; label reads "Page x of y".
 */
@Composable
fun Pagination(total: Int = 23, pageSize: Int = 5) {
    val pages = maxOf(1, (total + pageSize - 1) / pageSize)
    var page by remember { mutableIntStateOf(1) }
    val first = (page - 1) * pageSize + 1
    val last = minOf(total, page * pageSize)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (n in first..last) {
            Text("Item $n", modifier = Modifier.testTag("page-item-$n"))
        }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OutlinedButton(onClick = { page-- }, enabled = page > 1, modifier = Modifier.testTag("page-prev")) {
                Text("‹ Prev")
            }
            Text("Page $page of $pages", style = MaterialTheme.typography.labelLarge, modifier = Modifier.testTag("page-label"))
            OutlinedButton(onClick = { page++ }, enabled = page < pages, modifier = Modifier.testTag("page-next")) {
                Text("Next ›")
            }
        }
    }
}
// endregion
