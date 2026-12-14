package com.example.easyread.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.easyread.data.SpeechLanguage
import com.example.easyread.data.SpeechSpeed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import java.util.UUID

/**
 * Manages Android TextToSpeech with honest language verification and
 * reliable sentence-level Pause, Resume, and Stop controls.
 */
class SpeechController(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null

    private val _state = MutableStateFlow(SpeechState())
    val state: StateFlow<SpeechState> = _state.asStateFlow()

    private var chunks: List<String> = emptyList()
    private var currentChunkIndex: Int = 0
    private var activeLanguage: SpeechLanguage = SpeechLanguage.ENGLISH
    private var activeSpeed: SpeechSpeed = SpeechSpeed.NORMAL
    private var activeSessionId: String = ""

    init {
        try {
            tts = TextToSpeech(appContext, this)
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isEngineReady = false,
                    engineError = "Text-to-Speech could not start on this device.",
                    englishAvailability = VoiceAvailability.UNAVAILABLE,
                    malayalamAvailability = VoiceAvailability.UNAVAILABLE
                )
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    val parsed = parseUtterance(utteranceId) ?: return
                    if (parsed.first != activeSessionId) return
                    currentChunkIndex = parsed.second
                    _state.update {
                        it.copy(
                            playbackStatus = SpeechPlaybackStatus.SPEAKING,
                            currentChunkIndex = parsed.second,
                            activeSpeechError = null
                        )
                    }
                }

                override fun onDone(utteranceId: String?) {
                    val parsed = parseUtterance(utteranceId) ?: return
                    if (parsed.first != activeSessionId) return
                    val nextIndex = parsed.second + 1
                    if (nextIndex < chunks.size) {
                        currentChunkIndex = nextIndex
                        speakCurrentChunk()
                    } else {
                        currentChunkIndex = 0
                        _state.update {
                            it.copy(
                                playbackStatus = SpeechPlaybackStatus.IDLE,
                                currentChunkIndex = 0
                            )
                        }
                    }
                }

                @Deprecated("Deprecated in Android API")
                override fun onError(utteranceId: String?) {
                    handleUtteranceError(utteranceId)
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    handleUtteranceError(utteranceId)
                }
            })

            _state.update { it.copy(isEngineReady = true, engineError = null) }
            refreshVoiceAvailability()
        } else {
            _state.update {
                it.copy(
                    isEngineReady = false,
                    engineError = "No Text-to-Speech engine is ready on this device. Please check Android Text-to-Speech settings.",
                    englishAvailability = VoiceAvailability.UNAVAILABLE,
                    malayalamAvailability = VoiceAvailability.UNAVAILABLE
                )
            }
        }
    }

    private fun handleUtteranceError(utteranceId: String?) {
        val parsed = parseUtterance(utteranceId)
        if (parsed != null && parsed.first != activeSessionId) return
        _state.update {
            it.copy(
                playbackStatus = SpeechPlaybackStatus.IDLE,
                activeSpeechError = "Could not finish reading aloud. Please check your device volume and Text-to-Speech voice settings."
            )
        }
    }

    fun refreshVoiceAvailability() {
        val engine = tts ?: return
        if (!_state.value.isEngineReady) return

        val englishOk = resolveSupportedLocale(engine, SpeechLanguage.ENGLISH) != null
        val malayalamOk = resolveSupportedLocale(engine, SpeechLanguage.MALAYALAM) != null

        _state.update {
            it.copy(
                englishAvailability = if (englishOk) VoiceAvailability.AVAILABLE else VoiceAvailability.UNAVAILABLE,
                malayalamAvailability = if (malayalamOk) VoiceAvailability.AVAILABLE else VoiceAvailability.UNAVAILABLE
            )
        }
    }

    /**
     * Checks strictly whether the installed TTS engine actually supports the requested language.
     * Never silently falls back from Malayalam to English while claiming Malayalam speech.
     */
    private fun resolveSupportedLocale(engine: TextToSpeech, language: SpeechLanguage): Locale? {
        val candidates = listOf(language.primaryLocale) + language.fallbackLocales
        for (locale in candidates) {
            val availability = runCatching { engine.isLanguageAvailable(locale) }
                .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (availability >= TextToSpeech.LANG_AVAILABLE) {
                return locale
            }
        }
        return null
    }

    fun speak(text: String, language: SpeechLanguage, speed: SpeechSpeed): Boolean {
        val engine = tts
        if (engine == null || !_state.value.isEngineReady) {
            _state.update {
                it.copy(
                    activeSpeechError = "Text-to-Speech is not ready yet. Please try again in a moment."
                )
            }
            return false
        }

        val cleanedText = text.trim()
        if (cleanedText.isEmpty()) {
            return false
        }

        val supportedLocale = resolveSupportedLocale(engine, language)
        if (supportedLocale == null) {
            refreshVoiceAvailability()
            val message = when (language) {
                SpeechLanguage.MALAYALAM ->
                    "A Malayalam voice is not installed on this phone. Open Android Voice Settings to install Malayalam, or switch to English."
                SpeechLanguage.ENGLISH ->
                    "An English voice is not available on this phone. Please check Android Text-to-Speech settings."
            }
            _state.update {
                it.copy(
                    playbackStatus = SpeechPlaybackStatus.IDLE,
                    activeSpeechError = message
                )
            }
            return false
        }

        val setResult = runCatching { engine.setLanguage(supportedLocale) }
            .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (setResult == TextToSpeech.LANG_MISSING_DATA || setResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            refreshVoiceAvailability()
            _state.update {
                it.copy(
                    playbackStatus = SpeechPlaybackStatus.IDLE,
                    activeSpeechError = "${language.displayName} voice data is missing. Please install it in Android Voice Settings."
                )
            }
            return false
        }

        activeLanguage = language
        activeSpeed = speed
        engine.setSpeechRate(speed.rate)

        chunks = splitIntoSpeakableChunks(cleanedText)
        currentChunkIndex = 0
        activeSessionId = UUID.randomUUID().toString()

        _state.update {
            it.copy(
                playbackStatus = SpeechPlaybackStatus.SPEAKING,
                activeSpeechError = null,
                currentChunkIndex = 0,
                totalChunks = chunks.size
            )
        }

        return speakCurrentChunk()
    }

    fun pause() {
        if (_state.value.playbackStatus != SpeechPlaybackStatus.SPEAKING) return
        activeSessionId = UUID.randomUUID().toString() // invalidate pending callbacks
        runCatching { tts?.stop() }
        _state.update {
            it.copy(playbackStatus = SpeechPlaybackStatus.PAUSED)
        }
    }

    fun resume(speed: SpeechSpeed = activeSpeed) {
        if (_state.value.playbackStatus != SpeechPlaybackStatus.PAUSED) return
        if (chunks.isEmpty() || currentChunkIndex >= chunks.size) {
            stop()
            return
        }
        val engine = tts ?: return
        activeSpeed = speed
        engine.setSpeechRate(speed.rate)
        activeSessionId = UUID.randomUUID().toString()
        _state.update {
            it.copy(
                playbackStatus = SpeechPlaybackStatus.SPEAKING,
                activeSpeechError = null
            )
        }
        speakCurrentChunk()
    }

    fun updateSpeed(speed: SpeechSpeed) {
        activeSpeed = speed
        runCatching { tts?.setSpeechRate(speed.rate) }
        // If currently speaking, restart the current sentence immediately at the new speed
        if (_state.value.playbackStatus == SpeechPlaybackStatus.SPEAKING && chunks.isNotEmpty()) {
            activeSessionId = UUID.randomUUID().toString()
            runCatching { tts?.stop() }
            speakCurrentChunk()
        }
    }

    fun stop() {
        activeSessionId = UUID.randomUUID().toString()
        runCatching { tts?.stop() }
        currentChunkIndex = 0
        _state.update {
            it.copy(
                playbackStatus = SpeechPlaybackStatus.IDLE,
                currentChunkIndex = 0
            )
        }
    }

    fun clearError() {
        _state.update { it.copy(activeSpeechError = null) }
    }

    fun testVoice(language: SpeechLanguage, speed: SpeechSpeed) {
        val sample = when (language) {
            SpeechLanguage.ENGLISH ->
                "Hello from EasyRead. This is how your label will be read aloud."
            SpeechLanguage.MALAYALAM ->
                "ഈസിറീഡിലേക്ക് സ്വാഗതം. ഈ ശബ്ദത്തിലാണ് എഴുത്ത് വായിക്കുന്നത്."
        }
        speak(sample, language, speed)
    }

    private fun speakCurrentChunk(): Boolean {
        val engine = tts ?: return false
        if (currentChunkIndex !in chunks.indices) {
            _state.update { it.copy(playbackStatus = SpeechPlaybackStatus.IDLE) }
            return false
        }
        val utteranceId = "$activeSessionId|$currentChunkIndex"
        val result = runCatching {
            engine.speak(
                chunks[currentChunkIndex],
                TextToSpeech.QUEUE_FLUSH,
                null,
                utteranceId
            )
        }.getOrDefault(TextToSpeech.ERROR)

        if (result == TextToSpeech.ERROR) {
            _state.update {
                it.copy(
                    playbackStatus = SpeechPlaybackStatus.IDLE,
                    activeSpeechError = "Unable to play speech right now. Please try again."
                )
            }
            return false
        }
        return true
    }

    private fun parseUtterance(utteranceId: String?): Pair<String, Int>? {
        if (utteranceId == null) return null
        val parts = utteranceId.split("|")
        if (parts.size != 2) return null
        val idx = parts[1].toIntOrNull() ?: return null
        return parts[0] to idx
    }

    fun shutdown() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
    }

    companion object {
        /**
         * Breaks text into natural lines/sentences so Pause and Resume pick up cleanly
         * right where the listener stopped.
         */
        internal fun splitIntoSpeakableChunks(text: String): List<String> {
            val result = mutableListOf<String>()
            val paragraphs = text.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
            val sentenceBreak = Regex("(?<=[.!?।])\\s+")
            for (line in paragraphs) {
                val sentences = line.split(sentenceBreak).map { it.trim() }.filter { it.isNotEmpty() }
                for (sentence in sentences) {
                    if (sentence.length <= 240) {
                        result.add(sentence)
                    } else {
                        // Split very long lines by comma or length to keep pause responsive
                        var start = 0
                        while (start < sentence.length) {
                            val end = (start + 200).coerceAtMost(sentence.length)
                            val splitAt = if (end < sentence.length) {
                                val spaceIdx = sentence.lastIndexOf(' ', end)
                                if (spaceIdx > start + 40) spaceIdx else end
                            } else {
                                end
                            }
                            val part = sentence.substring(start, splitAt).trim()
                            if (part.isNotEmpty()) result.add(part)
                            start = splitAt
                        }
                    }
                }
            }
            return result
        }
    }
}
