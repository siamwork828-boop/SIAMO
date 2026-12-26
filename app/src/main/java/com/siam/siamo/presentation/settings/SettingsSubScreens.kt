package com.siam.siamo.presentation.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.siam.siamo.R
import com.siam.siamo.domain.model.AppLanguage
import com.siam.siamo.domain.model.AppThemeMode
import com.siam.siamo.domain.model.AuthUser
import com.siam.siamo.domain.model.BackupStatus
import com.siam.siamo.domain.model.BackupSummary
import com.siam.siamo.domain.model.LockTimeout
import com.siam.siamo.domain.model.OnlineVisibility
import com.siam.siamo.domain.model.PrivacySettings
import com.siam.siamo.domain.model.PrivacyVisibility
import com.siam.siamo.domain.model.StorageBreakdown
import com.siam.siamo.domain.model.UserIdentity
import com.siam.siamo.ui.theme.SiamoTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun AccountInfoScreen(
    identity: UserIdentity?,
    authUser: AuthUser? = null,
    onBack: () -> Unit
) {
    val spacing = SiamoTheme.spacing
    val unavailable = stringResource(R.string.account_data_unavailable)
    val isSignedIn = authUser != null || identity != null
    val createdLabel = authUser?.createdAtTimestampMillis?.let { millis ->
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            .withZone(ZoneId.systemDefault())
            .format(Instant.ofEpochMilli(millis))
    }

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = spacing.xl)) {
        SettingsSubHeader(title = stringResource(R.string.settings_account_title), onBack = onBack)

        SettingsSectionCard(title = stringResource(R.string.settings_account_title)) {
            SettingsValueRow(
                label = stringResource(R.string.account_status_label),
                value = stringResource(
                    if (isSignedIn) R.string.account_status_active
                    else R.string.account_status_not_signed_in
                ),
                isUnavailable = !isSignedIn
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.account_email_label),
                value = authUser?.email ?: unavailable,
                isUnavailable = authUser?.email == null
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.account_created_label),
                value = createdLabel ?: unavailable,
                isUnavailable = createdLabel == null
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.account_phone_label),
                value = unavailable,
                isUnavailable = true
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.profile_label_siamo_id),
                value = identity?.siamoId?.value ?: stringResource(R.string.profile_not_assigned_id),
                isUnavailable = identity == null
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.profile_label_username),
                value = identity?.username?.formatted ?: stringResource(R.string.profile_not_set_username),
                isUnavailable = identity?.username == null
            )
        }

        Spacer(modifier = Modifier.height(spacing.md))
        Text(
            text = stringResource(R.string.account_honest_notice),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = spacing.xs)
        )
    }
}

private enum class PrivacyPicker {
    LAST_SEEN, ONLINE, PHOTO, ABOUT, STATUS, TIMEOUT
}

