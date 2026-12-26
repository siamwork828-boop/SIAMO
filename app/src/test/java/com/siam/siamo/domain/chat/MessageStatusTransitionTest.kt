package com.siam.siamo.domain.chat

import com.siam.siamo.domain.model.chat.ChatError
import com.siam.siamo.domain.model.chat.MessagePolicy
import com.siam.siamo.domain.model.chat.MessageStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageStatusTransitionTest {

    @Test
    fun validForwardAndRetryTransitionsAreAllowed() {
        assertTrue(MessageStatus.SENDING.canTransitionTo(MessageStatus.SENT))
        assertTrue(MessageStatus.SENDING.canTransitionTo(MessageStatus.FAILED))
        assertTrue(MessageStatus.FAILED.canTransitionTo(MessageStatus.SENDING))
        assertTrue(MessageStatus.SENT.canTransitionTo(MessageStatus.DELIVERED))
        assertTrue(MessageStatus.SENT.canTransitionTo(MessageStatus.READ))
        assertTrue(MessageStatus.DELIVERED.canTransitionTo(MessageStatus.READ))
        assertNull(MessagePolicy.validateStatusTransition(MessageStatus.SENT, MessageStatus.DELIVERED))
    }

    @Test
    fun invalidRegressionsAndSkipsAreRejected() {
        // Cannot claim READ without being sent first
        assertFalse(MessageStatus.SENDING.canTransitionTo(MessageStatus.READ))
        assertFalse(MessageStatus.SENDING.canTransitionTo(MessageStatus.DELIVERED))
        // Cannot regress from READ or DELIVERED
        assertFalse(MessageStatus.READ.canTransitionTo(MessageStatus.DELIVERED))
        assertFalse(MessageStatus.READ.canTransitionTo(MessageStatus.SENT))
        assertFalse(MessageStatus.DELIVERED.canTransitionTo(MessageStatus.SENT))
        // Cannot jump from FAILED straight to SENT without retrying
        assertFalse(MessageStatus.FAILED.canTransitionTo(MessageStatus.SENT))

        val error = MessagePolicy.validateStatusTransition(MessageStatus.READ, MessageStatus.SENT)
        assertTrue(error is ChatError.InvalidStatusTransition)
    }
}
