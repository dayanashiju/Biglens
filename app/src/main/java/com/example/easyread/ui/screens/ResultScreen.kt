package com.example.easyread.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.easyread.data.SpeechLanguage
import com.example.easyread.data.SpeechSpeed
import com.example.easyread.data.UserPreferences
import com.example.easyread.speech.SpeechPlaybackStatus
import com.example.easyread.speech.VoiceAvailability
import com.example.easyread.ui.components.AccessibleCard
import com.example.easyread.ui.components.ImportantDetailsSection
import com.example.easyread.ui.components.LargeOutlinedActionButton
import com.example.easyread.ui.components.LargePrimaryActionButton
import com.example.easyread.ui.components.NoticeSeverity
import com.example.easyread.ui.components.SafetyNoticeBanner
import com.example.easyread.ui.components.StatusPill
import com.example.easyread.utils.TextActions
import com.example.easyread.viewmodel.EasyReadUiState
import com.example.easyread.viewmodel.ScanResultState
import com.example.ui.theme.AtkinsonHyperlegibleFamily
import com.example.ui.theme.LocalEasyReadColors
import kotlinx.coroutines.launch

@Composable
fun ResultScreen(
    uiState: EasyReadUiState,
    onIncreaseFontSize: () -> Unit,
    onDecreaseFontSize: () -> Unit,
    onReadAloud: () -> Unit,
    onPauseSpeech: () -> Unit,
    onResumeSpeech: () -> Unit,
    onStopSpeech: () -> Unit,
    onSelectSpeed: (SpeechSpeed) -> Unit,
    onSelectLanguage: (SpeechLanguage) -> Unit,
    onToggleDetails: () -> Unit,
    onScanAgain: () -> Unit,
    onChooseAnotherPhoto: () -> Unit,
    onOpenSettings: () -> Unit,
    onBackHome: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val extended = LocalEasyReadColors.current

    // Always stop speech when leaving the Reading Results screen
    DisposableEffect(Unit) {
        onDispose {
            onStopSpeech()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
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
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            onStopSpeech()
                            onBackHome()
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            if (extended.isHighContrast) 2.dp else 1.5.dp,
                            extended.cardBorderColor
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("result_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_home),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onStopSpeech()
                            onOpenSettings()
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            if (extended.isHighContrast) 2.dp else 1.5.dp,
                            extended.cardBorderColor
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("result_settings_button")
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

                when (val result = uiState.scanResult) {
                    is ScanResultState.Recognized -> {
                        RecognizedResultContent(
                            uiState = uiState,
                            result = result,
                            onIncreaseFontSize = onIncreaseFontSize,
                            onDecreaseFontSize = onDecreaseFontSize,
                            onReadAloud = onReadAloud,
                            onPauseSpeech = onPauseSpeech,
                            onResumeSpeech = onResumeSpeech,
                            onStopSpeech = onStopSpeech,
                            onSelectSpeed = onSelectSpeed,
                            onSelectLanguage = onSelectLanguage,
                            onToggleDetails = onToggleDetails,
                            onCopy = {
                                val copied = TextActions.copyToClipboard(context, result.text)
                                if (copied) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            context.getString(R.string.result_copied)
                                        )
                                    }
                                }
                            },
                            onShare = { TextActions.shareText(context, result.text) },
                            onScanAgain = {
                                onStopSpeech()
                                onScanAgain()
                            },
                            onChooseAnotherPhoto = {
                                onStopSpeech()
                                onChooseAnotherPhoto()
                            }
                        )
                    }

                    is ScanResultState.Empty -> {
                        EmptyOrErrorResultCard(
                            isError = false,
                            title = stringResource(R.string.result_empty_title),
                            body = result.guidanceMessage,
                            onScanAgain = onScanAgain,
                            onChooseAnotherPhoto = onChooseAnotherPhoto
                        )
                    }

                    is ScanResultState.Error -> {
                        EmptyOrErrorResultCard(
                            isError = true,
                            title = stringResource(R.string.result_error_title),
                            body = result.errorMessage,
                            onScanAgain = onScanAgain,
                            onChooseAnotherPhoto = onChooseAnotherPhoto
                        )
                    }

                    ScanResultState.Idle,
                    ScanResultState.Processing -> {
                        EmptyOrErrorResultCard(
                            isError = false,
                            title = stringResource(R.string.result_empty_title),
                            body = stringResource(R.string.result_empty_body),
                            onScanAgain = onScanAgain,
                            onChooseAnotherPhoto = onChooseAnotherPhoto
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun RecognizedResultContent(
    uiState: EasyReadUiState,
    result: ScanResultState.Recognized,
    onIncreaseFontSize: () -> Unit,
    onDecreaseFontSize: () -> Unit,
    onReadAloud: () -> Unit,
    onPauseSpeech: () -> Unit,
    onResumeSpeech: () -> Unit,
    onStopSpeech: () -> Unit,
    onSelectSpeed: (SpeechSpeed) -> Unit,
    onSelectLanguage: (SpeechLanguage) -> Unit,
    onToggleDetails: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onScanAgain: () -> Unit,
    onChooseAnotherPhoto: () -> Unit
) {
    val context = LocalContext.current
    val extended = LocalEasyReadColors.current
    val fontSizeSp = uiState.readingFontSizeSp
    val speechState = uiState.speechState
    val selectedLang = uiState.preferences.speechLanguage
    val selectedSpeed = uiState.preferences.speechSpeed
    val langAvailability = speechState.availabilityFor(selectedLang)

    Text(
        text = stringResource(R.string.result_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground
    )

    // 1. Font Size Controls (A- / A+)
    AccessibleCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(R.string.result_text_size),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$fontSizeSp pt",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDecreaseFontSize,
                    enabled = fontSizeSp > UserPreferences.MIN_FONT_SIZE_SP,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        if (extended.isHighContrast) 2.dp else 1.5.dp,
                        MaterialTheme.colorScheme.primary
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("result_font_decrease_button")
                ) {
                    Text(
                        text = "A−",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Button(
                    onClick = onIncreaseFontSize,
                    enabled = fontSizeSp < UserPreferences.MAX_FONT_SIZE_SP,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("result_font_increase_button")
                ) {
                    Text(
                        text = "A+",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }

    // 2. Read Aloud & Speech Controls Card
    AccessibleCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (speechState.playbackStatus) {
                SpeechPlaybackStatus.IDLE -> {
                    LargePrimaryActionButton(
                        title = stringResource(R.string.result_read_aloud),
                        subtitle = "${selectedLang.displayName} • ${selectedSpeed.label} speed",
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        onClick = onReadAloud,
                        testTag = "result_read_aloud_button"
                    )
                }

                SpeechPlaybackStatus.SPEAKING -> {
                    StatusPill(
                        text = stringResource(R.string.result_status_speaking),
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        backgroundColor = extended.successBackground,
                        foregroundColor = extended.successForeground,
                        borderColor = extended.successBorder
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onPauseSpeech,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 58.dp)
                                .testTag("result_pause_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Pause,
                                contentDescription = null,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.result_pause),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Button(
                            onClick = onStopSpeech,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 58.dp)
                                .testTag("result_stop_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = null,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.result_stop),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }

                SpeechPlaybackStatus.PAUSED -> {
                    StatusPill(
                        text = stringResource(R.string.result_status_paused),
                        icon = Icons.Filled.Pause,
                        backgroundColor = extended.warningBackground,
                        foregroundColor = extended.warningForeground,
                        borderColor = extended.warningBorder
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onResumeSpeech,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 58.dp)
                                .testTag("result_resume_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.result_resume),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Button(
                            onClick = onStopSpeech,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 58.dp)
                                .testTag("result_stop_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = null,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.result_stop),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }

            // Quick Speech Speed Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpeechSpeed.entries.forEach { speed ->
                    val selected = speed == selectedSpeed
                    if (selected) {
                        FilledTonalButton(
                            onClick = { onSelectSpeed(speed) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("result_speed_${speed.code}")
                        ) {
                            Text(
                                text = speed.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onSelectSpeed(speed) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, extended.cardBorderColor),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("result_speed_${speed.code}")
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

            // Honest Speech Voice Unavailable / Error Panel
            val warningMessage = speechState.activeSpeechError
                ?: speechState.engineError
                ?: if (langAvailability == VoiceAvailability.UNAVAILABLE) {
                    if (selectedLang == SpeechLanguage.MALAYALAM) {
                        stringResource(R.string.tts_malayalam_missing_help)
                    } else {
                        stringResource(R.string.tts_english_missing_help)
                    }
                } else {
                    null
                }

            if (warningMessage != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extended.warningBackground,
                    border = BorderStroke(1.5.dp, extended.warningBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = extended.warningForeground,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = warningMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = extended.warningForeground
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { TextActions.openTtsSettings(context) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("result_open_tts_settings")
                            ) {
                                Text(
                                    text = stringResource(R.string.tts_open_voice_settings),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            if (selectedLang == SpeechLanguage.MALAYALAM) {
                                Button(
                                    onClick = { onSelectLanguage(SpeechLanguage.ENGLISH) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("result_switch_english_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.tts_switch_to_english),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 3. Medicine Label Warning (if medicine keywords detected)
    if (result.productDetails.looksLikeMedicine) {
        SafetyNoticeBanner(
            title = stringResource(R.string.result_medicine_warning_title),
            body = stringResource(R.string.result_medicine_warning_body),
            severity = NoticeSeverity.MEDICINE
        )
    }

    // 4. Optional Scan Quality Hint
    if (!result.qualityWarning.isNullOrBlank()) {
        SafetyNoticeBanner(
            title = "Photo Clarity Note",
            body = result.qualityWarning,
            severity = NoticeSeverity.WARNING
        )
    }

    // 5. Large High-Contrast Recognized Text Card
    AccessibleCard(modifier = Modifier.testTag("result_recognized_text_card")) {
        SelectionContainer {
            Text(
                text = result.text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = AtkinsonHyperlegibleFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.45f).sp,
                    letterSpacing = 0.3.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
                    .testTag("result_recognized_text")
            )
        }
    }

    // 6. Copy & Share Actions
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onCopy,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                if (extended.isHighContrast) 2.dp else 1.5.dp,
                MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 56.dp)
                .testTag("result_copy_button")
        ) {
            Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.result_copy),
                style = MaterialTheme.typography.labelLarge
            )
        }

        OutlinedButton(
            onClick = onShare,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                if (extended.isHighContrast) 2.dp else 1.5.dp,
                MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 56.dp)
                .testTag("result_share_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.result_share),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }

    // 7. Optional Product Information Helper ("Important Details")
    ImportantDetailsSection(
        summary = result.productDetails,
        expanded = uiState.detailsExpanded,
        onToggleExpanded = onToggleDetails
    )

    // 8. Scan Again / Choose Another Photo Actions
    LargePrimaryActionButton(
        title = stringResource(R.string.result_scan_again),
        icon = Icons.Filled.CameraAlt,
        onClick = onScanAgain,
        testTag = "result_scan_again_button"
    )

    LargeOutlinedActionButton(
        title = stringResource(R.string.result_choose_another),
        icon = Icons.Filled.PhotoLibrary,
        onClick = onChooseAnotherPhoto,
        testTag = "result_choose_another_button"
    )

    // 9. OCR Verification Reminder
    SafetyNoticeBanner(
        title = stringResource(R.string.result_ocr_warning_title),
        body = stringResource(R.string.result_ocr_warning_body),
        severity = NoticeSeverity.INFO
    )
}

@Composable
private fun EmptyOrErrorResultCard(
    isError: Boolean,
    title: String,
    body: String,
    onScanAgain: () -> Unit,
    onChooseAnotherPhoto: () -> Unit
) {
    AccessibleCard(modifier = Modifier.testTag("result_empty_state_card")) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = if (isError) Icons.Filled.ErrorOutline else Icons.Filled.FindInPage,
                contentDescription = null,
                tint = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(58.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    LargePrimaryActionButton(
        title = stringResource(R.string.result_scan_again),
        icon = Icons.Filled.CameraAlt,
        onClick = onScanAgain,
        testTag = "empty_scan_again_button"
    )

    LargeOutlinedActionButton(
        title = stringResource(R.string.result_choose_another),
        icon = Icons.Filled.PhotoLibrary,
        onClick = onChooseAnotherPhoto,
        testTag = "empty_choose_another_button"
    )
}
