package app.tierra.phrases.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import app.tierra.phrases.data.PhraseRepository

class TierraGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = PhraseRepository(context)
        val lang = repo.getLanguage()
        val phrase = repo.phrasesForTheme("E03").firstOrNull() ?: repo.phrases.first()

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(Color(0xFF173529))
                    .padding(16.dp)
            ) {
                Text(
                    text = "TIERRA",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFDFC07A)),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(GlanceModifier.height(8.dp))
                Text(
                    text = phrase.text(lang),
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFFAF6EC)),
                        fontSize = 15.sp
                    )
                )
            }
        }
    }
}

class TierraWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TierraGlanceWidget()
}
