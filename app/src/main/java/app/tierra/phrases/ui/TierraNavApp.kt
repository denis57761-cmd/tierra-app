package app.tierra.phrases.ui

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tierra.phrases.BuildConfig
import app.tierra.phrases.R
import app.tierra.phrases.audio.PhraseAudioEngine
import app.tierra.phrases.billing.BillingManager
import app.tierra.phrases.data.ALL_MOODS
import app.tierra.phrases.data.PhraseRepository
import app.tierra.phrases.data.Tier
import app.tierra.phrases.sos.HapticBreathEngine
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TierraNavApp(
    repository: PhraseRepository,
    audioEngine: PhraseAudioEngine,
    hapticEngine: HapticBreathEngine,
    onSecureScreen: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val activeTier by BillingManager.currentTier.collectAsState()

    var tab by remember { mutableStateOf("today") }
    var lang by remember { mutableStateOf(repository.getLanguage()) }
    var moodIdx by remember { mutableIntStateOf(repository.getMoodIndex()) }
    var selectedThemeCode by remember { mutableStateOf("E03") }
    var phraseIdx by remember { mutableIntStateOf(0) }
    var readStep by remember { mutableIntStateOf(0) }
    var presenceDays by remember { mutableIntStateOf(repository.getPresenceDays()) }
    var favorites by remember { mutableStateOf(repository.getFavorites()) }
    var showMoodSheet by remember { mutableStateOf(false) }
    var showEveningDialog by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    val mood = ALL_MOODS[moodIdx.coerceIn(0, ALL_MOODS.lastIndex)]
    val cardBg = if (mood.isDark) Color(0xCC101E19) else Color(0xD9FFFFFF)
    val ink = if (mood.isDark) Color(0xFFF4F7F5) else Color(0xFF13221C)
    val subInk = if (mood.isDark) Color(0xFFB7CFC4) else Color(0xFF475C52)

    val currentTheme = repository.themes.firstOrNull { it.code == selectedThemeCode } ?: repository.themes.first()
    val themePhrases = remember(selectedThemeCode) { repository.phrasesForTheme(selectedThemeCode) }
    val currentPhrase = themePhrases.getOrElse(phraseIdx % themePhrases.size.coerceAtLeast(1)) { repository.phrases.first() }

    LaunchedEffect(currentTheme.requiredTier) {
        onSecureScreen(currentTheme.requiredTier != Tier.FREE)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(mood.drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (mood.isDark) Color(0xAA0C1713) else Color(0xAAFFFFFF)
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Image(
                                painter = painterResource(R.mipmap.ic_launcher),
                                contentDescription = "Tierra",
                                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
                            )
                            Column {
                                Text("Tierra", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ink)
                                Text("${activeTier.label} · ${activeTier.dailyPushes} push/day", fontSize = 11.sp, color = subInk)
                            }
                        }
                    },
                    actions = {
                        TextButton(onClick = {
                            lang = if (lang == "en") "es" else "en"
                            repository.setLanguage(lang)
                        }) { Text(lang.uppercase(), fontWeight = FontWeight.Bold, color = ink) }
                        IconButton(onClick = { showMoodSheet = true }) {
                            Icon(Icons.Default.Palette, contentDescription = "Atmosphere", tint = ink)
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(containerColor = if (mood.isDark) Color(0xEE0D1A15) else Color(0xEEFFFFFF)) {
                    listOf(
                        Triple("today", if (lang == "es") "Hoy" else "Today", Icons.Default.WbSunny),
                        Triple("themes", if (lang == "es") "Temas" else "Themes", Icons.Default.GridView),
                        Triple("sos", "SOS", Icons.Default.Air),
                        Triple("rhythm", if (lang == "es") "Ritmo" else "Rhythm", Icons.Default.Favorite),
                        Triple("plans", if (lang == "es") "Planes" else "Plans", Icons.Default.WorkspacePremium)
                    ).forEach { (id, label, icon) ->
                        NavigationBarItem(
                            selected = tab == id,
                            onClick = { tab = id },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                statusMsg?.let { msg ->
                    AssistChip(onClick = { statusMsg = null }, label = { Text(msg) })
                }

                when (tab) {
                    "today" -> {
                        val emotions = if (lang == "es") listOf(
                            "Ansiedad" to "E03", "Culpa" to "V08", "Vergüenza" to "V07",
                            "Agotamiento" to "V06", "Enojo" to "V10", "Confusión" to "S07"
                        ) else listOf(
                            "Anxious" to "E03", "Guilty" to "V08", "Ashamed" to "V07",
                            "Exhausted" to "V06", "Angry" to "V10", "Lost" to "S07"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(emotions) { (lbl, code) ->
                                FilterChip(
                                    selected = selectedThemeCode == code,
                                    onClick = {
                                        val th = repository.themes.firstOrNull { it.code == code }
                                        if (th != null && activeTier.rank >= th.requiredTier.rank) {
                                            selectedThemeCode = code
                                            phraseIdx = 0
                                            readStep = 0
                                        } else {
                                            statusMsg = "Unlock ${th?.requiredTier?.label ?: "Plus"} in Plans"
                                        }
                                    },
                                    label = { Text(lbl) }
                                )
                            }
                        }

                        Surface(
                            color = cardBg,
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(currentTheme.title(lang), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = subInk)
                                    Text(currentPhrase.id, fontSize = 11.sp, color = subInk)
                                }
                                Text(
                                    text = currentPhrase.text(lang),
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 24.sp,
                                    lineHeight = 33.sp,
                                    color = ink
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(if (lang == "es") "3 lecturas lentas" else "3 Slow Reads", fontSize = 13.sp, color = subInk)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        (1..3).forEach { n ->
                                            val done = readStep >= n
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(if (done) Color(0xFF1B4332) else Color.Gray.copy(alpha = 0.2f))
                                                    .clickable {
                                                        readStep = n
                                                        if (n == 3) presenceDays = repository.incrementPresence()
                                                    }
                                            ) { Text("$n", color = if (done) Color.White else ink, fontWeight = FontWeight.Bold) }
                                        }
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    OutlinedButton(onClick = {
                                        audioEngine.speakThreeTimes(currentPhrase.text(lang), lang, { readStep = it }, {})
                                    }) { Text(if (lang == "es") "Escuchar 3×" else "Listen 3×") }
                                    Button(onClick = {
                                        phraseIdx = (phraseIdx + 1) % themePhrases.size.coerceAtLeast(1)
                                        readStep = 0
                                    }) { Text(if (lang == "es") "Siguiente" else "Next") }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    TextButton(onClick = { favorites = repository.toggleFavorite(currentPhrase.id) }) {
                                        Text(if (currentPhrase.id in favorites) "♥ Saved" else "♡ Save", color = ink)
                                    }
                                    TextButton(onClick = { showEveningDialog = true }) {
                                        Text(if (lang == "es") "🌙 Cierre nocturno" else "🌙 Evening Close", color = ink)
                                    }
                                }
                            }
                        }
                    }

                    "themes" -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(repository.themes) { th ->
                                val unlocked = activeTier.rank >= th.requiredTier.rank
                                Surface(
                                    color = cardBg,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        if (unlocked) {
                                            selectedThemeCode = th.code
                                            phraseIdx = 0
                                            tab = "today"
                                        } else {
                                            statusMsg = "Included in ${th.requiredTier.label}"
                                        }
                                    }
                                ) {
                                    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(th.title(lang), fontWeight = FontWeight.SemiBold, color = ink)
                                            Text("${th.code} · 33 phrases", fontSize = 12.sp, color = subInk)
                                        }
                                        Text(if (unlocked) th.requiredTier.label else "🔒 ${th.requiredTier.label}", fontSize = 12.sp, color = subInk)
                                    }
                                }
                            }
                        }
                    }

                    "sos" -> {
                        var running by remember { mutableStateOf(false) }
                        var phase by remember { mutableStateOf(if (lang == "es") "Inhala 4s" else "Inhale 4s") }
                        LaunchedEffect(running) {
                            while (running) {
                                phase = if (lang == "es") "Inhala · 4s" else "Inhale · 4s"
                                hapticEngine.pulseInhale()
                                delay(4000)
                                phase = if (lang == "es") "Pausa · 2s" else "Hold · 2s"
                                hapticEngine.pulseHold()
                                delay(2000)
                                phase = if (lang == "es") "Exhala · 6s" else "Exhale · 6s"
                                hapticEngine.pulseExhale()
                                delay(6000)
                            }
                        }
                        Surface(color = cardBg, shape = RoundedCornerShape(28.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                                Text("SOS Haptic Grounding", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ink)
                                Text(phase, fontFamily = FontFamily.Serif, fontSize = 32.sp, color = ink)
                                Button(onClick = { running = !running }) {
                                    Text(if (running) "Stop" else "Start 4-2-6 Haptic Pulse")
                                }
                            }
                        }
                    }

                    "rhythm" -> {
                        Surface(color = cardBg, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(if (lang == "es") "Días de presencia" else "Days of Presence", fontWeight = FontWeight.Bold, color = ink)
                                Text("$presenceDays", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                                Text("Favorites saved locally: ${favorites.size}", fontSize = 13.sp, color = subInk)
                                Text("Support: ${BuildConfig.SUPPORT_EMAIL}", fontSize = 12.sp, color = subInk)
                            }
                        }
                    }

                    "plans" -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                PlanCard(cardBg, ink, subInk, "Plus Yearly · $49.99/yr", "7-day free trial · 31 themes (1,023 phrases) · 5 pushes/day · +3 atmospheres") {
                                    activity?.let { BillingManager.purchaseProduct(it, BillingManager.PRODUCT_PLUS_YEARLY) { _, m -> statusMsg = m } }
                                }
                            }
                            item {
                                PlanCard(cardBg, ink, subInk, "Deep Pass Yearly · $69.99/yr", "7-day free trial · All 64 themes (2,112 phrases) · 6 pushes/day · All 8 atmospheres") {
                                    activity?.let { BillingManager.purchaseProduct(it, BillingManager.PRODUCT_DEEP_YEARLY) { _, m -> statusMsg = m } }
                                }
                            }
                            item {
                                PlanCard(cardBg, ink, subInk, "Deep Pass Lifetime · $149 once", "Permanent access to all 64 themes & 8 atmospheres") {
                                    activity?.let { BillingManager.purchaseProduct(it, BillingManager.PRODUCT_DEEP_LIFETIME) { _, m -> statusMsg = m } }
                                }
                            }
                            item {
                                TextButton(onClick = { BillingManager.restore { _, m -> statusMsg = m } }) {
                                    Text("Restore Google Play Purchases", color = ink)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showMoodSheet) {
            ModalBottomSheet(onDismissRequest = { showMoodSheet = false }) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (lang == "es") "Atmósfera y fondos" else "Atmosphere & Backgrounds", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    ALL_MOODS.forEachIndexed { idx, m ->
                        val unlocked = activeTier.rank >= m.tier.rank
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                if (unlocked) {
                                    moodIdx = idx
                                    repository.setMoodIndex(idx)
                                    showMoodSheet = false
                                } else {
                                    statusMsg = "Exclusive background for ${m.tier.label}"
                                }
                            }.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(m.label(lang), fontWeight = FontWeight.Medium)
                            Text(if (unlocked) m.tier.label else "🔒 ${m.tier.label}", fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }

        if (showEveningDialog) {
            AlertDialog(
                onDismissRequest = { showEveningDialog = false },
                title = { Text(if (lang == "es") "Cierre nocturno" else "2-Minute Evening Close") },
                text = { Text(if (lang == "es") "Suelto la tensión de hoy. Ahora estoy a salvo y puedo descansar." else "I release today's tension. Right now, I'm safe and allowed to rest.") },
                confirmButton = {
                    TextButton(onClick = {
                        presenceDays = repository.incrementPresence()
                        showEveningDialog = false
                    }) { Text("Release & Rest") }
                }
            )
        }
    }
}

@Composable
private fun PlanCard(bg: Color, ink: Color, sub: Color, title: String, desc: String, onClick: () -> Unit) {
    Surface(color = bg, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ink)
            Text(desc, fontSize = 13.sp, color = sub)
            Button(onClick = onClick) { Text("Select") }
        }
    }
}
