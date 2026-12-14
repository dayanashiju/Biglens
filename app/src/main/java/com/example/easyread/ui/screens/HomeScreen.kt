package com.example.easyread.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.easyread.data.SpeechLanguage
import com.example.easyread.speech.VoiceAvailability
import com.example.easyread.ui.components.AccessibleCard
import com.example.easyread.ui.components.LargeOutlinedActionButton
import com.example.easyread.ui.components.LargePrimaryActionButton
import com.example.easyread.ui.components.StatusPill
import com.example.easyread.utils.TextActions
import com.example.easyread.viewmodel.EasyReadUiState
import com.example.ui.theme.LocalEasyReadColors

@Composable
fun HomeScreen(
    uiState: EasyReadUiState,
    onScanTextClick: () -> Unit,
    onChoosePhotoClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onSelectLanguage: (SpeechLanguage) -> Unit
) {
    val context = LocalContext.current
    val extended = LocalEasyReadColors.current
    val selectedLanguage = uiState.preferences.speechLanguage
    val selectedAvailability = uiState.speechState.availabilityFor(selectedLanguage)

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
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header: Branding + Settings button with explicit text label
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_easyread_icon_art_1796830172071),
                            contentDescription = stringResource(R.string.app_name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.app_subtitle),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenSettingsClick,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            if (extended.isHighContrast) 2.dp else 1.5.dp,
                            extended.cardBorderColor
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_settings),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // Primary Actions Card
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    LargePrimaryActionButton(
                        title = stringResource(R.string.home_scan_text),
                        subtitle = stringResource(R.string.home_scan_text_subtitle),
                        icon = Icons.Filled.CameraAlt,
                        onClick = onScanTextClick,
                        testTag = "home_scan_text_button"
                    )

                    LargeOutlinedActionButton(
                        title = stringResource(R.string.home_choose_photo),
                        subtitle = stringResource(R.string.home_choose_photo_subtitle),
                        icon = Icons.Filled.PhotoLibrary,
                        onClick = onChoosePhotoClick,
                        testTag = "home_choose_photo_button"
                    )
                }

                // Speech Language Control Card
                AccessibleCard(modifier = Modifier.testTag("home_language_card")) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Text(
                                    text = stringResource(R.string.home_language_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            when (selectedAvailability) {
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SpeechLanguage.entries.forEach { language ->
                                val isSelected = language == selectedLanguage
                                if (isSelected) {
                                    FilledTonalButton(
                                        onClick = { onSelectLanguage(language) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 52.dp)
                                            .testTag("home_lang_${language.code}")
                                    ) {
                                        Text(
                                            text = language.displayName,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onSelectLanguage(language) },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            if (extended.isHighContrast) 2.dp else 1.5.dp,
                                            extended.cardBorderColor
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 52.dp)
                                            .testTag("home_lang_${language.code}")
                                    ) {
                                        Text(
                                            text = language.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        if (selectedAvailability == VoiceAvailability.UNAVAILABLE) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = extended.warningBackground,
                                border = BorderStroke(1.5.dp, extended.warningBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (selectedLanguage == SpeechLanguage.MALAYALAM) {
                                            stringResource(R.string.tts_malayalam_missing_help)
                                        } else {
                                            stringResource(R.string.tts_english_missing_help)
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = extended.warningForeground
                                    )
                                    TextButton(
                                        onClick = { TextActions.openTtsSettings(context) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("home_open_tts_settings")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.tts_open_voice_settings),
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Helpful Instructions Card
                AccessibleCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(
                        alpha = if (extended.isHighContrast) 1f else 0.55f
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = stringResource(R.string.home_tips_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = stringResource(R.string.home_tips_body),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Privacy Reassurance Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.home_privacy_badge),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
