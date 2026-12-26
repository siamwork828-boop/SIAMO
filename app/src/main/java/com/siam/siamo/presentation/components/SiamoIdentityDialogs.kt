package com.siam.siamo.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.siam.siamo.R
import com.siam.siamo.domain.model.UsernameAvailability
import com.siam.siamo.domain.model.UsernamePolicy
import com.siam.siamo.domain.model.UsernameValidationError
import com.siam.siamo.ui.theme.SiamoTheme

/**
 * Dialog for choosing or updating a custom `@username`.
 * Client-side format validation runs immediately; authoritative uniqueness
 * enforcement happens in the backend repository when Firebase is connected.
 */
@Composable
fun EditUsernameDialog(
    draftUsername: String,
    availability: UsernameAvailability,
    isSubmitting: Boolean,
    onDraftChange: (String) -> Unit,
    onCheckAvailability: () -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold
    val isError = availability is UsernameAvailability.Invalid ||
        availability is UsernameAvailability.Taken

    val supportingMessage = when (availability) {
        UsernameAvailability.Idle -> stringResource(R.string.profile_dialog_username_hint)
        UsernameAvailability.Checking -> stringResource(R.string.profile_username_checking)
        UsernameAvailability.Available -> stringResource(R.string.profile_username_available)
        UsernameAvailability.Taken -> stringResource(R.string.profile_username_taken)
        UsernameAvailability.BackendNotConnected -> stringResource(R.string.profile_username_backend_pending)
        is UsernameAvailability.Invalid -> when (availability.error) {
            UsernameValidationError.EMPTY -> stringResource(R.string.profile_error_username_empty)
            UsernameValidationError.TOO_SHORT -> stringResource(R.string.profile_error_username_short)
            UsernameValidationError.TOO_LONG -> stringResource(R.string.profile_error_username_long)
            UsernameValidationError.INVALID_CHARACTERS -> stringResource(R.string.profile_error_username_chars)
            UsernameValidationError.INVALID_BOUNDARY -> stringResource(R.string.profile_error_username_boundary)
            UsernameValidationError.RESERVED -> stringResource(R.string.profile_error_username_reserved)
        }
    }

    val supportingColor = when (availability) {
        UsernameAvailability.Available -> SiamoTheme.extendedColors.success
        UsernameAvailability.Taken, is UsernameAvailability.Invalid -> MaterialTheme.colorScheme.error
        UsernameAvailability.BackendNotConnected -> gold
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        title = {
            Text(
                text = stringResource(R.string.profile_dialog_username_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = draftUsername,
                    onValueChange = { raw ->
                        if (raw.length <= UsernamePolicy.MAX_LENGTH + 1) {
                            onDraftChange(raw)
                        }
                    },
                    singleLine = true,
                    prefix = {
                        Text(
                            text = "@",
                            style = MaterialTheme.typography.bodyLarge,
                            color = gold
                        )
                    },
                    isError = isError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = gold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        cursorColor = gold
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(spacing.sm))
                Text(
                    text = supportingMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = supportingColor
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                TextButton(
                    onClick = onCheckAvailability,
                    enabled = !isSubmitting && draftUsername.isNotBlank()
                ) {
                    Text(text = stringResource(R.string.profile_check_availability))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.profile_cancel))
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSave,
                enabled = !isSubmitting && draftUsername.isNotBlank()
            ) {
                Text(text = stringResource(R.string.profile_save))
            }
        }
    )
}

/**
 * Dialog for editing the user's freely customizable display name.
 */
@Composable
fun EditDisplayNameDialog(
    draftDisplayName: String,
    isInvalid: Boolean,
    isBackendNotConnected: Boolean,
    onDraftChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold

    val helperText = when {
        isInvalid -> stringResource(R.string.profile_error_display_name_invalid)
        isBackendNotConnected -> stringResource(R.string.profile_backend_notice)
        else -> stringResource(R.string.profile_dialog_display_name_hint)
    }
    val helperColor = when {
        isInvalid -> MaterialTheme.colorScheme.error
        isBackendNotConnected -> gold
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        title = {
            Text(
                text = stringResource(R.string.profile_dialog_display_name_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = draftDisplayName,
                    onValueChange = { raw ->
                        if (raw.length <= UsernamePolicy.MAX_DISPLAY_NAME_LENGTH) {
                            onDraftChange(raw)
                        }
                    },
                    singleLine = true,
                    isError = isInvalid,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = gold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        cursorColor = gold
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(spacing.sm))
                Text(
                    text = helperText,
                    style = MaterialTheme.typography.bodySmall,
                    color = helperColor
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.profile_cancel))
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) {
                Text(text = stringResource(R.string.profile_save))
            }
        }
    )
}
