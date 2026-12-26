package com.siam.siamo.domain.model.chat

/**
 * Metadata describing an image, video, file, or voice attachment linked to a [Message].
 */
data class MessageAttachment(
    val attachmentId: String,
    val mimeType: String,
    val fileName: String? = null,
    val sizeBytes: Long,
    val durationMillis: Long? = null,
    val widthPx: Int? = null,
    val heightPx: Int? = null,
    val localUri: String? = null,
    val remoteUrl: String? = null
)
