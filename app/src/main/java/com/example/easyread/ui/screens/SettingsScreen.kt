package com.example.easyread.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.easyread.data.SpeechLanguage
import com.example.easyread.data.SpeechSpeed
import com.example.easyread.data.UserPreferences
import com.example.easyread.speech.SpeechPlaybackStatus
import com.example.easyread.speech.VoiceAvailability
import com.example.easyread.ui.components.AccessibleCard
import com.example.easyread.ui.components.StatusPill
import com.example.easyread.utils.TextActions
import com.example.easyread.viewmodel.EasyReadUiState
import com.example.ui.theme.AtkinsonHyperlegibleFamily
import com.example.ui.theme.LocalEasyReadColors

@Composable
fun SettingsScreen(
    uiState: EasyReadUiState,
    onSelectLanguage: (SpeechLanguage) -> Unit,
    onSelectSpeed: (SpeechSpeed) -> Unit,
    onTestVoice: () -> Unit,
    onStopVoice: () -> Unit,
    onChangeDefaultFontSize: (Int) -> Unit,
    onToggleHighContrast: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val extended = LocalEasyReadColors.current
    val prefs = uiState.preferences
    val speechState = uiState.speechState

    DisposableEffect(Unit) {
        onDispose {
            onStopVoice()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onStopVoice()
                            onBack()
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            if (extended.isHighContrast) 2.dp else 1.5.dp,
                            extended.cardBorderColor
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_back),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // 1. Speech Language Section
                AccessibleCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            icon = Icons.Filled.RecordVoiceOver,
                            title = stringResource(R.string.settings_language_section)
                        )

                        SpeechLanguage.entries.forEach { language ->
                            val isSelected = prefs.speechLanguage == language
                            val availability = speechState.availabilityFor(language)

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (isSelected || extended.isHighContrast) 2.dp else 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        extended.cardBorderColor
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(role = Role.RadioButton) {
                                        onSelectLanguage(language)
                                    }
                                    .testTag("settings_lang_${language.code}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = null
                                        )
                                        Text(
                                            text = language.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    when (availability) {
                                        VoiceAvailability.AVAILABLE -> StatusPill(
                                            text = stringResource(R.string.tts_voice_ready),
                                            icon = Icons.Filled.CheckCircle,
                                            backgroundColor = extended.successBackground,
                                            foregroundColor = extended.successForeground,
                                            borderColor = extended.successBorder
                                        )
                                        VoiceAvailability.UNAVAILABLE -> StatusPill(
                                            text = stringResource(R.string.tts_voice_unavailable),
                                            icon = Icons.Filled.Warning,
                                            backgroundColor = extended.warningBackground,
                                            foregroundColor = extended.warningForeground,
                                            borderColor = extended.warningBorder
                                        )
                                        VoiceAvailability.CHECKING -> StatusPill(
                                            text = stringResource(R.string.tts_voice_checking),
                                            icon = Icons.Filled.RecordVoiceOver,
                                            backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                                            foregroundColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            borderColor = extended.cardBorderColor
                                        )
                                    }
                                }
                            }
                        }

                        if (speechState.malayalamAvailability == VoiceAvailability.UNAVAILABLE ||
                            speechState.englishAvailability == VoiceAvailability.UNAVAILABLE
                        ) {
                            OutlinedButton(
                                onClick = { TextActions.openTtsSettings(context) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("settings_open_tts_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.tts_open_voice_settings),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.settings_language_note),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 2. Reading Speed Section
                AccessibleCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SectionHeader(
                            icon = Icons.Filled.Speed,
                            title = stringResource(R.string.settings_speed_section)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SpeechSpeed.entries.forEach { speed ->
                                val selected = prefs.speechSpeed == speed
                                if (selected) {
                                    Button(
                                        onClick = { onSelectSpeed(speed) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 52.dp)
                                            .testTag("settings_speed_${speed.code}")
                                    ) {
                                        Text(
                                            text = speed.label,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onSelectSpeed(speed) },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            if (extended.isHighContrast) 2.dp else 1.5.dp,
                                            extended.cardBorderColor
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 52.dp)
                                            .testTag("settings_speed_${speed.code}")
                                    ) {
                                        Text(
                                            text = speed.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        val isSpeaking = speechState.playbackStatus != SpeechPlaybackStatus.IDLE
                        OutlinedButton(
                            onClick = if (isSpeaking) onStopVoice else onTestVoice,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                if (extended.isHighContrast) 2.dp else 1.5.dp,
                                MaterialTheme.colorScheme.primary
                            ),
                            colors = if (isSpeaking) {
                                ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            } else {
                                ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("settings_test_voice_button")
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) {
                                    Icons.Filled.Stop
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                },
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isSpeaking) {
                                    stringResource(R.string.result_stop)
                                } else {
                                    stringResource(R.string.settings_test_voice)
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        if (!speechState.activeSpeechError.isNullOrBlank()) {
                            Text(
                                text = speechState.activeSpeechError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                // 3. Default Text Size Section
                AccessibleCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SectionHeader(
                            icon = Icons.Filled.FormatSize,
                            title = stringResource(R.string.settings_text_size_section)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onChangeDefaultFontSize(
                                        prefs.defaultFontSizeSp - UserPreferences.FONT_SIZE_STEP_SP
                                    )
                                },
                                enabled = prefs.defaultFontSizeSp > UserPreferences.MIN_FONT_SIZE_SP,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .heightIn(min = 52.dp)
                                    .testTag("settings_font_decrease")
                            ) {
                                Text(
                                    text = "A−",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            Text(
                                text = "${prefs.defaultFontSizeSp} pt",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Button(
                                onClick = {
                                    onChangeDefaultFontSize(
                                        prefs.defaultFontSizeSp + UserPreferences.FONT_SIZE_STEP_SP
                                    )
                                },
                                enabled = prefs.defaultFontSizeSp < UserPreferences.MAX_FONT_SIZE_SP,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .heightIn(min = 52.dp)
                                    .testTag("settings_font_increase")
                            ) {
                                Text(
                                    text = "A+",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(extended.cardBorderWidth, extended.cardBorderColor)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_text_preview),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = AtkinsonHyperlegibleFamily,
                                    fontSize = prefs.defaultFontSizeSp.sp,
                                    lineHeight = (prefs.defaultFontSizeSp * 1.4f).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            )
                        }
                    }
                }

                // 4. High-Contrast Mode Section
                AccessibleCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Switch) {
                                onToggleHighContrast(!prefs.highContrastEnabled)
                            }
                            .padding(18.dp)
                            .testTag("settings_high_contrast_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Contrast,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(26.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = stringResource(R.string.settings_high_contrast_label),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.settings_high_contrast_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = prefs.highContrastEnabled,
                            onCheckedChange = onToggleHighContrast,
                            modifier = Modifier.testTag("settings_high_contrast_switch")
                        )
                    }
                }

                // 5. Privacy & Safety Explanation
                AccessibleCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeader(
                            icon = Icons.Filled.PrivacyTip,
                            title = stringResource(R.string.settings_privacy_section)
                        )
                        Text(
                            text = stringResource(R.string.settings_privacy_body),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(26.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
