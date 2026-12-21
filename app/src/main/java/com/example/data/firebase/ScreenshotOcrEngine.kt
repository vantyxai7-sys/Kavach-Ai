package com.example.data.firebase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.math.max

private const val OCR_TAG = "ScreenshotOcrEngine"
private const val MAX_OCR_DIMENSION_PX = 1600

/**
 * On-device ML Kit Text Recognition supporting Latin and Devanagari scripts.
 * Images are downsampled in memory, stay strictly on-device, and are never uploaded automatically.
 */
class ScreenshotOcrEngine(private val context: Context) {

    suspend fun extractText(imageUri: Uri, preferDevanagari: Boolean = false): Result<String> =
        withContext(Dispatchers.IO) {
            val latinRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            val devanagariRecognizer = TextRecognition.getClient(
                DevanagariTextRecognizerOptions.Builder().build()
            )
            var decodedBitmap: Bitmap? = null
            try {
                decodedBitmap = decodeDownsampledBitmap(imageUri)
                val inputImage = if (decodedBitmap != null) {
                    InputImage.fromBitmap(decodedBitmap, 0)
                } else {
                    InputImage.fromFilePath(context, imageUri)
                }

                val primaryRecognizer = if (preferDevanagari) devanagariRecognizer else latinRecognizer
                val secondaryRecognizer = if (preferDevanagari) latinRecognizer else devanagariRecognizer

                val primaryText = primaryRecognizer.process(inputImage).await().text.trim()
                val needsSecondary = primaryText.length < 40 ||
                    primaryText.count { it.code in 0x0900..0x097F } > 0 != preferDevanagari ||
                    hasGarbledRatio(primaryText)

                val extracted = if (!needsSecondary) {
                    primaryText
                } else {
                    val secondaryText = runCatching {
                        secondaryRecognizer.process(inputImage).await().text.trim()
                    }.getOrDefault("")
                    pickBestOcrResult(primaryText, secondaryText, preferDevanagari)
                }

                if (extracted.isBlank()) {
                    Result.failure(
                        IllegalStateException(
                            "No readable text was detected in this screenshot. Try a clearer, higher-contrast image or paste the text manually."
                        )
                    )
                } else {
                    Result.success(extracted)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: OutOfMemoryError) {
                Log.e(OCR_TAG, "Out of memory decoding screenshot", e)
                Result.failure(
                    IllegalStateException(
                        "This image is too large to process on this device. Please crop the screenshot or paste the text manually."
                    )
                )
            } catch (e: Exception) {
                Log.e(OCR_TAG, "On-device OCR failed", e)
                Result.failure(
                    IllegalStateException(
                        "On-device text recognition could not read this image (${e.localizedMessage ?: "unsupported format"}). You can still paste the message manually."
                    )
                )
            } finally {
                decodedBitmap?.recycle()
                runCatching { latinRecognizer.close() }
                runCatching { devanagariRecognizer.close() }
            }
        }

    private fun decodeDownsampledBitmap(uri: Uri): Bitmap? {
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        } ?: return null

        val srcWidth = boundsOptions.outWidth
        val srcHeight = boundsOptions.outHeight
        if (srcWidth <= 0 || srcHeight <= 0) return null

        var sampleSize = 1
        while (max(srcWidth / sampleSize, srcHeight / sampleSize) > MAX_OCR_DIMENSION_PX) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: return null

        val rotationDegrees = readExifRotationDegrees(uri)
        if (rotationDegrees == 0) return bitmap

        val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated !== bitmap) {
            bitmap.recycle()
        }
        return rotated
    }

    private fun readExifRotationDegrees(uri: Uri): Int = runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            when (ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } ?: 0
    }.getOrDefault(0)

    private fun hasGarbledRatio(text: String): Boolean {
        if (text.length < 10) return false
        val unusual = text.count { !it.isLetterOrDigit() && !it.isWhitespace() && it !in ".,:;!?-_/@#₹Rs()[]+'\"&%" }
        return unusual.toFloat() / text.length.toFloat() > 0.25f
    }

    private fun pickBestOcrResult(primary: String, secondary: String, preferDevanagari: Boolean): String {
        if (secondary.isBlank()) return primary
        if (primary.isBlank()) return secondary
        val secDevanagari = secondary.count { it.code in 0x0900..0x097F }
        val priDevanagari = primary.count { it.code in 0x0900..0x097F }
        return when {
            preferDevanagari && priDevanagari == 0 && secDevanagari > 0 -> secondary
            !preferDevanagari && secDevanagari >= 6 && priDevanagari == 0 -> secondary
            secondary.length > primary.length * 1.25 -> secondary
            else -> primary
        }
    }
}