@Composable
fun PrivacySecurityScreen(
    privacy: PrivacySettings,
    isBiometricSupported: Boolean,
    onLastSeenChange: (PrivacyVisibility) -> Unit,
    onOnlineChange: (OnlineVisibility) -> Unit,
    onPhotoChange: (PrivacyVisibility) -> Unit,
    onAboutChange: (PrivacyVisibility) -> Unit,
    onStatusChange: (PrivacyVisibility) -> Unit,
    onReadReceiptsChange: (Boolean) -> Unit,
    onAppLockChange: (Boolean) -> Unit,
    onBiometricChange: (Boolean) -> Unit,
    onTimeoutChange: (LockTimeout) -> Unit,
    onBack: () -> Unit
) {
    val spacing = SiamoTheme.spacing
    var activePicker by remember { mutableStateOf<PrivacyPicker?>(null) }

    val everyoneLabel = stringResource(R.string.privacy_opt_everyone)
    val contactsLabel = stringResource(R.string.privacy_opt_contacts)
    val nobodyLabel = stringResource(R.string.privacy_opt_nobody)
    val sameAsLastSeenLabel = stringResource(R.string.privacy_opt_same_as_last_seen)

    fun PrivacyVisibility.label(): String = when (this) {
        PrivacyVisibility.EVERYONE -> everyoneLabel
        PrivacyVisibility.MY_CONTACTS -> contactsLabel
        PrivacyVisibility.NOBODY -> nobodyLabel
    }

    val immediateLabel = stringResource(R.string.lock_timeout_immediately)
    val oneMinLabel = stringResource(R.string.lock_timeout_one_min)
    val fiveMinLabel = stringResource(R.string.lock_timeout_five_min)
    val fifteenMinLabel = stringResource(R.string.lock_timeout_fifteen_min)

    fun LockTimeout.label(): String = when (this) {
        LockTimeout.IMMEDIATELY -> immediateLabel
        LockTimeout.ONE_MINUTE -> oneMinLabel
        LockTimeout.FIVE_MINUTES -> fiveMinLabel
        LockTimeout.FIFTEEN_MINUTES -> fifteenMinLabel
    }

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = spacing.xl)) {
        SettingsSubHeader(title = stringResource(R.string.settings_privacy_title), onBack = onBack)

        SettingsSectionCard(title = stringResource(R.string.privacy_section_visibility)) {
            SettingsValueRow(
                label = stringResource(R.string.privacy_last_seen),
                value = privacy.lastSeenVisibility.label(),
                onClick = { activePicker = PrivacyPicker.LAST_SEEN }
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.privacy_online_status),
                value = if (privacy.onlineVisibility == OnlineVisibility.EVERYONE) everyoneLabel else sameAsLastSeenLabel,
                onClick = { activePicker = PrivacyPicker.ONLINE }
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.privacy_profile_photo),
                value = privacy.profilePhotoVisibility.label(),
                onClick = { activePicker = PrivacyPicker.PHOTO }
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.privacy_about),
                value = privacy.aboutVisibility.label(),
                onClick = { activePicker = PrivacyPicker.ABOUT }
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.privacy_status),
                value = privacy.statusPrivacy.label(),
                onClick = { activePicker = PrivacyPicker.STATUS }
            )
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        SettingsSectionCard(title = stringResource(R.string.privacy_section_activity)) {
            SettingsToggleRow(
                title = stringResource(R.string.privacy_read_receipts),
                subtitle = stringResource(R.string.privacy_read_receipts_desc),
                checked = privacy.readReceiptsEnabled,
                onCheckedChange = onReadReceiptsChange
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.privacy_blocked_users),
                value = stringResource(R.string.privacy_blocked_users_desc),
                isUnavailable = true
            )
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        SettingsSectionCard(title = stringResource(R.string.privacy_section_security)) {
            SettingsToggleRow(
                title = stringResource(R.string.privacy_app_lock),
                subtitle = stringResource(R.string.privacy_app_lock_pending),
                checked = false,
                enabled = false,
                onCheckedChange = onAppLockChange
            )
            SettingsDivider()
            SettingsToggleRow(
                title = stringResource(R.string.privacy_biometric),
                subtitle = if (isBiometricSupported) {
                    stringResource(R.string.privacy_app_lock_pending)
                } else {
                    stringResource(R.string.privacy_biometric_unavailable)
                },
                checked = false,
                enabled = false,
                onCheckedChange = onBiometricChange
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.privacy_lock_timeout),
                value = privacy.lockTimeout.label(),
                isUnavailable = true,
                onClick = null
            )
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        SettingsSectionCard(title = stringResource(R.string.privacy_section_sessions)) {
            SettingsValueRow(
                label = stringResource(R.string.privacy_active_devices),
                value = stringResource(R.string.privacy_active_devices_desc),
                isUnavailable = true
            )
        }
    }

    val standardOptions = listOf(
        PrivacyVisibility.EVERYONE to everyoneLabel,
        PrivacyVisibility.MY_CONTACTS to contactsLabel,
        PrivacyVisibility.NOBODY to nobodyLabel
    )

    when (activePicker) {
        PrivacyPicker.LAST_SEEN -> SelectionDialog(
            title = stringResource(R.string.privacy_last_seen),
            options = standardOptions,
            selected = privacy.lastSeenVisibility,
            onSelect = onLastSeenChange,
            onDismiss = { activePicker = null }
        )
        PrivacyPicker.ONLINE -> SelectionDialog(
            title = stringResource(R.string.privacy_online_status),
            options = listOf(
                OnlineVisibility.EVERYONE to everyoneLabel,
                OnlineVisibility.SAME_AS_LAST_SEEN to sameAsLastSeenLabel
            ),
            selected = privacy.onlineVisibility,
            onSelect = onOnlineChange,
            onDismiss = { activePicker = null }
        )
        PrivacyPicker.PHOTO -> SelectionDialog(
            title = stringResource(R.string.privacy_profile_photo),
            options = standardOptions,
            selected = privacy.profilePhotoVisibility,
            onSelect = onPhotoChange,
            onDismiss = { activePicker = null }
        )
        PrivacyPicker.ABOUT -> SelectionDialog(
            title = stringResource(R.string.privacy_about),
            options = standardOptions,
            selected = privacy.aboutVisibility,
            onSelect = onAboutChange,
            onDismiss = { activePicker = null }
        )
        PrivacyPicker.STATUS -> SelectionDialog(
            title = stringResource(R.string.privacy_status),
            options = listOf(
                PrivacyVisibility.MY_CONTACTS to contactsLabel,
                PrivacyVisibility.NOBODY to nobodyLabel
            ),
            selected = privacy.statusPrivacy,
            onSelect = onStatusChange,
            onDismiss = { activePicker = null }
        )
        PrivacyPicker.TIMEOUT -> SelectionDialog(
            title = stringResource(R.string.privacy_lock_timeout),
            options = listOf(
                LockTimeout.IMMEDIATELY to immediateLabel,
                LockTimeout.ONE_MINUTE to oneMinLabel,
                LockTimeout.FIVE_MINUTES to fiveMinLabel,
                LockTimeout.FIFTEEN_MINUTES to fifteenMinLabel
            ),
            selected = privacy.lockTimeout,
            onSelect = onTimeoutChange,
            onDismiss = { activePicker = null }
        )
        null -> Unit
    }
}

