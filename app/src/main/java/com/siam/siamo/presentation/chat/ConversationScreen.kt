package com.siam.siamo.presentation.chat

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.siam.siamo.R
import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.Message
import com.siam.siamo.domain.model.chat.MessageStatus
import com.siam.siamo.domain.model.chat.MessageType
import com.siam.siamo.presentation.components.SiamoEmptyState
import com.siam.siamo.presentation.components.SiamoIcons
import com.siam.siamo.ui.theme.SiamoTheme
import java.time.Instant

private val quickEmojis = listOf(
    "😀", "😊", "🙏", "👍", "❤️", "✨",
    "🎉", "🤝", "💡", "📌", "🙌", "🔥"
)

/**
 * Complete one-to-one SIAMO Conversation UI with:
 * - Focused top bar with participant identity & 24h expiry badge
 * - Independent `LazyColumn` message list supporting all 5 [MessageType]s
 * - Reply and forward interactions backed by domain contracts
 * - Keyboard-safe composer with emoji quick picker and attachment sheet
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
    uiState: ConversationUiState,
    onBack: () -> Unit,
    onDraftChanged: (String) -> Unit,
    onSendClick: () -> Unit,
    onInsertEmoji: (String) -> Unit,
    onToggleEmojiPicker: () -> Unit,
    onOpenAttachmentSheet: () -> Unit,
    onDismissAttachmentSheet: () -> Unit,
    onAttachmentOptionSelected: () -> Unit,
    onVoiceClick: () -> Unit,
    onMessageLongPressed: (Message) -> Unit,
    onDismissMessageActions: () -> Unit,
    onSelectReply: (Message) -> Unit,
    onCancelReply: () -> Unit,
    onSelectForward: () -> Unit,
    onRetry: () -> Unit,
    onDismissFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold
    val snackbarHostState = remember { SnackbarHostState() }

    val feedbackText = when (uiState.feedback) {
        ConversationFeedback.EmptyMessage -> stringResource(R.string.conversation_error_empty)
        ConversationFeedback.MessageTooLong -> stringResource(R.string.conversation_error_too_long)
        ConversationFeedback.SendBackendUnavailable -> stringResource(R.string.conversation_send_unavailable)
        ConversationFeedback.ForwardBackendUnavailable -> stringResource(R.string.conversation_forward_unavailable)
        ConversationFeedback.AttachmentBackendUnavailable -> stringResource(R.string.conversation_attachment_unavailable)
        ConversationFeedback.VoiceBackendUnavailable -> stringResource(R.string.conversation_voice_unavailable)
        null -> null
    }

    LaunchedEffect(feedbackText) {
        if (feedbackText != null) {
            snackbarHostState.showSnackbar(feedbackText)
            onDismissFeedback()
        }
    }

    val title = uiState.participantName.ifBlank {
        uiState.conversationId.ifBlank { stringResource(R.string.conversation_default_title) }
    }
    val nowUtc = Instant.now().toEpochMilli()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ConversationTopBar(
                title = title,
                siamoId = uiState.participantSiamoId,
                onBack = onBack
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .navigationBarsPadding()
            ) {
                // Quoted reply bar
                AnimatedVisibility(
                    visible = uiState.replyTarget != null,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    val reply = uiState.replyTarget
                    if (reply != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .padding(horizontal = spacing.lg, vertical = spacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(30.dp)
                                    .background(gold, RoundedCornerShape(2.dp))
                            )
                            Spacer(modifier = Modifier.width(spacing.sm))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.conversation_replying_to),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = gold
                                )
                                Text(
                                    text = reply.text ?: reply.type.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = SiamoIcons.Close,
                                contentDescription = stringResource(R.string.conversation_cancel_reply_cd),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable(onClick = onCancelReply)
                            )
                        }
                    }
                }

                // Quick emoji tray
                AnimatedVisibility(
                    visible = uiState.isEmojiPickerVisible,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(horizontal = spacing.lg, vertical = spacing.sm)
                    ) {
                        Text(
                            text = stringResource(R.string.conversation_emoji_title),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(spacing.xs))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            quickEmojis.take(6).forEach { emoji ->
                                EmojiChip(emoji = emoji, onClick = { onInsertEmoji(emoji) })
                            }
                        }
                        Spacer(modifier = Modifier.height(spacing.xs))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            quickEmojis.drop(6).forEach { emoji ->
                                EmojiChip(emoji = emoji, onClick = { onInsertEmoji(emoji) })
                            }
                        }
                    }
                }

                MessageComposer(
                    draft = uiState.draftText,
                    onDraftChanged = onDraftChanged,
                    onEmojiClick = onToggleEmojiPicker,
                    onAttachClick = onOpenAttachmentSheet,
                    onVoiceClick = onVoiceClick,
                    onSendClick = onSendClick
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Subtle 24-hour expiry notice
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                    .padding(horizontal = spacing.lg, vertical = spacing.xs),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = SiamoIcons.Clock,
                    contentDescription = null,
                    tint = gold,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(spacing.xs))
                Text(
                    text = stringResource(R.string.conversation_expiry_banner),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            when {
                uiState.isLoading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = gold, strokeWidth = 2.5.dp)
                        Spacer(modifier = Modifier.height(spacing.md))
                        Text(
                            text = stringResource(R.string.conversation_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                uiState.hasLoadError -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.conversation_error_load),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(spacing.sm))
                        TextButton(onClick = onRetry) {
                            Text(text = stringResource(R.string.chat_retry))
                        }
                    }
                }

                uiState.messages.isEmpty() -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        item(key = "conversation_empty") {
                            SiamoEmptyState(
                                icon = SiamoIcons.Chats,
                                title = stringResource(R.string.conversation_empty_title),
                                body = stringResource(R.string.conversation_empty_body)
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                        contentPadding = PaddingValues(horizontal = spacing.lg, vertical = spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        items(
                            items = uiState.messages,
                            key = { it.messageId }
                        ) { message ->
                            val isMine = message.senderSiamoId == uiState.currentUserSiamoId
                            MessageBubble(
                                message = message,
                                isMine = isMine,
                                nowUtcMillis = nowUtc,
                                onLongPress = { onMessageLongPressed(message) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Message actions dialog (Reply / Forward)
    val actionTarget = uiState.selectedMessageForActions
    if (actionTarget != null) {
        AlertDialog(
            onDismissRequest = onDismissMessageActions,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.conversation_message_actions)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    ActionSheetRow(
                        icon = SiamoIcons.Reply,
                        label = stringResource(R.string.conversation_reply_action),
                        onClick = { onSelectReply(actionTarget) }
                    )
                    ActionSheetRow(
                        icon = SiamoIcons.Forward,
                        label = stringResource(R.string.conversation_forward_action),
                        onClick = onSelectForward
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissMessageActions) {
                    Text(stringResource(R.string.profile_cancel))
                }
            }
        )
    }

    // Attachment sheet
    if (uiState.isAttachmentSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismissAttachmentSheet,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.xl, vertical = spacing.md)
            ) {
                Text(
                    text = stringResource(R.string.conversation_attach_sheet_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.lg))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    AttachmentOption(SiamoIcons.Image, stringResource(R.string.conversation_attach_image), onAttachmentOptionSelected)
                    AttachmentOption(SiamoIcons.Video, stringResource(R.string.conversation_attach_video), onAttachmentOptionSelected)
                    AttachmentOption(SiamoIcons.File, stringResource(R.string.conversation_attach_file), onAttachmentOptionSelected)
                    AttachmentOption(SiamoIcons.Mic, stringResource(R.string.conversation_attach_voice), onAttachmentOptionSelected)
                }
                Spacer(modifier = Modifier.height(spacing.xl))
            }
        }
    }
}

@Composable
private fun ConversationTopBar(
    title: String,
    siamoId: String,
    onBack: () -> Unit
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = spacing.md, vertical = spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.top_bar_back_cd),
                        onClick = onBack
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = SiamoIcons.Back,
                    contentDescription = stringResource(R.string.top_bar_back_cd),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(spacing.sm))
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(1.dp, gold.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title.firstOrNull()?.uppercaseChar()?.toString() ?: "S",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(spacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (siamoId.isNotBlank()) {
                    Text(
                        text = siamoId,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubble(
    message: Message,
    isMine: Boolean,
    nowUtcMillis: Long,
    onLongPress: () -> Unit
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold
    val containerColor = if (isMine) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (isMine) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val bubbleShape = if (isMine) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 6.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 6.dp, bottomEnd = 18.dp)
    }

    val remaining = ChatFormatters.remainingTime(message.expiresAtUtcMillis, nowUtcMillis)
    val expiryLabel = when {
        remaining == null -> stringResource(R.string.conversation_expired)
        remaining.first > 0L -> stringResource(R.string.conversation_expiry_remaining, remaining.first, remaining.second)
        else -> stringResource(R.string.conversation_expiry_minutes, remaining.second)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = containerColor,
            shape = bubbleShape,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(bubbleShape)
                .combinedClickable(onClick = {}, onLongClick = onLongPress)
        ) {
            Column(modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.sm)) {
                if (message.forwardedFromMessageId != null) {
                    Text(
                        text = stringResource(R.string.chat_forwarded_label),
                        style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                        color = contentColor.copy(alpha = 0.75f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }

                message.replyTo?.let { reply ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(contentColor.copy(alpha = 0.1f))
                            .padding(horizontal = spacing.sm, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(18.dp)
                                .background(gold)
                        )
                        Spacer(modifier = Modifier.width(spacing.xs))
                        Text(
                            text = reply.previewText ?: reply.messageType.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = contentColor.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (message.isDeletedForEveryone) {
                    Text(
                        text = stringResource(R.string.chat_deleted_message),
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = contentColor.copy(alpha = 0.7f)
                    )
                } else {
                    when (message.type) {
                        MessageType.TEXT -> Text(
                            text = message.text.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = contentColor
                        )
                        MessageType.IMAGE -> MediaPlaceholderRow(
                            icon = SiamoIcons.Image,
                            label = stringResource(R.string.chat_type_image),
                            detail = message.attachment?.let { ChatFormatters.formatFileSize(it.sizeBytes) },
                            caption = message.text,
                            contentColor = contentColor
                        )
                        MessageType.VIDEO -> MediaPlaceholderRow(
                            icon = SiamoIcons.Video,
                            label = stringResource(R.string.chat_type_video),
                            detail = message.attachment?.durationMillis?.let(ChatFormatters::formatDuration),
                            caption = message.text,
                            contentColor = contentColor
                        )
                        MessageType.FILE -> MediaPlaceholderRow(
                            icon = SiamoIcons.File,
                            label = message.attachment?.fileName ?: stringResource(R.string.chat_type_file),
                            detail = message.attachment?.let { ChatFormatters.formatFileSize(it.sizeBytes) },
                            caption = message.text,
                            contentColor = contentColor
                        )
                        MessageType.VOICE -> MediaPlaceholderRow(
                            icon = SiamoIcons.Mic,
                            label = stringResource(R.string.chat_type_voice),
                            detail = message.attachment?.durationMillis?.let(ChatFormatters::formatDuration),
                            caption = null,
                            contentColor = contentColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    if (message.editedAtUtcMillis != null) {
                        Text(
                            text = stringResource(R.string.chat_edited_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.68f)
                        )
                    }
                    Text(
                        text = expiryLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.68f)
                    )
                    Text(
                        text = ChatFormatters.formatUtcClock(message.createdAtUtcMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.72f)
                    )
                    if (isMine) {
                        val statusIcon = when (message.status) {
                            MessageStatus.SENDING -> SiamoIcons.Clock
                            MessageStatus.SENT -> SiamoIcons.Check
                            MessageStatus.DELIVERED, MessageStatus.READ -> SiamoIcons.CheckDouble
                            MessageStatus.FAILED -> SiamoIcons.Close
                        }
                        val statusTint = when (message.status) {
                            MessageStatus.READ -> gold
                            MessageStatus.FAILED -> MaterialTheme.colorScheme.error
                            else -> contentColor.copy(alpha = 0.78f)
                        }
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = message.status.name,
                            tint = statusTint,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaPlaceholderRow(
    icon: ImageVector,
    label: String,
    detail: String?,
    caption: String?,
    contentColor: androidx.compose.ui.graphics.Color
) {
    val spacing = SiamoTheme.spacing
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .background(contentColor.copy(alpha = 0.1f))
                .padding(horizontal = spacing.sm, vertical = spacing.xs)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(spacing.sm))
            Column {
                Text(text = label, style = MaterialTheme.typography.labelLarge, color = contentColor)
                if (!detail.isNullOrBlank()) {
                    Text(text = detail, style = MaterialTheme.typography.labelSmall, color = contentColor.copy(alpha = 0.75f))
                }
            }
        }
        if (!caption.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = caption, style = MaterialTheme.typography.bodyMedium, color = contentColor)
        }
    }
}

@Composable
private fun MessageComposer(
    draft: String,
    onDraftChanged: (String) -> Unit,
    onEmojiClick: () -> Unit,
    onAttachClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onSendClick: () -> Unit
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.md, vertical = spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(MaterialTheme.shapes.extraLarge)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.extraLarge)
                .padding(horizontal = spacing.sm, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = SiamoIcons.Smile,
                contentDescription = stringResource(R.string.conversation_emoji_cd),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(22.dp)
                    .clickable(role = Role.Button, onClick = onEmojiClick)
            )
            Spacer(modifier = Modifier.width(spacing.sm))
            Box(modifier = Modifier.weight(1f)) {
                if (draft.isEmpty()) {
                    Text(
                        text = stringResource(R.string.conversation_composer_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BasicTextField(
                    value = draft,
                    onValueChange = onDraftChanged,
                    maxLines = 4,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(gold),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.width(spacing.sm))
            Icon(
                imageVector = SiamoIcons.Attach,
                contentDescription = stringResource(R.string.conversation_attach_cd),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(22.dp)
                    .clickable(role = Role.Button, onClick = onAttachClick)
            )
        }

        Spacer(modifier = Modifier.width(spacing.sm))

        val isReadyToSend = draft.isNotBlank()
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .border(1.dp, gold.copy(alpha = if (isReadyToSend) 0.7f else 0.3f), CircleShape)
                .clickable(
                    role = Role.Button,
                    onClickLabel = stringResource(
                        if (isReadyToSend) R.string.conversation_send_cd else R.string.conversation_voice_cd
                    ),
                    onClick = { if (isReadyToSend) onSendClick() else onVoiceClick() }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isReadyToSend) SiamoIcons.Send else SiamoIcons.Mic,
                contentDescription = stringResource(
                    if (isReadyToSend) R.string.conversation_send_cd else R.string.conversation_voice_cd
                ),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun EmojiChip(emoji: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun AttachmentOption(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun ActionSheetRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Preview(showBackground = true, name = "Conversation Empty Light")
@Composable
private fun ConversationEmptyLightPreview() {
    SiamoTheme(darkTheme = false) {
        ConversationScreen(
            uiState = ConversationUiState(conversationId = "preview-1", participantName = "Preview"),
            onBack = {}, onDraftChanged = {}, onSendClick = {}, onInsertEmoji = {},
            onToggleEmojiPicker = {}, onOpenAttachmentSheet = {}, onDismissAttachmentSheet = {},
            onAttachmentOptionSelected = {}, onVoiceClick = {}, onMessageLongPressed = {},
            onDismissMessageActions = {}, onSelectReply = {}, onCancelReply = {},
            onSelectForward = {}, onRetry = {}, onDismissFeedback = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Conversation Dark Bubbles")
@Composable
private fun ConversationDarkPreview() {
    val me = SiamoId("SM-1000-AAAA")
    val now = Instant.parse("2026-12-26T12:00:00Z").toEpochMilli()
    SiamoTheme(darkTheme = true) {
        ConversationScreen(
            uiState = ConversationUiState(
                conversationId = "preview-2",
                participantName = "SIAMO Preview",
                participantSiamoId = "SM-2000-BBBB",
                currentUserSiamoId = me,
                messages = listOf(
                    Message(
                        messageId = "p1", conversationId = "preview-2", senderSiamoId = SiamoId("SM-2000-BBBB"),
                        type = MessageType.TEXT, text = "Preview message bubble layout", createdAtUtcMillis = now - 120_000L,
                        status = MessageStatus.DELIVERED
                    ),
                    Message(
                        messageId = "p2", conversationId = "preview-2", senderSiamoId = me,
                        type = MessageType.TEXT, text = "Reply aligned with Royal Purple", createdAtUtcMillis = now - 60_000L,
                        status = MessageStatus.READ
                    )
                )
            ),
            onBack = {}, onDraftChanged = {}, onSendClick = {}, onInsertEmoji = {},
            onToggleEmojiPicker = {}, onOpenAttachmentSheet = {}, onDismissAttachmentSheet = {},
            onAttachmentOptionSelected = {}, onVoiceClick = {}, onMessageLongPressed = {},
            onDismissMessageActions = {}, onSelectReply = {}, onCancelReply = {},
            onSelectForward = {}, onRetry = {}, onDismissFeedback = {}
        )
    }
}
