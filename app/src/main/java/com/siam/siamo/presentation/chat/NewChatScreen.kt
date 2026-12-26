package com.siam.siamo.presentation.chat

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.siam.siamo.R
import com.siam.siamo.domain.model.UsernameValidationError
import com.siam.siamo.presentation.components.SiamoIcons
import com.siam.siamo.ui.theme.SiamoTheme

/**
 * Screen for initiating a one-to-one chat by permanent SIAMO ID or unique `@username`.
 * Validates input locally and honestly reports that backend discovery is unavailable.
 */
@Composable
fun NewChatScreen(
    uiState: NewChatUiState,
    onBack: () -> Unit,
    onModeChanged: (LookupMode) -> Unit,
    onQueryChanged: (String) -> Unit,
    onFindUser: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold

    val errorMessage = when (val status = uiState.lookupStatus) {
        is NewChatLookupStatus.InvalidUsername -> when (status.error) {
            UsernameValidationError.EMPTY -> stringResource(R.string.profile_error_username_empty)
            UsernameValidationError.TOO_SHORT -> stringResource(R.string.profile_error_username_short)
            UsernameValidationError.TOO_LONG -> stringResource(R.string.profile_error_username_long)
            UsernameValidationError.INVALID_CHARACTERS -> stringResource(R.string.profile_error_username_chars)
            UsernameValidationError.INVALID_BOUNDARY -> stringResource(R.string.profile_error_username_boundary)
            UsernameValidationError.RESERVED -> stringResource(R.string.profile_error_username_reserved)
        }
        is NewChatLookupStatus.InvalidSiamoId -> when (status.error) {
            SiamoIdValidationError.EMPTY -> stringResource(R.string.new_chat_id_error_empty)
            SiamoIdValidationError.INVALID_FORMAT -> stringResource(R.string.new_chat_id_error_format)
        }
        else -> null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.xl, vertical = spacing.lg)
        ) {
            // Focused top bar
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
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
                Spacer(modifier = Modifier.width(spacing.md))
                Text(
                    text = stringResource(R.string.new_chat_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            Text(
                text = stringResource(R.string.new_chat_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(spacing.lg))

            // Mode toggle pill: @username / SIAMO ID
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.extraLarge)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    ModeTab(
                        label = stringResource(R.string.new_chat_mode_username),
                        selected = uiState.mode == LookupMode.USERNAME,
                        onClick = { onModeChanged(LookupMode.USERNAME) },
                        modifier = Modifier.weight(1f)
                    )
                    ModeTab(
                        label = stringResource(R.string.new_chat_mode_siamo_id),
                        selected = uiState.mode == LookupMode.SIAMO_ID,
                        onClick = { onModeChanged(LookupMode.SIAMO_ID) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChanged,
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(
                            if (uiState.mode == LookupMode.USERNAME) {
                                R.string.new_chat_username_placeholder
                            } else {
                                R.string.new_chat_id_placeholder
                            }
                        )
                    )
                },
                prefix = if (uiState.mode == LookupMode.USERNAME) {
                    { Text(text = "@", color = gold) }
                } else null,
                textStyle = if (uiState.mode == LookupMode.SIAMO_ID) {
                    MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace)
                } else {
                    MaterialTheme.typography.bodyLarge
                },
                isError = errorMessage != null,
                supportingText = if (errorMessage != null) {
                    { Text(text = errorMessage) }
                } else null,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = gold,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    cursorColor = gold
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spacing.lg))

            Button(
                onClick = onFindUser,
                shape = MaterialTheme.shapes.extraLarge,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = SiamoIcons.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(spacing.sm))
                Text(
                    text = stringResource(R.string.new_chat_find_action),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            AnimatedVisibility(visible = uiState.lookupStatus is NewChatLookupStatus.BackendUnavailable) {
                Column {
                    Spacer(modifier = Modifier.height(spacing.xl))
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, gold.copy(alpha = 0.5f), MaterialTheme.shapes.large)
                    ) {
                        Column(modifier = Modifier.padding(spacing.lg)) {
                            Text(
                                text = stringResource(R.string.new_chat_backend_unavailable_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(spacing.xs))
                            Text(
                                text = stringResource(R.string.new_chat_backend_unavailable_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Icon(
                    imageVector = SiamoIcons.Shield,
                    contentDescription = null,
                    tint = gold,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.new_chat_privacy_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = if (selected) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .clickable(role = Role.Tab, onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Preview(showBackground = true, name = "New Chat Light")
@Composable
private fun NewChatLightPreview() {
    SiamoTheme(darkTheme = false) {
        NewChatScreen(
            uiState = NewChatUiState(lookupStatus = NewChatLookupStatus.BackendUnavailable),
            onBack = {},
            onModeChanged = {},
            onQueryChanged = {},
            onFindUser = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "New Chat Dark")
@Composable
private fun NewChatDarkPreview() {
    SiamoTheme(darkTheme = true) {
        NewChatScreen(
            uiState = NewChatUiState(mode = LookupMode.SIAMO_ID),
            onBack = {},
            onModeChanged = {},
            onQueryChanged = {},
            onFindUser = {}
        )
    }
}
