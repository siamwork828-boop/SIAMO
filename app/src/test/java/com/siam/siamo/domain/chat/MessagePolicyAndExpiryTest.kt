package com.siam.siamo.domain.chat

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatError
import com.siam.siamo.domain.model.chat.DeleteScope
import com.siam.siamo.domain.model.chat.Message
import com.siam.siamo.domain.model.chat.MessageAttachment
import com.siam.siamo.domain.model.chat.MessagePolicy
import com.siam.siamo.domain.model.chat.MessageType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class MessagePolicyAndExpiryTest {

    private val sender = SiamoId("SM-1000-AAAA")
    private val otherUser = SiamoId("SM-2000-BBBB")
    private val baseUtc = Instant.parse("2026-12-26T12:00:00Z").toEpochMilli()

    @Test
    fun messageExpiresAfterExactly24Hours() {
        val expiresAt = MessagePolicy.computeExpiresAtUtcMillis(baseUtc)
        assertEquals(baseUtc + 86_400_000L, expiresAt)

        // 1 millisecond before expiry -> still active
        assertFalse(MessagePolicy.isExpired(baseUtc, expiresAt - 1L))
        // Exactly at 24h -> expired
        assertTrue(MessagePolicy.isExpired(baseUtc, expiresAt))
        // After 24h -> expired
        assertTrue(MessagePolicy.isExpired(baseUtc, expiresAt + 60_000L))
    }

    @Test
    fun filterActiveDropsExpiredMessagesOnRestore() {
        val expired = Message(
            messageId = "m1",
            conversationId = "c1",
            senderSiamoId = sender,
            type = MessageType.TEXT,
            text = "old",
            createdAtUtcMillis = baseUtc - MessagePolicy.MESSAGE_TTL_MILLIS
        )
        val active = Message(
            messageId = "m2",
            conversationId = "c1",
            senderSiamoId = sender,
            type = MessageType.TEXT,
            text = "fresh",
            createdAtUtcMillis = baseUtc - 10_000L
        )
        val result = MessagePolicy.filterActive(listOf(expired, active), baseUtc)
        assertEquals(listOf("m2"), result.map { it.messageId })
    }

    @Test
    fun utcFormattingAndNormalizationStayInUtc() {
        val instant = Instant.parse("2026-12-26T18:30:45Z")
        val utcMillis = MessagePolicy.toUtcMillis(instant)
        assertEquals("2026-12-26T18:30:45Z", MessagePolicy.formatUtcIso8601(utcMillis))
    }

    @Test
    fun validateSendEnforcesTextAndAttachmentRules() {
        assertEquals(ChatError.EmptyContent, MessagePolicy.validateSend(MessageType.TEXT, "   ", null))
        assertEquals(
            ChatError.TextTooLong,
            MessagePolicy.validateSend(MessageType.TEXT, "a".repeat(MessagePolicy.MAX_TEXT_LENGTH + 1), null)
        )
        assertNull(MessagePolicy.validateSend(MessageType.TEXT, "Hello SIAMO", null))

        assertEquals(ChatError.MissingAttachment, MessagePolicy.validateSend(MessageType.IMAGE, null, null))
        assertEquals(
            ChatError.InvalidAttachmentSize,
            MessagePolicy.validateSend(
                MessageType.FILE,
                null,
                MessageAttachment(attachmentId = "a1", mimeType = "application/pdf", sizeBytes = 0L)
            )
        )
        assertNull(
            MessagePolicy.validateSend(
                MessageType.VOICE,
                null,
                MessageAttachment(attachmentId = "a2", mimeType = "audio/ogg", sizeBytes = 1024L, durationMillis = 5000L)
            )
        )
    }

    @Test
    fun editEnforcesOwnershipTypeAndExpiry() {
        val message = Message(
            messageId = "m1",
            conversationId = "c1",
            senderSiamoId = sender,
            type = MessageType.TEXT,
            text = "original",
            createdAtUtcMillis = baseUtc
        )
        assertNull(MessagePolicy.validateEdit(message, sender, "updated", baseUtc + 1000L))
        assertEquals(
            ChatError.NotMessageOwner,
            MessagePolicy.validateEdit(message, otherUser, "hacked", baseUtc + 1000L)
        )
        assertEquals(
            ChatError.MessageExpired,
            MessagePolicy.validateEdit(message, sender, "late", baseUtc + MessagePolicy.MESSAGE_TTL_MILLIS)
        )
        assertEquals(
            ChatError.MessageNotEditable,
            MessagePolicy.validateEdit(message.copy(type = MessageType.IMAGE), sender, "caption", baseUtc + 1000L)
        )
    }

    @Test
    fun deleteScopeEnforcesOwnerForEveryone() {
        val message = Message(
            messageId = "m1",
            conversationId = "c1",
            senderSiamoId = sender,
            type = MessageType.TEXT,
            text = "hi",
            createdAtUtcMillis = baseUtc
        )
        assertNull(MessagePolicy.validateDelete(message, otherUser, DeleteScope.FOR_SENDER_ONLY))
        assertEquals(
            ChatError.NotMessageOwner,
            MessagePolicy.validateDelete(message, otherUser, DeleteScope.FOR_EVERYONE)
        )
        assertNull(MessagePolicy.validateDelete(message, sender, DeleteScope.FOR_EVERYONE))
    }
}
