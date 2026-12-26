package com.siam.siamo.presentation.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.siam.siamo.R
import com.siam.siamo.domain.model.chat.Conversation
import com.siam.siamo.domain.model.chat.MessageType
import com.siam.siamo.presentation.components.SiamoEmptyState
import com.siam.siamo.presentation.components.SiamoIcons
import com.siam.siamo.ui.theme.SiamoTheme

/**
 * Polished SIAMO Chat List screen with an independent [LazyColumn], real
 * empty/search-empty/loading/error states, and a New Chat action.
 */
@Composable
fun ChatListScreen(
    uiState: ChatListUiState,
    onClearSearch: () -> Unit,
    onNewChatClick: () -> Unit,
    onConversationClick: (String) -> Unit,
    onRetry: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold
    val visibleConversations = uiState.conversations

    Box(modifier = modifier.fillMaxSize()) {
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
                        text = stringResource(R.string.chat_loading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            visibleConversations.isEmpty() -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    item(key = "chat_empty_state") {
                        if (uiState.searchQuery.isNotBlank()) {
                            SiamoEmptyState(
                                icon = SiamoIcons.Search,
                                title = stringResource(R.string.empty_search_title),
                                body = stringResource(
                                    R.string.empty_search_body,
                                    uiState.searchQuery.trim()
                                ),
                                actionLabel = stringResource(R.string.search_clear_cd),
                                onActionClick = onClearSearch
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                SiamoEmptyState(
                                    icon = SiamoIcons.Chats,
                                    title = stringResource(R.string.empty_chats_title),
                                    body = stringResource(R.string.empty_chats_body)
                                )
                                Text(
                                    text = stringResource(R.string.chat_backend_notice),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = spacing.xl)
                                )
                                if (uiState.error == ChatListError.LOAD_FAILED) {
                                    Spacer(modifier = Modifier.height(spacing.sm))
                                    TextButton(onClick = onRetry) {
                                        Text(text = stringResource(R.string.chat_retry))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(
                        items = visibleConversations,
                        key = { it.conversationId }
                    ) { conversation ->
                        ConversationRow(
                            conversation = conversation,
                            onClick = { onConversationClick(conversation.conversationId) }
                        )
                        HorizontalDivider(
                            color = SiamoTheme.extendedColors.subtleDivider,
                            modifier = Modifier.padding(start = 68.dp)
                        )
                    }
                }
            }
        }

        // Restrained Royal Purple / Royal Gold New Chat button
        FloatingActionButton(
            onClick = onNewChatClick,
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = spacing.md)
                .border(
                    width = 1.dp,
                    color = gold.copy(alpha = 0.55f),
                    shape = MaterialTheme.shapes.large
                )
        ) {
            Icon(
                imageVector = SiamoIcons.Plus,
                contentDescription = stringResource(R.string.chat_new_cd),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun ConversationRow(
    conversation: Conversation,
    onClick: () -> Unit
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold
    val primaryParticipant = conversation.participants.firstOrNull()
    val title = primaryParticipant?.displayName
        ?.takeIf { it.isNotBlank() }
        ?: primaryParticipant?.username?.formatted
        ?: primaryParticipant?.siamoId?.value
        ?: stringResource(R.string.conversation_default_title)

    val lastMessage = conversation.lastMessage
    val preview = when {
        lastMessage == null -> ""
        lastMessage.isDeletedForEveryone -> stringResource(R.string.chat_deleted_message)
        lastMessage.type == MessageType.IMAGE -> stringResource(R.string.chat_type_image)
        lastMessage.type == MessageType.VIDEO -> stringResource(R.string.chat_type_video)
        lastMessage.type == MessageType.FILE -> lastMessage.attachment?.fileName
            ?: stringResource(R.string.chat_type_file)
        lastMessage.type == MessageType.VOICE -> stringResource(R.string.chat_type_voice)
        else -> lastMessage.text.orEmpty()
    }

    val unreadCd = stringResource(R.string.chat_unread_cd, conversation.unreadCount)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(1.dp, gold.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title.firstOrNull()?.uppercaseChar()?.toString() ?: "S",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.width(spacing.md))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(spacing.sm))
                Text(
                    text = ChatFormatters.formatUtcClock(conversation.updatedAtUtcMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (conversation.unreadCount > 0) gold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (conversation.unreadCount > 0) {
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.semantics { contentDescription = unreadCd }
                    ) {
                        Text(
                            text = conversation.unreadCount.coerceAtMost(99).toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
