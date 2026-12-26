package com.siam.siamo.presentation.components

import android.content.res.Configuration
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.siam.siamo.R
import com.siam.siamo.domain.model.AppLanguage
import com.siam.siamo.domain.model.AppThemeMode
import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.UserIdentity
import com.siam.siamo.domain.model.Username
import com.siam.siamo.presentation.settings.SettingsDivider
import com.siam.siamo.presentation.settings.SettingsNavigationRow
import com.siam.siamo.presentation.settings.SettingsRoute
import com.siam.siamo.presentation.settings.SettingsSectionCard
import com.siam.siamo.ui.theme.SiamoTheme
import kotlinx.coroutines.delay
import java.io.File

private enum class CopiedField {
    USERNAME,
    SIAMO_ID
}

/**
 * Complete SIAMO Profile & Settings hub combining:
 * - Local profile photo selection & preview (official SIAMO emblem fallback)
 * - Profile completion progress
 * - Identity card (Display name, `@username` copy/edit, permanent `SIAMO ID` with lock & copy)
 * - Settings hub rows (Account, Privacy & Security, Language, Appearance, Backup, Storage, Help)
 * - Separate Logout and Delete Account triggers
 */
@Composable
fun SiamoProfileContent(
    appName: String,
    packageName: String,
    versionLabel: String,
    identity: UserIdentity?,
    localPhotoPath: String?,
    selectedLanguage: AppLanguage,
    selectedTheme: AppThemeMode,
    onPickPhotoClick: () -> Unit,
    onRemovePhotoClick: () -> Unit,
    onEditDisplayNameClick: () -> Unit,
    onEditUsernameClick: () -> Unit,
    onOpenSettingsRoute: (SettingsRoute) -> Unit,
    onLogoutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold
    val clipboardManager = LocalClipboardManager.current

    var copiedField by remember { mutableStateOf<CopiedField?>(null) }

    LaunchedEffect(copiedField) {
        if (copiedField != null) {
            delay(1800)
            copiedField = null
        }
    }

    val decodedBitmap = remember(localPhotoPath) {
        if (!localPhotoPath.isNullOrBlank()) {
            val file = File(localPhotoPath)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
        } else {
            null
        }
    }

    val completedSteps = listOf(
        decodedBitmap != null,
        !identity?.displayName.isNullOrBlank(),
        identity?.username != null,
        identity?.siamoId != null
    ).count { it }
    val completionPercent = (completedSteps * 100) / 4

    val displayNameText = identity?.displayName?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.profile_not_set_display_name)
    val usernameText = identity?.username?.formatted
        ?: stringResource(R.string.profile_not_set_username)
    val siamoIdText = identity?.siamoId?.value
        ?: stringResource(R.string.profile_not_assigned_id)

    val languageSummary = when (selectedLanguage) {
        AppLanguage.ENGLISH -> stringResource(R.string.language_english)
        AppLanguage.BANGLA -> stringResource(R.string.language_bangla)
    }
    val themeSummary = when (selectedTheme) {
        AppThemeMode.SYSTEM -> stringResource(R.string.appearance_system)
        AppThemeMode.LIGHT -> stringResource(R.string.appearance_light)
        AppThemeMode.DARK -> stringResource(R.string.appearance_dark)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Profile photo slot with camera picker badge
        Box(modifier = Modifier.size(104.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = gold.copy(alpha = 0.7f),
                        shape = CircleShape
                    )
                    .clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.profile_change_photo_cd),
                        onClick = onPickPhotoClick
                    )
            ) {
                if (decodedBitmap != null) {
                    Image(
                        bitmap = decodedBitmap,
                        contentDescription = stringResource(R.string.profile_change_photo_cd),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.siamo_logo),
                        contentDescription = stringResource(R.string.top_bar_logo_cd),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.profile_change_photo_cd),
                        onClick = onPickPhotoClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = SiamoIcons.Camera,
                    contentDescription = stringResource(R.string.profile_change_photo_cd),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (decodedBitmap != null) {
            TextButton(onClick = onRemovePhotoClick) {
                Text(
                    text = stringResource(R.string.profile_remove_photo),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Spacer(modifier = Modifier.height(spacing.md))
        }

        Text(
            text = identity?.displayName?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.profile_heading),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(spacing.xs))

        Text(
            text = identity?.username?.formatted ?: stringResource(R.string.profile_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = if (identity?.username != null) gold else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = spacing.md)
        )

        Spacer(modifier = Modifier.height(spacing.lg))

        // Profile completion presentation
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            Column(modifier = Modifier.padding(spacing.lg)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.profile_completion_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.profile_completion_value, completionPercent),
                        style = MaterialTheme.typography.labelMedium,
                        color = gold
                    )
                }
                Spacer(modifier = Modifier.height(spacing.sm))
                LinearProgressIndicator(
                    progress = { completionPercent / 100f },
                    color = gold,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        // Identity Card: Display Name, @username, Permanent SIAMO ID
        SettingsSectionCard(title = stringResource(R.string.profile_section_identity)) {
            IdentityFieldRow(
                label = stringResource(R.string.profile_label_display_name),
                value = displayNameText,
                isPlaceholder = identity?.displayName.isNullOrBlank(),
                trailingContent = {
                    SmallIconAction(
                        icon = SiamoIcons.Edit,
                        contentDescription = stringResource(R.string.profile_edit_display_name_cd),
                        onClick = onEditDisplayNameClick
                    )
                }
            )

            SettingsDivider()

            IdentityFieldRow(
                label = stringResource(R.string.profile_label_username),
                value = usernameText,
                isPlaceholder = identity?.username == null,
                trailingContent = {
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        if (identity?.username != null) {
                            CopyIconAction(
                                isCopied = copiedField == CopiedField.USERNAME,
                                contentDescription = stringResource(R.string.profile_copy_username_cd),
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(identity.username.formatted))
                                    copiedField = CopiedField.USERNAME
                                }
                            )
                        }
                        SmallIconAction(
                            icon = SiamoIcons.Edit,
                            contentDescription = stringResource(R.string.profile_edit_username_cd),
                            onClick = onEditUsernameClick
                        )
                    }
                }
            )

            SettingsDivider()

            IdentityFieldRow(
                label = stringResource(R.string.profile_label_siamo_id),
                value = siamoIdText,
                isPlaceholder = identity == null,
                isMonospace = identity != null,
                labelBadge = {
                    Row(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = SiamoIcons.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = stringResource(R.string.profile_permanent_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                trailingContent = {
                    if (identity != null) {
                        CopyIconAction(
                            isCopied = copiedField == CopiedField.SIAMO_ID,
                            contentDescription = stringResource(R.string.profile_copy_id_cd),
                            onClick = {
                                clipboardManager.setText(AnnotatedString(identity.siamoId.value))
                                copiedField = CopiedField.SIAMO_ID
                            }
                        )
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        // Settings Hub
        SettingsSectionCard(title = stringResource(R.string.profile_section_settings)) {
            SettingsNavigationRow(
                icon = SiamoIcons.Profile,
                title = stringResource(R.string.settings_account_title),
                subtitle = stringResource(R.string.settings_account_subtitle),
                onClick = { onOpenSettingsRoute(SettingsRoute.ACCOUNT) }
            )
            SettingsDivider()
            SettingsNavigationRow(
                icon = SiamoIcons.Shield,
                title = stringResource(R.string.settings_privacy_title),
                subtitle = stringResource(R.string.settings_privacy_subtitle),
                onClick = { onOpenSettingsRoute(SettingsRoute.PRIVACY) }
            )
            SettingsDivider()
            SettingsNavigationRow(
                icon = SiamoIcons.Globe,
                title = stringResource(R.string.settings_language_title),
                subtitle = languageSummary,
                onClick = { onOpenSettingsRoute(SettingsRoute.LANGUAGE) }
            )
            SettingsDivider()
            SettingsNavigationRow(
                icon = SiamoIcons.Palette,
                title = stringResource(R.string.settings_appearance_title),
                subtitle = themeSummary,
                onClick = { onOpenSettingsRoute(SettingsRoute.APPEARANCE) }
            )
            SettingsDivider()
            SettingsNavigationRow(
                icon = SiamoIcons.Cloud,
                title = stringResource(R.string.settings_backup_title),
                subtitle = stringResource(R.string.settings_backup_subtitle),
                onClick = { onOpenSettingsRoute(SettingsRoute.BACKUP) }
            )
            SettingsDivider()
            SettingsNavigationRow(
                icon = SiamoIcons.Storage,
                title = stringResource(R.string.settings_storage_title),
                subtitle = stringResource(R.string.settings_storage_subtitle),
                onClick = { onOpenSettingsRoute(SettingsRoute.STORAGE) }
            )
            SettingsDivider()
            SettingsNavigationRow(
                icon = SiamoIcons.Help,
                title = stringResource(R.string.settings_help_title),
                subtitle = stringResource(R.string.settings_help_subtitle),
                onClick = { onOpenSettingsRoute(SettingsRoute.HELP) }
            )
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        // Session & Account Lifecycle (Logout separated from Delete Account)
        SettingsSectionCard(title = stringResource(R.string.profile_section_app)) {
            SettingsNavigationRow(
                icon = SiamoIcons.Logout,
                title = stringResource(R.string.settings_logout_title),
                showChevron = false,
                onClick = onLogoutClick
            )
            SettingsDivider()
            SettingsNavigationRow(
                icon = SiamoIcons.Trash,
                title = stringResource(R.string.settings_delete_account_title),
                tint = MaterialTheme.colorScheme.error,
                iconTint = MaterialTheme.colorScheme.error,
                showChevron = false,
                onClick = onDeleteAccountClick
            )
        }

        Spacer(modifier = Modifier.height(spacing.md))

        Text(
            text = "$appName · $versionLabel · $packageName",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun IdentityFieldRow(
    label: String,
    value: String,
    isPlaceholder: Boolean,
    isMonospace: Boolean = false,
    labelBadge: (@Composable () -> Unit)? = null,
    trailingContent: @Composable () -> Unit
) {
    val spacing = SiamoTheme.spacing

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                labelBadge?.invoke()
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = if (isMonospace) {
                    MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace)
                } else {
                    MaterialTheme.typography.bodyLarge
                },
                color = if (isPlaceholder) {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(spacing.sm))
        trailingContent()
    }
}

@Composable
private fun CopyIconAction(
    isCopied: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    val gold = SiamoTheme.extendedColors.royalGold
    val label = if (isCopied) stringResource(R.string.profile_copied_feedback) else contentDescription

    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(
                width = 1.dp,
                color = if (isCopied) gold else MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape
            )
            .clickable(
                role = Role.Button,
                onClickLabel = label,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = isCopied,
            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
            label = "copyIconState"
        ) { copied ->
            Icon(
                imageVector = if (copied) SiamoIcons.Check else SiamoIcons.Copy,
                contentDescription = label,
                tint = if (copied) gold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SmallIconAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .clickable(
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Preview(showBackground = true, name = "Profile Hub Light")
@Composable
private fun ProfileHubLightPreview() {
    SiamoTheme(darkTheme = false) {
        SiamoProfileContent(
            appName = "SIAMO",
            packageName = "com.siam.siamo",
            versionLabel = "v1.0.0 (1)",
            identity = UserIdentity(
                siamoId = SiamoId("SM-94K2-7Q1X"),
                username = Username("siam_official"),
                displayName = "Siam"
            ),
            localPhotoPath = null,
            selectedLanguage = AppLanguage.ENGLISH,
            selectedTheme = AppThemeMode.LIGHT,
            onPickPhotoClick = {},
            onRemovePhotoClick = {},
            onEditDisplayNameClick = {},
            onEditUsernameClick = {},
            onOpenSettingsRoute = {},
            onLogoutClick = {},
            onDeleteAccountClick = {},
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Profile Hub Dark")
@Composable
private fun ProfileHubDarkPreview() {
    SiamoTheme(darkTheme = true) {
        SiamoProfileContent(
            appName = "SIAMO",
            packageName = "com.siam.siamo",
            versionLabel = "v1.0.0 (1)",
            identity = UserIdentity(
                siamoId = SiamoId("SM-94K2-7Q1X"),
                username = Username("siam_official"),
                displayName = "Siam"
            ),
            localPhotoPath = null,
            selectedLanguage = AppLanguage.ENGLISH,
            selectedTheme = AppThemeMode.DARK,
            onPickPhotoClick = {},
            onRemovePhotoClick = {},
            onEditDisplayNameClick = {},
            onEditUsernameClick = {},
            onOpenSettingsRoute = {},
            onLogoutClick = {},
            onDeleteAccountClick = {},
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}
