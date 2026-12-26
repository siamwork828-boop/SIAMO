package com.siam.siamo.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream

class ProfilePhotoValidatorTest {

    @Test
    fun allowsOnlySupportedImageMimeTypes() {
        assertTrue(ProfilePhotoValidator.isAllowedMimeType("image/jpeg"))
        assertTrue(ProfilePhotoValidator.isAllowedMimeType("image/png"))
        assertTrue(ProfilePhotoValidator.isAllowedMimeType("IMAGE/WEBP"))

        assertFalse(ProfilePhotoValidator.isAllowedMimeType("image/svg+xml"))
        assertFalse(ProfilePhotoValidator.isAllowedMimeType("application/pdf"))
        assertFalse(ProfilePhotoValidator.isAllowedMimeType("text/plain"))
        assertFalse(ProfilePhotoValidator.isAllowedMimeType(null))
        assertFalse(ProfilePhotoValidator.isAllowedMimeType(""))
    }

    @Test
    fun enforcesFileSizeLimits() {
        assertTrue(ProfilePhotoValidator.isValidImageSize(1L))
        assertTrue(ProfilePhotoValidator.isValidImageSize(ProfilePhotoValidator.MAX_FILE_SIZE_BYTES))

        assertFalse(ProfilePhotoValidator.isValidImageSize(0L))
        assertFalse(ProfilePhotoValidator.isValidImageSize(-10L))
        assertFalse(ProfilePhotoValidator.isValidImageSize(ProfilePhotoValidator.MAX_FILE_SIZE_BYTES + 1L))
    }

    @Test
    fun validatesPositiveDimensions() {
        assertTrue(ProfilePhotoValidator.hasValidDimensions(800, 600))
        assertFalse(ProfilePhotoValidator.hasValidDimensions(0, 600))
        assertFalse(ProfilePhotoValidator.hasValidDimensions(800, -1))
    }

    @Test
    fun calculatesPowerOfTwoInSampleSizeForLargeImages() {
        assertEquals(1, ProfilePhotoValidator.calculateInSampleSize(800, 600, 1024))
        assertEquals(1, ProfilePhotoValidator.calculateInSampleSize(1500, 1000, 1024))
        assertEquals(2, ProfilePhotoValidator.calculateInSampleSize(4000, 3000, 1024))
        assertEquals(4, ProfilePhotoValidator.calculateInSampleSize(8000, 6000, 1024))
        assertEquals(1, ProfilePhotoValidator.calculateInSampleSize(0, 0, 1024))
    }

    @Test
    fun readBoundedBytesAcceptsValidStream() {
        val payload = ByteArray(1024) { 7 }
        val result = ProfilePhotoValidator.readBoundedBytes(ByteArrayInputStream(payload), maxBytes = 2048L)
        assertEquals(1024, result.size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun readBoundedBytesRejectsOversizedStream() {
        val payload = ByteArray(2049) { 1 }
        ProfilePhotoValidator.readBoundedBytes(ByteArrayInputStream(payload), maxBytes = 2048L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun readBoundedBytesRejectsEmptyStream() {
        ProfilePhotoValidator.readBoundedBytes(ByteArrayInputStream(ByteArray(0)), maxBytes = 2048L)
    }
}
