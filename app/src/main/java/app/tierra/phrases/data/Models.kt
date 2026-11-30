package app.tierra.phrases.data

import app.tierra.phrases.R
import kotlinx.serialization.Serializable

enum class Tier(val rank: Int, val label: String, val dailyPushes: Int) {
    FREE(0, "Free", 1),
    PLUS(1, "Plus", 5),
    DEEP_PASS(2, "Deep Pass", 6);

    companion object {
        fun fromString(raw: String): Tier = when (raw.lowercase()) {
            "plus" -> PLUS
            "deep pass", "deep_pass" -> DEEP_PASS
            else -> FREE
        }
    }
}

@Serializable
data class ThemeItem(
    val code: String,
    val tier: String,
    val en: String,
    val es: String
) {
    val requiredTier: Tier get() = Tier.fromString(tier)
    fun title(lang: String): String = if (lang == "es") es else en
}

@Serializable
data class PhraseItem(
    val id: String,
    val theme: String,
    val en: String,
    val es: String
) {
    fun text(lang: String): String = if (lang == "es") es else en
}

@Serializable
data class PhraseBundle(
    val themes: List<ThemeItem>,
    val phrases: List<PhraseItem>
)

data class MoodAtmosphere(
    val id: String,
    val tier: Tier,
    val labelEn: String,
    val labelEs: String,
    val isDark: Boolean,
    val drawableRes: Int
) {
    fun label(lang: String): String = if (lang == "es") labelEs else labelEn
}

val ALL_MOODS = listOf(
    MoodAtmosphere("sage", Tier.FREE, "Morning Sage", "Salvia", false, R.drawable.bg_morning_sage),
    MoodAtmosphere("terra", Tier.FREE, "Warm Sand", "Arena cálida", false, R.drawable.bg_warm_sand),
    MoodAtmosphere("forest", Tier.FREE, "Deep Forest", "Bosque", true, R.drawable.bg_deep_forest),
    MoodAtmosphere("ocean", Tier.PLUS, "Ocean Mist", "Bruma marina", false, R.drawable.bg_ocean_mist),
    MoodAtmosphere("lavender", Tier.PLUS, "Dusk Lavender", "Lavanda suave", false, R.drawable.bg_dusk_lavender),
    MoodAtmosphere("golden", Tier.PLUS, "Golden Hour", "Hora dorada", false, R.drawable.bg_golden_hour),
    MoodAtmosphere("indigo", Tier.DEEP_PASS, "Midnight Indigo", "Índigo nocturno", true, R.drawable.bg_midnight_indigo),
    MoodAtmosphere("linen", Tier.DEEP_PASS, "Warm Linen", "Lino cálido", false, R.drawable.bg_warm_linen)
)
