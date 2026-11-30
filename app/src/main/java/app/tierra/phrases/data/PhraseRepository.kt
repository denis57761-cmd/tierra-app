package app.tierra.phrases.data

import android.content.Context
import kotlinx.serialization.json.Json

class PhraseRepository(context: Context) {
    private val prefs = context.getSharedPreferences("tierra_prefs", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    val bundle: PhraseBundle by lazy {
        val raw = context.assets.open("tierra_phrases.json").bufferedReader().use { it.readText() }
        json.decodeFromString(raw)
    }

    val themes: List<ThemeItem> get() = bundle.themes
    val phrases: List<PhraseItem> get() = bundle.phrases

    fun phrasesForTheme(code: String): List<PhraseItem> = phrases.filter { it.theme == code }

    fun getLanguage(): String = prefs.getString("lang", "en") ?: "en"
    fun setLanguage(lang: String) { prefs.edit().putString("lang", lang).apply() }

    fun getMoodIndex(): Int = prefs.getInt("mood_idx", 0).coerceIn(0, ALL_MOODS.lastIndex)
    fun setMoodIndex(idx: Int) { prefs.edit().putInt("mood_idx", idx).apply() }

    fun getPresenceDays(): Int = prefs.getInt("presence_days", 1)
    fun incrementPresence(): Int {
        val next = getPresenceDays() + 1
        prefs.edit().putInt("presence_days", next).apply()
        return next
    }

    fun getFavorites(): Set<String> = prefs.getStringSet("favorites", setOf("F01-01", "E03-01"))?.toSet() ?: emptySet()
    fun toggleFavorite(id: String): Set<String> {
        val updated = getFavorites().toMutableSet()
        if (!updated.add(id)) updated.remove(id)
        prefs.edit().putStringSet("favorites", updated).apply()
        return updated
    }

    fun recordSomatic(tag: String) {
        val key = "somatic_$tag"
        prefs.edit().putInt(key, prefs.getInt(key, 0) + 1).apply()
    }

    fun getSomaticCounts(): Map<String, Int> = listOf("warmth", "relief", "stillness", "resistance")
        .associateWith { prefs.getInt("somatic_$it", 0) }
}
