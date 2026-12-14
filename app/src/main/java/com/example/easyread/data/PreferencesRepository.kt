package com.example.easyread.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.easyReadDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "easyread_accessibility_prefs"
)

/**
 * Stores only accessibility preferences locally on the device.
 * Never persists captured photos or recognized label text.
 */
class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SPEECH_LANGUAGE = stringPreferencesKey("speech_language")
        val SPEECH_SPEED = stringPreferencesKey("speech_speed")
        val DEFAULT_FONT_SIZE_SP = intPreferencesKey("default_font_size_sp")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast_enabled")
    }

    val preferencesFlow: Flow<UserPreferences> = context.easyReadDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                speechLanguage = SpeechLanguage.fromCode(prefs[Keys.SPEECH_LANGUAGE]),
                speechSpeed = SpeechSpeed.fromCode(prefs[Keys.SPEECH_SPEED]),
                defaultFontSizeSp = (prefs[Keys.DEFAULT_FONT_SIZE_SP]
                    ?: UserPreferences.DEFAULT_FONT_SIZE_SP)
                    .coerceIn(UserPreferences.MIN_FONT_SIZE_SP, UserPreferences.MAX_FONT_SIZE_SP),
                highContrastEnabled = prefs[Keys.HIGH_CONTRAST] ?: false
            )
        }

    suspend fun setSpeechLanguage(language: SpeechLanguage) {
        context.easyReadDataStore.edit { it[Keys.SPEECH_LANGUAGE] = language.code }
    }

    suspend fun setSpeechSpeed(speed: SpeechSpeed) {
        context.easyReadDataStore.edit { it[Keys.SPEECH_SPEED] = speed.code }
    }

    suspend fun setDefaultFontSizeSp(sizeSp: Int) {
        val clamped = sizeSp.coerceIn(
            UserPreferences.MIN_FONT_SIZE_SP,
            UserPreferences.MAX_FONT_SIZE_SP
        )
        context.easyReadDataStore.edit { it[Keys.DEFAULT_FONT_SIZE_SP] = clamped }
    }

    suspend fun setHighContrastEnabled(enabled: Boolean) {
        context.easyReadDataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }
}
