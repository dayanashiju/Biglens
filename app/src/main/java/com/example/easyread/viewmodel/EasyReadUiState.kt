package com.example.easyread.viewmodel

import android.net.Uri
import com.example.easyread.data.UserPreferences
import com.example.easyread.speech.SpeechState
import com.example.easyread.utils.ProductDetailsSummary

sealed interface ScanResultState {
    data object Idle : ScanResultState
    data object Processing : ScanResultState
    data class Recognized(
        val text: String,
        val qualityWarning: String?,
        val productDetails: ProductDetailsSummary
    ) : ScanResultState

    data class Empty(
        val guidanceMessage: String
    ) : ScanResultState

    data class Error(
        val errorMessage: String
    ) : ScanResultState
}

data class EasyReadUiState(
    val preferences: UserPreferences = UserPreferences(),
    val speechState: SpeechState = SpeechState(),
    val scanResult: ScanResultState = ScanResultState.Idle,
    val readingFontSizeSp: Int = UserPreferences.DEFAULT_FONT_SIZE_SP,
    val pendingCapturedUri: Uri? = null,
    val cameraErrorMessage: String? = null,
    val detailsExpanded: Boolean = true
)
