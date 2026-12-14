package com.example.easyread.speech

import com.example.easyread.data.SpeechLanguage

enum class SpeechPlaybackStatus {
    IDLE,
    SPEAKING,
    PAUSED
}

enum class VoiceAvailability {
    CHECKING,
    AVAILABLE,
    UNAVAILABLE
}

data class SpeechState(
    val isEngineReady: Boolean = false,
    val engineError: String? = null,
    val playbackStatus: SpeechPlaybackStatus = SpeechPlaybackStatus.IDLE,
    val englishAvailability: VoiceAvailability = VoiceAvailability.CHECKING,
    val malayalamAvailability: VoiceAvailability = VoiceAvailability.CHECKING,
    val activeSpeechError: String? = null,
    val currentChunkIndex: Int = 0,
    val totalChunks: Int = 0
) {
    fun availabilityFor(language: SpeechLanguage): VoiceAvailability = when (language) {
        SpeechLanguage.ENGLISH -> englishAvailability
        SpeechLanguage.MALAYALAM -> malayalamAvailability
    }
}