@Composable
fun LanguageSettingsScreen(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = spacing.xl)) {
        SettingsSubHeader(title = stringResource(R.string.settings_language_title), onBack = onBack)

        SettingsSectionCard(title = stringResource(R.string.language_heading)) {
            val items = listOf(
                Triple(
                    AppLanguage.ENGLISH,
                    stringResource(R.string.language_english),
                    stringResource(R.string.language_english_sub)
                ),
                Triple(
                    AppLanguage.BANGLA,
                    stringResource(R.string.language_bangla),
                    stringResource(R.string.language_bangla_sub)
                )
            )
            items.forEachIndexed { index, (lang, title, sub) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onSelectLanguage(lang) }
                        .padding(vertical = spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = lang == selectedLanguage,
                        onClick = { onSelectLanguage(lang) },
                        colors = RadioButtonDefaults.colors(selectedColor = gold)
                    )
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (index < items.lastIndex) SettingsDivider()
            }
        }

        Spacer(modifier = Modifier.height(spacing.md))
        Text(
            text = stringResource(R.string.language_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = spacing.xs)
        )
    }
}

@Composable
fun AppearanceSettingsScreen(
    selectedTheme: AppThemeMode,
    onSelectTheme: (AppThemeMode) -> Unit,
    onBack: () -> Unit
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = spacing.xl)) {
        SettingsSubHeader(title = stringResource(R.string.settings_appearance_title), onBack = onBack)

        SettingsSectionCard(title = stringResource(R.string.appearance_heading)) {
            val items = listOf(
                Triple(
                    AppThemeMode.SYSTEM,
                    stringResource(R.string.appearance_system),
                    stringResource(R.string.appearance_system_desc)
                ),
                Triple(
                    AppThemeMode.LIGHT,
                    stringResource(R.string.appearance_light),
                    stringResource(R.string.appearance_light_desc)
                ),
                Triple(
                    AppThemeMode.DARK,
                    stringResource(R.string.appearance_dark),
                    stringResource(R.string.appearance_dark_desc)
                )
            )
            items.forEachIndexed { index, (mode, title, desc) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onSelectTheme(mode) }
                        .padding(vertical = spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = mode == selectedTheme,
                        onClick = { onSelectTheme(mode) },
                        colors = RadioButtonDefaults.colors(selectedColor = gold)
                    )
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (index < items.lastIndex) SettingsDivider()
            }
        }
    }
}

