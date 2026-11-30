package app.tierra.phrases

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.tierra.phrases.audio.PhraseAudioEngine
import app.tierra.phrases.data.PhraseRepository
import app.tierra.phrases.sos.HapticBreathEngine
import app.tierra.phrases.ui.TierraNavApp
import app.tierra.phrases.ui.TierraTheme

class MainActivity : ComponentActivity() {
    private lateinit var audioEngine: PhraseAudioEngine
    private lateinit var hapticEngine: HapticBreathEngine
    private lateinit var repository: PhraseRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        repository = PhraseRepository(this)
        audioEngine = PhraseAudioEngine(this)
        hapticEngine = HapticBreathEngine(this)

        setContent {
            TierraTheme {
                TierraNavApp(
                    repository = repository,
                    audioEngine = audioEngine,
                    hapticEngine = hapticEngine,
                    onSecureScreen = { secure ->
                        if (secure) {
                            window.setFlags(
                                WindowManager.LayoutParams.FLAG_SECURE,
                                WindowManager.LayoutParams.FLAG_SECURE
                            )
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        }
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        audioEngine.release()
    }
}
