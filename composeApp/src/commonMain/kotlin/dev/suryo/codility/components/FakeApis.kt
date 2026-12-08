package dev.suryo.codility.components

import kotlinx.coroutines.delay

// Fake backends for the async widget tasks. In an interview these are "given";
// here they add latency with delay(), so Compose tests control time exactly,
// and they record every call so tests can assert "exactly one request".

class ApiException(message: String) : Exception(message)

val COUNTRIES = listOf(
    "Argentina", "Australia", "Austria", "Belgium", "Brazil", "Canada", "Chile", "China", "Denmark", "Egypt",
    "Finland", "France", "Germany", "India", "Indonesia", "Ireland", "Italy", "Japan", "Kenya", "Malaysia",
    "Mexico", "Netherlands", "Norway", "Peru", "Philippines", "Portugal", "Singapore", "Spain", "Sweden", "Thailand",
)

interface SearchApi {
    suspend fun search(query: String): List<String>
}

class FakeSearchApi(private val latencyMs: Long = 400) : SearchApi {
    val queries = mutableListOf<String>()
    var failNext = false

    override suspend fun search(query: String): List<String> {
        queries += query
        delay(latencyMs)
        if (failNext) {
            failNext = false
            throw ApiException("Network error")
        }
        return COUNTRIES.filter { it.contains(query, ignoreCase = true) }
    }
}

data class Page(val items: List<String>, val hasMore: Boolean)

interface PageApi {
    suspend fun page(index: Int, size: Int): Page
}

class FakePageApi(
    private val total: Int = 95,
    private val latencyMs: Long = 500,
    /** Page indices that fail once (then succeed on retry). */
    failOnce: Set<Int> = setOf(2),
) : PageApi {
    private val failing = failOnce.toMutableSet()
    val requested = mutableListOf<Int>()

    override suspend fun page(index: Int, size: Int): Page {
        requested += index
        delay(latencyMs)
        if (failing.remove(index)) throw ApiException("Couldn't load page ${index + 1}")
        val from = index * size
        val to = minOf(total, from + size)
        return Page((from until to).map { "Item ${it + 1}" }, hasMore = to < total)
    }
}

interface FeedApi {
    suspend fun load(): List<String>
}

/** Each call consumes the next outcome (true = success); after the script, calls succeed. */
class FakeFeedApi(outcomes: List<Boolean> = listOf(false), private val latencyMs: Long = 600) : FeedApi {
    private val script = ArrayDeque(outcomes)
    var calls = 0
        private set

    override suspend fun load(): List<String> {
        calls++
        delay(latencyMs)
        if (!(script.removeFirstOrNull() ?: true)) throw ApiException("Server error (500)")
        return (1..5).map { "Post $it · version $calls" }
    }
}
