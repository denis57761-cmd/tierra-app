package app.tierra.phrases.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TierraColors = lightColorScheme(
    primary = Color(0xFF1B4332),
    onPrimary = Color.White,
    secondary = Color(0xFFB86B35),
    onSecondary = Color.White,
    background = Color(0xFFF6F7F4),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF13221C)
)

@Composable
fun TierraTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = TierraColors, content = content)
}
