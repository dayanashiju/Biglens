package com.example.easyread.ocr

sealed interface OcrOutcome {
    data class Success(
        val recognizedText: String,
        val qualityWarning: String? = null
    ) : OcrOutcome

    data class NoTextDetected(
        val guidanceMessage: String
    ) : OcrOutcome

    data class Error(
        val userMessage: String
    ) : OcrOutcome
}
