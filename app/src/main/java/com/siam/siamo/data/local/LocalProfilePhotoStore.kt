package com.siam.siamo.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.siam.siamo.data.repository.LocalStorageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure-Kotlin validation and downsampling rules for user-selected profile photos.
 * Shared between [LocalProfilePhotoStore] and unit tests.
 */
object ProfilePhotoValidator {
    /** Maximum allowed raw input file size (10 MB). */
    const val MAX_FILE_SIZE_BYTES: Long = 10L * 1024L * 1024L

    /** Maximum output width or height in pixels after downsampling. */
    const val MAX_DIMENSION_PX: Int = 1024

    /** JPEG re-encoding quality used when writing EXIF-stripped output. */
    const val JPEG_QUALITY: Int = 88

    val ALLOWED_MIME_TYPES: Set<String> = setOf(
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/webp"
    )

    fun isAllowedMimeType(mimeType: String?): Boolean {
        val normalized = mimeType?.trim()?.lowercase() ?: return false
        return normalized in ALLOWED_MIME_TYPES
    }

    fun isValidImageSize(sizeBytes: Long): Boolean =
        sizeBytes in 1L..MAX_FILE_SIZE_BYTES

    fun hasValidDimensions(width: Int, height: Int): Boolean =
        width > 0 && height > 0

    fun calculateInSampleSize(
        width: Int,
        height: Int,
        maxDimension: Int = MAX_DIMENSION_PX
    ): Int {
        if (width <= 0 || height <= 0 || maxDimension <= 0) return 1
        var inSampleSize = 1
        val largest = max(width, height)
        while ((largest / inSampleSize) > maxDimension * 2) {
            inSampleSize *= 2
        }
        return inSampleSize
    }

    /**
     * Reads strictly up to [maxBytes] from [input]. Throws [IllegalArgumentException]
     * if the stream is empty or exceeds [maxBytes], avoiding unbounded memory allocation.
     */
    fun readBoundedBytes(
        input: InputStream,
        maxBytes: Long = MAX_FILE_SIZE_BYTES
    ): ByteArray {
        val buffer = ByteArray(8192)
        val out = ByteArrayOutputStream()
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            total += read
            if (total > maxBytes) {
                throw IllegalArgumentException("Selected image exceeds maximum allowed size.")
            }
            out.write(buffer, 0, read)
        }
        if (total == 0L) {
            throw IllegalArgumentException("Selected image is empty.")
        }
        return out.toByteArray()
    }
}

/**
 * Persists a validated, downsampled, EXIF-stripped profile photo safely inside
 * app-internal storage (`filesDir/media/profile_photo.jpg`).
 */
class LocalProfilePhotoStore(context: Context) {

    private val appContext = context.applicationContext

    suspend fun saveFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val declaredMime = appContext.contentResolver.getType(uri)
            if (declaredMime != null && !ProfilePhotoValidator.isAllowedMimeType(declaredMime)) {
                return@withContext Result.failure(
                    IllegalArgumentException("Unsupported image MIME type: $declaredMime")
                )
            }

            val rawBytes = appContext.contentResolver.openInputStream(uri)?.use { input ->
                ProfilePhotoValidator.readBoundedBytes(input)
            } ?: return@withContext Result.failure(
                IllegalStateException("Unable to read selected image")
            )

            // Pass 1: inspect actual encoded image format & dimensions without allocating pixels
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            if (!ProfilePhotoValidator.isAllowedMimeType(bounds.outMimeType) ||
                !ProfilePhotoValidator.hasValidDimensions(bounds.outWidth, bounds.outHeight)
            ) {
                return@withContext Result.failure(
                    IllegalArgumentException("Selected file is not a valid supported image")
                )
            }

            // Pass 2: safely decode downsampled bitmap
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = ProfilePhotoValidator.calculateInSampleSize(
                    width = bounds.outWidth,
                    height = bounds.outHeight
                )
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOptions)
                ?: return@withContext Result.failure(
                    IllegalArgumentException("Unable to decode selected image")
                )

            var scaled: Bitmap? = null
            try {
                val maxSide = max(decoded.width, decoded.height)
                val finalBitmap = if (maxSide > ProfilePhotoValidator.MAX_DIMENSION_PX) {
                    val ratio = ProfilePhotoValidator.MAX_DIMENSION_PX.toFloat() / maxSide.toFloat()
                    val targetW = (decoded.width * ratio).roundToInt().coerceAtLeast(1)
                    val targetH = (decoded.height * ratio).roundToInt().coerceAtLeast(1)
                    Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                        scaled = it
                    }
                } else {
                    decoded
                }

                val mediaDir = File(appContext.filesDir, LocalStorageRepository.MEDIA_DIR_NAME)
                if (!mediaDir.exists()) mediaDir.mkdirs()
                val target = File(mediaDir, PHOTO_FILE_NAME)
                val tempTarget = File(mediaDir, "$PHOTO_FILE_NAME.tmp")

                // Re-encoding strictly pixel data into JPEG strips all EXIF metadata
                tempTarget.outputStream().use { output ->
                    val compressed = finalBitmap.compress(
                        Bitmap.CompressFormat.JPEG,
                        ProfilePhotoValidator.JPEG_QUALITY,
                        output
                    )
                    if (!compressed) {
                        tempTarget.delete()
                        return@withContext Result.failure(
                            IllegalStateException("Failed to encode sanitized profile photo")
                        )
                    }
                }

                if (target.exists() && !target.delete()) {
                    tempTarget.delete()
                    return@withContext Result.failure(
                        IllegalStateException("Failed to replace existing profile photo")
                    )
                }
                if (!tempTarget.renameTo(target)) {
                    tempTarget.delete()
                    return@withContext Result.failure(
                        IllegalStateException("Failed to finalize profile photo")
                    )
                }
                Result.success(target.absolutePath)
            } finally {
                if (scaled != null && scaled !== decoded && !scaled!!.isRecycled) {
                    scaled!!.recycle()
                }
                if (!decoded.isRecycled) {
                    decoded.recycle()
                }
            }
        } catch (oom: OutOfMemoryError) {
            Result.failure(IllegalStateException("Selected image is too large to process", oom))
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun deletePhoto(): Unit = withContext(Dispatchers.IO) {
        val target = File(
            File(appContext.filesDir, LocalStorageRepository.MEDIA_DIR_NAME),
            PHOTO_FILE_NAME
        )
        if (target.exists()) target.delete()
    }

    companion object {
        private const val PHOTO_FILE_NAME = "profile_photo.jpg"
    }
}