@Composable
fun BackupRestoreScreen(
    summary: BackupSummary,
    onBack: () -> Unit
) {
    val spacing = SiamoTheme.spacing
    val noneYet = stringResource(R.string.backup_none_yet)
    val statusText = when (summary.status) {
        BackupStatus.NOT_CONFIGURED -> stringResource(R.string.backup_status_not_configured)
        BackupStatus.IDLE -> stringResource(R.string.backup_none_yet)
        BackupStatus.IN_PROGRESS -> stringResource(R.string.backup_status_not_configured)
        BackupStatus.FAILED -> stringResource(R.string.backup_status_not_configured)
    }

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = spacing.xl)) {
        SettingsSubHeader(title = stringResource(R.string.settings_backup_title), onBack = onBack)

        SettingsSectionCard(title = stringResource(R.string.settings_backup_title)) {
            SettingsValueRow(
                label = stringResource(R.string.backup_status_label),
                value = statusText,
                isUnavailable = summary.status == BackupStatus.NOT_CONFIGURED
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.backup_last_time_label),
                value = summary.lastBackupTimestampMillis?.toString() ?: noneYet,
                isUnavailable = summary.lastBackupTimestampMillis == null
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.backup_size_label),
                value = summary.lastBackupSizeBytes?.let(::formatBytes) ?: noneYet,
                isUnavailable = summary.lastBackupSizeBytes == null
            )
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        SettingsSectionCard(title = stringResource(R.string.backup_local_title)) {
            Text(
                text = stringResource(R.string.backup_local_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(spacing.md))
            OutlinedButton(
                onClick = {},
                enabled = false,
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.backup_action_unavailable))
            }
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        SettingsSectionCard(title = stringResource(R.string.backup_drive_title)) {
            Text(
                text = stringResource(R.string.backup_drive_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = stringResource(R.string.backup_expired_rule),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = stringResource(R.string.backup_key_notice),
                style = MaterialTheme.typography.bodySmall,
                color = SiamoTheme.extendedColors.royalGold
            )
        }
    }
}

@Composable
fun StorageManagementScreen(
    breakdown: StorageBreakdown,
    isMeasuring: Boolean,
    onRefresh: () -> Unit,
    onClearCacheClick: () -> Unit,
    onBack: () -> Unit
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold
    val total = breakdown.totalBytes.coerceAtLeast(1L).toFloat()

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = spacing.xl)) {
        SettingsSubHeader(title = stringResource(R.string.settings_storage_title), onBack = onBack)

        SettingsSectionCard(title = stringResource(R.string.storage_total_label)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatBytes(breakdown.totalBytes),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isMeasuring) {
                    CircularProgressIndicator(strokeWidth = 2.dp, color = gold)
                } else {
                    TextButton(onClick = onRefresh) {
                        Text(text = stringResource(R.string.storage_refresh))
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            LinearProgressIndicator(
                progress = { (breakdown.mediaBytes / total).coerceIn(0f, 1f) },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
            )

            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.storage_media_label),
                value = formatBytes(breakdown.mediaBytes)
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.storage_cache_label),
                value = formatBytes(breakdown.cacheBytes)
            )
            SettingsDivider()
            SettingsValueRow(
                label = stringResource(R.string.storage_other_label),
                value = formatBytes(breakdown.otherBytes)
            )
            Spacer(modifier = Modifier.height(spacing.lg))
            OutlinedButton(
                onClick = onClearCacheClick,
                enabled = !isMeasuring && breakdown.cacheBytes > 0L,
                shape = MaterialTheme.shapes.extraLarge,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.storage_clear_cache_action))
            }
        }
    }
}

@Composable
fun HelpAboutScreen(
    appName: String,
    packageName: String,
    versionLabel: String,
    onBack: () -> Unit
) {
    val spacing = SiamoTheme.spacing
    val faqs = listOf(
        stringResource(R.string.help_faq_q1) to stringResource(R.string.help_faq_a1),
        stringResource(R.string.help_faq_q2) to stringResource(R.string.help_faq_a2),
        stringResource(R.string.help_faq_q3) to stringResource(R.string.help_faq_a3)
    )

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = spacing.xl)) {
        SettingsSubHeader(title = stringResource(R.string.settings_help_title), onBack = onBack)

        SettingsSectionCard(title = stringResource(R.string.help_about_siamo_title)) {
            Text(
                text = stringResource(R.string.help_about_siamo_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SettingsDivider()
            SettingsValueRow(label = stringResource(R.string.profile_label_name), value = appName)
            SettingsDivider()
            SettingsValueRow(label = stringResource(R.string.profile_label_package), value = packageName)
            SettingsDivider()
            SettingsValueRow(label = stringResource(R.string.profile_label_version), value = versionLabel)
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        SettingsSectionCard(title = stringResource(R.string.help_faq_title)) {
            faqs.forEachIndexed { index, (question, answer) ->
                var expanded by remember { mutableStateOf(false) }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { expanded = !expanded }
                        .padding(vertical = spacing.xs)
                ) {
                    Text(
                        text = question,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    AnimatedVisibility(
                        visible = expanded,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Text(
                            text = answer,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = spacing.xs)
                        )
                    }
                }
                if (index < faqs.lastIndex) SettingsDivider()
            }
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        SettingsSectionCard(title = stringResource(R.string.help_contact_title)) {
            Text(
                text = stringResource(R.string.help_contact_unavailable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SettingsDivider()
            Text(
                text = stringResource(R.string.help_legal_unavailable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
