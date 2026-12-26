package com.siam.siamo.presentation.auth

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.siam.siamo.R
import com.siam.siamo.domain.model.AuthError
import com.siam.siamo.presentation.components.SiamoIcons
import com.siam.siamo.ui.theme.SiamoTheme

/**
 * Branded SIAMO authentication screen supporting real Firebase Email/Password
 * registration and sign-in with complete English and Bangla localization.
 */
@Composable
fun AuthScreen(
    uiState: AuthUiState,
    onModeChanged: (AuthMode) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold
    val isRegister = uiState.mode == AuthMode.REGISTER

    val errorMessage = uiState.error?.let { error ->
        stringResource(
            when (error) {
                AuthError.EMPTY_EMAIL -> R.string.auth_error_empty_email
                AuthError.INVALID_EMAIL -> R.string.auth_error_invalid_email
                AuthError.EMPTY_PASSWORD -> R.string.auth_error_empty_password
                AuthError.PASSWORD_TOO_SHORT -> R.string.auth_error_password_short
                AuthError.PASSWORD_MISMATCH -> R.string.auth_error_password_mismatch
                AuthError.INVALID_CREDENTIALS -> R.string.auth_error_invalid_credentials
                AuthError.EMAIL_ALREADY_IN_USE -> R.string.auth_error_email_in_use
                AuthError.WEAK_PASSWORD -> R.string.auth_error_weak_password
                AuthError.USER_DISABLED -> R.string.auth_error_user_disabled
                AuthError.TOO_MANY_REQUESTS -> R.string.auth_error_too_many_requests
                AuthError.NETWORK_ERROR -> R.string.auth_error_network
                AuthError.UNKNOWN -> R.string.auth_error_unknown
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.xl, vertical = spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, gold.copy(alpha = 0.75f), CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.siamo_logo),
                    contentDescription = stringResource(R.string.top_bar_logo_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            Text(
                text = stringResource(
                    if (isRegister) R.string.auth_title_register else R.string.auth_title_login
                ),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(spacing.xs))

            Text(
                text = stringResource(
                    if (isRegister) R.string.auth_subtitle_register else R.string.auth_subtitle_login
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(spacing.xl))

            // Mode switch pill
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.extraLarge)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    AuthModeTab(
                        label = stringResource(R.string.auth_tab_login),
                        selected = !isRegister,
                        onClick = { onModeChanged(AuthMode.LOGIN) },
                        modifier = Modifier.weight(1f)
                    )
                    AuthModeTab(
                        label = stringResource(R.string.auth_tab_register),
                        selected = isRegister,
                        onClick = { onModeChanged(AuthMode.REGISTER) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            OutlinedTextField(
                value = uiState.email,
                onValueChange = onEmailChanged,
                enabled = !uiState.isSubmitting,
                singleLine = true,
                label = { Text(stringResource(R.string.auth_email_label)) },
                placeholder = { Text(stringResource(R.string.auth_email_placeholder)) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = gold,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    cursorColor = gold
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spacing.md))

            OutlinedTextField(
                value = uiState.password,
                onValueChange = onPasswordChanged,
                enabled = !uiState.isSubmitting,
                singleLine = true,
                label = { Text(stringResource(R.string.auth_password_label)) },
                placeholder = { Text(stringResource(R.string.auth_password_placeholder)) },
                visualTransformation = if (uiState.isPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(onClick = onTogglePasswordVisibility) {
                        Text(
                            text = stringResource(
                                if (uiState.isPasswordVisible) R.string.auth_hide_password
                                else R.string.auth_show_password
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = gold
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = if (isRegister) ImeAction.Next else ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { if (!isRegister) onSubmit() }
                ),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = gold,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    cursorColor = gold
                ),
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedVisibility(visible = isRegister) {
                Column {
                    Spacer(modifier = Modifier.height(spacing.md))
                    OutlinedTextField(
                        value = uiState.confirmPassword,
                        onValueChange = onConfirmPasswordChanged,
                        enabled = !uiState.isSubmitting,
                        singleLine = true,
                        label = { Text(stringResource(R.string.auth_confirm_password_label)) },
                        placeholder = { Text(stringResource(R.string.auth_confirm_password_placeholder)) },
                        visualTransformation = if (uiState.isConfirmPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            TextButton(onClick = onToggleConfirmPasswordVisibility) {
                                Text(
                                    text = stringResource(
                                        if (uiState.isConfirmPasswordVisible) R.string.auth_hide_password
                                        else R.string.auth_show_password
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = gold
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onSubmit() }
                        ),
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = gold,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            cursorColor = gold
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            AnimatedVisibility(visible = errorMessage != null) {
                Column {
                    Spacer(modifier = Modifier.height(spacing.md))
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.sm)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            Button(
                onClick = onSubmit,
                enabled = !uiState.isSubmitting,
                shape = MaterialTheme.shapes.extraLarge,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Text(
                        text = stringResource(
                            if (isRegister) R.string.auth_creating_account else R.string.auth_signing_in
                        ),
                        style = MaterialTheme.typography.labelLarge
                    )
                } else {
                    Text(
                        text = stringResource(
                            if (isRegister) R.string.auth_action_register else R.string.auth_action_login
                        ),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                Icon(
                    imageVector = SiamoIcons.Shield,
                    contentDescription = null,
                    tint = gold,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = stringResource(R.string.auth_security_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun AuthLoadingScreen(modifier: Modifier = Modifier) {
    val gold = SiamoTheme.extendedColors.royalGold
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, gold.copy(alpha = 0.7f), CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.siamo_logo),
                    contentDescription = stringResource(R.string.top_bar_logo_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            Spacer(modifier = Modifier.height(SiamoTheme.spacing.lg))
            CircularProgressIndicator(
                color = gold,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun AuthModeTab(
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

@Preview(showBackground = true, name = "Auth Login Light")
@Composable
private fun AuthLoginLightPreview() {
    SiamoTheme(darkTheme = false) {
        AuthScreen(
            uiState = AuthUiState(),
            onModeChanged = {},
            onEmailChanged = {},
            onPasswordChanged = {},
            onConfirmPasswordChanged = {},
            onTogglePasswordVisibility = {},
            onToggleConfirmPasswordVisibility = {},
            onSubmit = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Auth Register Dark")
@Composable
private fun AuthRegisterDarkPreview() {
    SiamoTheme(darkTheme = true) {
        AuthScreen(
            uiState = AuthUiState(mode = AuthMode.REGISTER),
            onModeChanged = {},
            onEmailChanged = {},
            onPasswordChanged = {},
            onConfirmPasswordChanged = {},
            onTogglePasswordVisibility = {},
            onToggleConfirmPasswordVisibility = {},
            onSubmit = {}
        )
    }
}
