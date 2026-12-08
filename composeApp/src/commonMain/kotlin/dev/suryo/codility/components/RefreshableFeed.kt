package dev.suryo.codility.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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

// region component:RefreshableFeed
/** One sealed state for the whole screen: impossible combinations can't happen. */
sealed interface FeedState {
    data object Loading : FeedState
    data class Failed(val message: String) : FeedState
    data class Content(val posts: List<String>, val refreshing: Boolean = false, val refreshError: String? = null) : FeedState
}

/**
 * Loads a feed: full-screen loading, then content or an error with Retry.
 * Pull down (or tap Refresh) to reload: the old posts stay visible while
 * refreshing, and a failed refresh keeps them with a small error message
 * instead of wiping the screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RefreshableFeed(api: FeedApi = remember { FakeFeedApi() }) {
    var state by remember { mutableStateOf<FeedState>(FeedState.Loading) }
    val scope = rememberCoroutineScope()

    fun load(refresh: Boolean) {
        val current = state
        state = if (refresh && current is FeedState.Content) current.copy(refreshing = true, refreshError = null) else FeedState.Loading
        scope.launch {
            state = try {
                FeedState.Content(api.load())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.message ?: "Error"
                if (refresh && current is FeedState.Content) current.copy(refreshing = false, refreshError = "Couldn't refresh: $msg")
                else FeedState.Failed(msg)
            }
        }
    }

    LaunchedEffect(Unit) { load(refresh = false) }

    when (val s = state) {
        FeedState.Loading -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(Modifier.testTag("feed-loading"))
        }
        is FeedState.Failed -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(s.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("feed-error"))
            Button(onClick = { load(refresh = false) }, modifier = Modifier.testTag("feed-retry")) { Text("Retry") }
        }
        is FeedState.Content -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pull down to refresh", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                if (s.refreshing) CircularProgressIndicator(Modifier.size(18.dp).testTag("feed-refreshing"))
                OutlinedButton(onClick = { load(refresh = true) }, enabled = !s.refreshing, modifier = Modifier.testTag("feed-refresh")) {
                    Text("Refresh")
                }
            }
            s.refreshError?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("feed-refresh-error")) }
            PullToRefreshBox(isRefreshing = s.refreshing, onRefresh = { load(refresh = true) }) {
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 280.dp)) {
                    items(s.posts) { Text(it, modifier = Modifier.padding(vertical = 10.dp).testTag("feed-post")) }
                }
            }
        }
    }
}
// endregion
