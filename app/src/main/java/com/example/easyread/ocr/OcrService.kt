package com.example.easyread.ocr

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * On-device OCR service backed by Google ML Kit Latin Text Recognition.
 * Images are processed completely locally and never leave the device.
 */
class OcrService(private val context: Context) {

    private val recognizer: TextRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun recognizeTextFromUri(imageUri: Uri): OcrOutcome = withContext(Dispatchers.IO) {
        try {
            val inputImage = InputImage.fromFilePath(context, imageUri)
            val result = processImage(inputImage)
            val formattedText = formatRecognizedText(result)

            if (formattedText.isBlank()) {
                OcrOutcome.NoTextDetected(
                    guidanceMessage = "No clear text was found in this photo. Try brighter lighting, " +
                        "hold the camera steady, flatten curved packets, and avoid shiny glare. " +
                        "Note: on-device scanning currently reads English and Latin printed text."
                )
            } else {
                val qualityWarning = evaluateQualityHint(formattedText)
                OcrOutcome.Success(
                    recognizedText = formattedText,
                    qualityWarning = qualityWarning
                )
            }
        } catch (e: SecurityException) {
            OcrOutcome.Error(
                userMessage = "Could not open the selected image. Please choose the photo again."
            )
        } catch (e: IllegalArgumentException) {
            OcrOutcome.Error(
                userMessage = "This image could not be read. Please try a clearer photo in a standard format."
            )
        } catch (e: Exception) {
            OcrOutcome.Error(
                userMessage = "Could not read text from this photo. Please check lighting, hold steady, and try again."
            )
        }
    }

    private suspend fun processImage(inputImage: InputImage): Text =
        suspendCancellableCoroutine { continuation ->
            recognizer.process(inputImage)
                .addOnSuccessListener { visionText ->
                    if (continuation.isActive) {
                        continuation.resume(visionText)
                    }
                }
                .addOnFailureListener { exception ->
                    if (continuation.isActive) {
                        continuation.resumeWithException(exception)
                    }
                }
        }

    /**
     * Orders text blocks top-to-bottom (and left-to-right when roughly on the same row)
     * and preserves line breaks so product labels remain easy to scan visually.
     */
    private fun formatRecognizedText(visionText: Text): String {
        if (visionText.textBlocks.isEmpty()) {
            return visionText.text.trim()
        }

        val sortedBlocks = visionText.textBlocks.sortedWith(
            compareBy<Text.TextBlock>(
                { (it.boundingBox?.top ?: 0) / 36 },
                { it.boundingBox?.left ?: 0 }
            )
        )

        return sortedBlocks
            .mapNotNull { block ->
                val lines = block.lines
                    .sortedBy { it.boundingBox?.top ?: 0 }
                    .map { it.text.trim() }
                    .filter { it.isNotEmpty() }
                if (lines.isEmpty()) null else lines.joinToString(separator = "\n")
            }
            .joinToString(separator = "\n\n")
            .trim()
    }

    /**
     * Flags likely low-clarity scans (very short fragments or mostly non-alphanumeric noise)
     * without altering or inventing any recognized text.
     */
    private fun evaluateQualityHint(text: String): String? {
        val compact = text.replace("\\s+".toRegex(), "")
        if (compact.length < 4) {
            return "Only a few characters were detected. If the label has more text, try moving closer in brighter light."
        }
        val letterOrDigitCount = compact.count { it.isLetterOrDigit() }
        val ratio = letterOrDigitCount.toFloat() / compact.length.toFloat()
        if (ratio < 0.55f) {
            return "Some letters may be blurry, rotated, or affected by glare. Please check against the original label or retake the photo."
        }
        return null
    }

    fun close() {
        runCatching { recognizer.close() }
    }
}
