package com.siam.siamo.domain.model.chat

/**
 * Honest delivery lifecycle for a SIAMO message.
 *
 * Transitions are strictly monotonic except when retrying a [FAILED] outbound message.
 * Local queued messages must remain [SENDING] or [FAILED] until acknowledged by the server.
 */
enum class MessageStatus {
    SENDING,
    SENT,
    DELIVERED,
    READ,
    FAILED;

    fun canTransitionTo(next: MessageStatus): Boolean {
        if (this == next) return true
        return when (this) {
            SENDING -> next == SENT || next == FAILED
            SENT -> next == DELIVERED || next == READ
            DELIVERED -> next == READ
            READ -> false
            FAILED -> next == SENDING
        }
    }
}
