package com.siam.siamo.domain.model.chat

import com.siam.siamo.domain.model.SiamoId
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * Centralized domain rules for SIAMO messaging:
 * - Exact 24-hour message expiry based on UTC creation timestamp
 * - Content & attachment validation
 * - Ownership rules for editing and global deletion
 * - UTC timestamp normalization and ISO-8601 formatting
 */
object MessagePolicy {
    /** Exact 24-hour message lifetime in milliseconds. */
    const val MESSAGE_TTL_MILLIS: Long = 24L * 60L * 60L * 1000L

    /** Maximum allowed UTF-16 character length for a text message. */
    const val MAX_TEXT_LENGTH: Int = 4_096

    /** Default number of messages requested per page. */
    const val DEFAULT_PAGE_SIZE: Int = 30

    private val utcIsoFormatter: DateTimeFormatter =
        DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(ZoneOffset.UTC)

    fun computeExpiresAtUtcMillis(createdAtUtcMillis: Long): Long =
        createdAtUtcMillis + MESSAGE_TTL_MILLIS

    /**
     * Returns true when [nowUtcMillis] is at or past `createdAtUtcMillis + 24 hours`.
     * Always evaluates against a reliable UTC timestamp, never app launch time.
     */
    fun isExpired(createdAtUtcMillis: Long, nowUtcMillis: Long): Boolean =
        nowUtcMillis >= computeExpiresAtUtcMillis(createdAtUtcMillis)

    fun isExpired(message: Message, nowUtcMillis: Long): Boolean =
        nowUtcMillis >= message.expiresAtUtcMillis ||
            isExpired(message.createdAtUtcMillis, nowUtcMillis)

    /**
     * Strips expired messages during observation, search, or backup restoration.
     */
    fun filterActive(messages: List<Message>, nowUtcMillis: Long): List<Message> =
        messages.filterNot { isExpired(it, nowUtcMillis) }

    fun validateText(text: String?): ChatError? {
        val trimmed = text?.trim().orEmpty()
        return when {
            trimmed.isEmpty() -> ChatError.EmptyContent
            trimmed.length > MAX_TEXT_LENGTH -> ChatError.TextTooLong
            else -> null
        }
    }

    fun validateSend(
        type: MessageType,
        text: String?,
        attachment: MessageAttachment?
    ): ChatError? {
        return if (type == MessageType.TEXT) {
            validateText(text)
        } else {
            when {
                attachment == null -> ChatError.MissingAttachment
                attachment.sizeBytes <= 0L -> ChatError.InvalidAttachmentSize
                text != null && text.trim().length > MAX_TEXT_LENGTH -> ChatError.TextTooLong
                else -> null
            }
        }
    }

    fun validateEdit(
        message: Message,
        actorSiamoId: SiamoId,
        newText: String?,
        nowUtcMillis: Long
    ): ChatError? = when {
        message.senderSiamoId != actorSiamoId -> ChatError.NotMessageOwner
        message.isDeletedForEveryone -> ChatError.AlreadyDeleted
        isExpired(message, nowUtcMillis) -> ChatError.MessageExpired
        message.type != MessageType.TEXT -> ChatError.MessageNotEditable
        else -> validateText(newText)
    }

    fun validateDelete(
        message: Message,
        actorSiamoId: SiamoId,
        scope: DeleteScope
    ): ChatError? = when {
        message.isDeletedForEveryone && scope == DeleteScope.FOR_EVERYONE -> ChatError.AlreadyDeleted
        scope == DeleteScope.FOR_EVERYONE && message.senderSiamoId != actorSiamoId ->
            ChatError.NotMessageOwner
        else -> null
    }

    fun validateStatusTransition(from: MessageStatus, to: MessageStatus): ChatError? =
        if (from.canTransitionTo(to)) null else ChatError.InvalidStatusTransition(from, to)

    /**
     * Converts any [Instant] to canonical UTC epoch milliseconds.
     */
    fun toUtcMillis(instant: Instant): Long = instant.atOffset(ZoneOffset.UTC).toInstant().toEpochMilli()

    /**
     * Formats UTC epoch milliseconds as an ISO-8601 UTC string (e.g. `2026-12-26T12:00:00Z`).
     */
    fun formatUtcIso8601(utcMillis: Long): String = utcIsoFormatter.format(Instant.ofEpochMilli(utcMillis))
}
