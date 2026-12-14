package com.example.easyread.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.easyread.camera.CameraCaptureManager
import com.example.easyread.data.PreferencesRepository
import com.example.easyread.data.SpeechLanguage
import com.example.easyread.data.SpeechSpeed
import com.example.easyread.data.UserPreferences
import com.example.easyread.ocr.OcrOutcome
import com.example.easyread.ocr.OcrService
import com.example.easyread.speech.SpeechController
import com.example.easyread.speech.SpeechPlaybackStatus
import com.example.easyread.utils.ProductDetailExtractor
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EasyReadViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = PreferencesRepository(application)
    private val ocrService = OcrService(application)
    private val speechController = SpeechController(application)

    private val _uiState = MutableStateFlow(EasyReadUiState())
    val uiState: StateFlow<EasyReadUiState> = _uiState.asStateFlow()

    private var ocrJob: Job? = null
    private var hasSyncedInitialFontSize = false

    init {
        // Clear any leftover temp capture files from prior sessions
        CameraCaptureManager.clearAllTempScans(application)

        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                _uiState.update { current ->
                    val syncedFontSize = if (!hasSyncedInitialFontSize) {
                        hasSyncedInitialFontSize = true
                        prefs.defaultFontSizeSp
                    } else {
                        current.readingFontSizeSp
                    }
                    current.copy(
                        preferences = prefs,
                        readingFontSizeSp = syncedFontSize
                    )
                }
            }
        }

        viewModelScope.launch {
            speechController.state.collect { speechState ->
                _uiState.update { it.copy(speechState = speechState) }
            }
        }
    }

    fun refreshVoices() {
        speechController.refreshVoiceAvailability()
    }

    fun onPhotoCaptured(uri: Uri) {
        // Delete any previously unsubmitted temp capture
        val previous = _uiState.value.pendingCapturedUri
        if (previous != null && previous != uri) {
            CameraCaptureManager.deleteTempFile(previous)
        }
        _uiState.update {
            it.copy(
                pendingCapturedUri = uri,
                cameraErrorMessage = null
            )
        }
    }

    fun onRetakePhoto() {
        val currentUri = _uiState.value.pendingCapturedUri
        CameraCaptureManager.deleteTempFile(currentUri)
        _uiState.update {
            it.copy(
                pendingCapturedUri = null,
                cameraErrorMessage = null
            )
        }
    }

    fun onCameraError(message: String) {
        _uiState.update { it.copy(cameraErrorMessage = message) }
    }

    fun clearCameraError() {
        _uiState.update { it.copy(cameraErrorMessage = null) }
    }

    fun processImageUri(uri: Uri, deleteTempAfterProcessing: Boolean) {
        stopSpeech()
        ocrJob?.cancel()

        val defaultSize = _uiState.value.preferences.defaultFontSizeSp
        _uiState.update {
            it.copy(
                scanResult = ScanResultState.Processing,
                readingFontSizeSp = defaultSize,
                pendingCapturedUri = null,
                cameraErrorMessage = null
            )
        }

        ocrJob = viewModelScope.launch {
            val outcome = ocrService.recognizeTextFromUri(uri)
            if (deleteTempAfterProcessing) {
                CameraCaptureManager.deleteTempFile(uri)
            }

            val nextState = when (outcome) {
                is OcrOutcome.Success -> {
                    val details = ProductDetailExtractor.extract(outcome.recognizedText)
                    ScanResultState.Recognized(
                        text = outcome.recognizedText,
                        qualityWarning = outcome.qualityWarning,
                        productDetails = details
                    )
                }
                is OcrOutcome.NoTextDetected -> {
                    ScanResultState.Empty(guidanceMessage = outcome.guidanceMessage)
                }
                is OcrOutcome.Error -> {
                    ScanResultState.Error(errorMessage = outcome.userMessage)
                }
            }

            _uiState.update {
                it.copy(
                    scanResult = nextState,
                    detailsExpanded = true
                )
            }
        }
    }

    fun cancelProcessing() {
        ocrJob?.cancel()
        ocrJob = null
        _uiState.update { it.copy(scanResult = ScanResultState.Idle) }
    }

    fun increaseReadingFontSize() {
        _uiState.update { state ->
            val next = (state.readingFontSizeSp + UserPreferences.FONT_SIZE_STEP_SP)
                .coerceAtMost(UserPreferences.MAX_FONT_SIZE_SP)
            state.copy(readingFontSizeSp = next)
        }
    }

    fun decreaseReadingFontSize() {
        _uiState.update { state ->
            val next = (state.readingFontSizeSp - UserPreferences.FONT_SIZE_STEP_SP)
                .coerceAtLeast(UserPreferences.MIN_FONT_SIZE_SP)
            state.copy(readingFontSizeSp = next)
        }
    }

    fun toggleDetailsExpanded() {
        _uiState.update { it.copy(detailsExpanded = !it.detailsExpanded) }
    }

    fun startReadAloud() {
        val result = _uiState.value.scanResult
        if (result !is ScanResultState.Recognized) return
        val prefs = _uiState.value.preferences
        speechController.speak(
            text = result.text,
            language = prefs.speechLanguage,
            speed = prefs.speechSpeed
        )
    }

    fun pauseSpeech() {
        speechController.pause()
    }

    fun resumeSpeech() {
        speechController.resume(_uiState.value.preferences.speechSpeed)
    }

    fun stopSpeech() {
        speechController.stop()
    }

    fun clearSpeechError() {
        speechController.clearError()
    }

    fun setSpeechLanguage(language: SpeechLanguage) {
        stopSpeech()
        speechController.clearError()
        speechController.refreshVoiceAvailability()
        viewModelScope.launch {
            preferencesRepository.setSpeechLanguage(language)
        }
    }

    fun setSpeechSpeed(speed: SpeechSpeed) {
        speechController.updateSpeed(speed)
        viewModelScope.launch {
            preferencesRepository.setSpeechSpeed(speed)
        }
    }

    fun testVoice() {
        val prefs = _uiState.value.preferences
        if (_uiState.value.speechState.playbackStatus != SpeechPlaybackStatus.IDLE) {
            speechController.stop()
        }
        speechController.testVoice(prefs.speechLanguage, prefs.speechSpeed)
    }

    fun setDefaultFontSizeSp(sizeSp: Int) {
        val clamped = sizeSp.coerceIn(
            UserPreferences.MIN_FONT_SIZE_SP,
            UserPreferences.MAX_FONT_SIZE_SP
        )
        _uiState.update { it.copy(readingFontSizeSp = clamped) }
        viewModelScope.launch {
            preferencesRepository.setDefaultFontSizeSp(clamped)
        }
    }

    fun setHighContrastEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setHighContrastEnabled(enabled)
        }
    }

    override fun onCleared() {
        super.onCleared()
        ocrJob?.cancel()
        speechController.shutdown()
        ocrService.close()
        CameraCaptureManager.clearAllTempScans(getApplication())
    }
}
