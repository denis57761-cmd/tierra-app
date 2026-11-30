package app.tierra.phrases.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.io.File
import java.util.Locale

class PhraseAudioEngine(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    init {
        tts = TextToSpeech(context) { status ->
            ready = (status == TextToSpeech.SUCCESS)
        }
    }

    fun speakThreeTimes(text: String, lang: String, onStep: (Int) -> Unit, onFinish: () -> Unit) {
        if (!ready) { onFinish(); return }
        stopSpeaking()
        val engine = tts ?: return
        engine.language = if (lang == "es") Locale("es", "ES") else Locale.US
        engine.setSpeechRate(0.82f)
        engine.setPitch(0.96f)

        var count = 0
        fun speakNext() {
            count++
            if (count > 3) {
                mainHandler.post { onFinish() }
                return
            }
            mainHandler.post { onStep(count) }
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tierra_read_$count")
        }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onError(utteranceId: String?) { mainHandler.post { onFinish() } }
            override fun onDone(utteranceId: String?) {
                mainHandler.postDelayed({ speakNext() }, 1500L)
            }
        })
        speakNext()
    }

    fun stopSpeaking() {
        mainHandler.removeCallbacksAndMessages(null)
        tts?.stop()
    }

    fun voiceFileFor(phraseId: String): File =
        File(context.filesDir, "voice_${phraseId.replace(Regex("[^A-Za-z0-9_-]"), "_")}.m4a")

    fun hasRecording(phraseId: String): Boolean = voiceFileFor(phraseId).exists()

    fun startRecording(phraseId: String): Boolean = try {
        stopRecording()
        val file = voiceFileFor(phraseId)
        val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else @Suppress("DEPRECATION") MediaRecorder()
        r.setAudioSource(MediaRecorder.AudioSource.MIC)
        r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        r.setOutputFile(file.absolutePath)
        r.prepare()
        r.start()
        recorder = r
        true
    } catch (_: Exception) {
        false
    }

    fun stopRecording() {
        try {
            recorder?.stop()
            recorder?.release()
        } catch (_: Exception) {}
        recorder = null
    }

    fun playRecording(phraseId: String, onComplete: () -> Unit = {}) {
        val file = voiceFileFor(phraseId)
        if (!file.exists()) return
        try {
            player?.release()
            player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener { onComplete() }
                prepare()
                start()
            }
        } catch (_: Exception) {}
    }

    fun release() {
        stopSpeaking()
        stopRecording()
        tts?.shutdown()
        player?.release()
    }
}
