package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// region component:PaginatedList
/**
 * Infinite list: loads the first page, then the next one when the user is
 * within 5 rows of the end. A `loading` guard prevents duplicate requests;
 * a failed page shows an inline error with Retry (no automatic retry loop);
 * the footer says "No more items" at the end.
 */
@Composable
fun PaginatedList(api: PageApi = remember { FakePageApi() }, pageSize: Int = 20) {
    val items = remember { mutableStateListOf<String>() }
    var nextPage by remember { mutableIntStateOf(0) }
    var hasMore by remember { mutableStateOf(true) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    fun loadMore() {
        if (loading || !hasMore) return
        loading = true
        error = null
        scope.launch {
            try {
                val page = api.page(nextPage, pageSize)
                items += page.items
                hasMore = page.hasMore
                nextPage++
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.message ?: "Couldn't load"
            } finally {
                loading = false
            }
        }
    }

    val nearEnd by remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            last >= items.size - 5
        }
    }
    LaunchedEffect(nearEnd, items.size) {
        if (nearEnd && error == null) loadMore()
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("${items.size} items loaded", style = MaterialTheme.typography.labelLarge, modifier = Modifier.testTag("page-count"))
        LazyColumn(state = listState, modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).testTag("page-list")) {
            itemsIndexed(items, key = { _, it -> it }) { i, item ->
                Text(item, modifier = Modifier.padding(vertical = 10.dp).testTag("page-row-${i + 1}"))
                HorizontalDivider()
            }
            item(key = "footer") {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    when {
                        loading -> CircularProgressIndicator(Modifier.size(24.dp).testTag("page-loading"))
                        error != null -> {
                            Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f).testTag("page-error"))
                            TextButton(onClick = { loadMore() }, modifier = Modifier.testTag("page-retry")) { Text("Retry") }
                        }
                        !hasMore -> Text("No more items", modifier = Modifier.testTag("page-end"))
                    }
                }
            }
        }
    }
}
// endregion
