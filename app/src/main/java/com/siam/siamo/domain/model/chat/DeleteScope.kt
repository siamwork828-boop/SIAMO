package com.siam.siamo.domain.model.chat

/**
 * Explicit deletion semantics for SIAMO messages.
 *
 * - [FOR_SENDER_ONLY]: hides the message only for the requesting participant.
 * - [FOR_EVERYONE]: tombstones the message for all participants (sender only).
 */
enum class DeleteScope {
    FOR_SENDER_ONLY,
    FOR_EVERYONE
}
