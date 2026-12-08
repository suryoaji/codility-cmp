package dev.suryo.codility

/** Platform key-value storage (SharedPreferences / NSUserDefaults / java.util.prefs). */
expect fun readSetting(key: String): String?

expect fun writeSetting(key: String, value: String?)

/** Quiz scores per task id: (right, asked). Persisted as "Id=right/asked;Id=right/asked". */
object ScoreStore {
    private const val KEY = "quiz_scores_v1"

    fun load(): Map<String, Pair<Int, Int>> = decode(readSetting(KEY))

    fun save(scores: Map<String, Pair<Int, Int>>) =
        writeSetting(KEY, if (scores.isEmpty()) null else encode(scores))

    fun encode(scores: Map<String, Pair<Int, Int>>): String =
        scores.entries.sortedBy { it.key }.joinToString(";") { (id, s) -> "$id=${s.first}/${s.second}" }

    /** Unknown or malformed entries are dropped rather than crashing the app. */
    fun decode(text: String?): Map<String, Pair<Int, Int>> {
        if (text.isNullOrBlank()) return emptyMap()
        val known = TASKS.map { it.id }.toSet() + dev.suryo.codility.bigo.BIGO_QUIZ_ID
        return text.split(';').mapNotNull { entry ->
            val id = entry.substringBefore('=', "")
            val right = entry.substringAfter('=', "").substringBefore('/').toIntOrNull()
            val asked = entry.substringAfter('/', "").toIntOrNull()
            if (id in known && right != null && asked != null && right in 0..asked) id to (right to asked) else null
        }.toMap()
    }
}
