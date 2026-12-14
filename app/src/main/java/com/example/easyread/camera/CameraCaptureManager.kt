package com.example.easyread.camera

import android.content.Context
import android.net.Uri
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.core.content.ContextCompat
import java.io.File

/**
 * Manages temporary CameraX photo capture files inside app cache.
 * Temporary scans are cleaned up so captured images are never permanently stored.
 */
object CameraCaptureManager {

    private const val CAPTURE_DIR_NAME = "temp_scans"

    fun createTempImageFile(context: Context): File {
        val dir = File(context.cacheDir, CAPTURE_DIR_NAME).apply { mkdirs() }
        return File(dir, "label_scan_${System.currentTimeMillis()}.jpg")
    }

    fun capturePhoto(
        context: Context,
        imageCapture: ImageCapture,
        onCaptured: (Uri) -> Unit,
        onError: (String) -> Unit
    ) {
        val outputFile = try {
            createTempImageFile(context)
        } catch (e: Exception) {
            onError("Could not prepare camera storage. Please try again.")
            return
        }

        val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()
        val executor = ContextCompat.getMainExecutor(context)

        imageCapture.takePicture(
            outputOptions,
            executor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val savedUri = outputFileResults.savedUri ?: Uri.fromFile(outputFile)
                    onCaptured(savedUri)
                }

                override fun onError(exception: ImageCaptureException) {
                    outputFile.delete()
                    onError("Could not take photo. Please hold steady and try again.")
                }
            }
        )
    }

    fun deleteTempFile(uri: Uri?) {
        if (uri == null || uri.scheme != "file") return
        runCatching {
            val path = uri.path ?: return
            val file = File(path)
            if (file.exists() && file.parentFile?.name == CAPTURE_DIR_NAME) {
                file.delete()
            }
        }
    }

    fun clearAllTempScans(context: Context) {
        runCatching {
            val dir = File(context.cacheDir, CAPTURE_DIR_NAME)
            if (dir.exists()) {
                dir.listFiles()?.forEach { it.delete() }
            }
        }
    }
}
