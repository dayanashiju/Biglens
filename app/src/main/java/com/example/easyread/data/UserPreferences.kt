package com.example.easyread.data

import java.util.Locale

enum class SpeechLanguage(
    val code: String,
    val displayName: String,
    val primaryLocale: Locale,
    val fallbackLocales: List<Locale>
) {
    ENGLISH(
        code = "en",
        displayName = "English",
        primaryLocale = Locale.US,
        fallbackLocales = listOf(Locale("en", "IN"), Locale.UK, Locale.ENGLISH)
    ),
    MALAYALAM(
        code = "ml",
        displayName = "Malayalam",
        primaryLocale = Locale("ml", "IN"),
        fallbackLocales = listOf(Locale("ml"))
    );

    companion object {
        fun fromCode(code: String?): SpeechLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class SpeechSpeed(
    val code: String,
    val label: String,
    val rate: Float
) {
    SLOW("slow", "Slow", 0.72f),
    NORMAL("normal", "Normal", 0.96f),
    FAST("fast", "Fast", 1.24f);

    companion object {
        fun fromCode(code: String?): SpeechSpeed =
            entries.firstOrNull { it.code == code } ?: NORMAL
    }
}

data class UserPreferences(
    val speechLanguage: SpeechLanguage = SpeechLanguage.ENGLISH,
    val speechSpeed: SpeechSpeed = SpeechSpeed.NORMAL,
    val defaultFontSizeSp: Int = DEFAULT_FONT_SIZE_SP,
    val highContrastEnabled: Boolean = false
) {
    companion object {
        const val MIN_FONT_SIZE_SP = 18
        const val MAX_FONT_SIZE_SP = 56
        const val DEFAULT_FONT_SIZE_SP = 28
        const val FONT_SIZE_STEP_SP = 4
    }
}
