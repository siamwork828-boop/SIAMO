package com.siam.siamo.presentation.home

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.siam.siamo.R
import com.siam.siamo.SiamoApplication
import com.siam.siamo.domain.model.AppLanguage
import com.siam.siamo.domain.model.AppThemeMode
import com.siam.siamo.domain.model.AuthUser
import com.siam.siamo.domain.model.LockTimeout
import com.siam.siamo.domain.model.OnlineVisibility
import com.siam.siamo.domain.model.PrivacyVisibility
import com.siam.siamo.presentation.calls.CallsScreen
import com.siam.siamo.presentation.calls.CallsUiState
import com.siam.siamo.presentation.chat.ChatListScreen
import com.siam.siamo.presentation.chat.ChatListUiState
import com.siam.siamo.presentation.chat.ChatRoutes
import com.siam.siamo.presentation.chat.ConversationScreen
import com.siam.siamo.presentation.chat.ConversationViewModel
import com.siam.siamo.presentation.chat.NewChatScreen
import com.siam.siamo.presentation.chat.NewChatViewModel
import com.siam.siamo.presentation.components.EditDisplayNameDialog
import com.siam.siamo.presentation.components.EditUsernameDialog
import com.siam.siamo.presentation.components.SiamoBottomNavBar
import com.siam.siamo.presentation.components.SiamoNavigationRail
import com.siam.siamo.presentation.components.SiamoProfileContent
import com.siam.siamo.presentation.components.SiamoSearchBar
import com.siam.siamo.presentation.components.SiamoTopBar
import com.siam.siamo.presentation.settings.AccountInfoScreen
import com.siam.siamo.presentation.settings.AppearanceSettingsScreen
import com.siam.siamo.presentation.settings.BackupRestoreScreen
import com.siam.siamo.presentation.settings.HelpAboutScreen
import com.siam.siamo.presentation.settings.LanguageSettingsScreen
import com.siam.siamo.presentation.settings.PrivacySecurityScreen
import com.siam.siamo.presentation.settings.SettingsRoute
import com.siam.siamo.presentation.settings.SettingsUiState
import com.siam.siamo.presentation.settings.StatusFeedback
import com.siam.siamo.presentation.settings.StorageManagementScreen
import com.siam.siamo.presentation.settings.formatBytes
import com.siam.siamo.presentation.status.StatusScreen
import com.siam.siamo.presentation.status.StatusUiState
import com.siam.siamo.ui.theme.SiamoTheme

/**
 * Primary responsive SIAMO Home shell using AndroidX Navigation Compose with
 * back stack & saved state. Top-level destinations share navigation chrome;
 * focused chat sub-routes (`NewChatScreen`, `ConversationScreen`) render full screen.
 */
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    settingsState: SettingsUiState,
    chatListState: ChatListUiState,
    callsState: CallsUiState,
    statusState: StatusUiState,
    authUser: AuthUser? = null,
    onDestinationSelected: (HomeDestination) -> Unit,
    onChatSearchChanged: (String) -> Unit,
    onChatSearchCleared: () -> Unit,
    onCallsSearchChanged: (String) -> Unit,
    onCallsSearchCleared: () -> Unit,
    onStatusSearchChanged: (String) -> Unit,
    onStatusSearchCleared: () -> Unit,
    onChatRetry: () -> Unit = {},
    onEditDisplayNameClick: () -> Unit = {},
    onDismissEditDisplayName: () -> Unit = {},
    onDraftDisplayNameChanged: (String) -> Unit = {},
    onSaveDisplayName: () -> Unit = {},
    onEditUsernameClick: () -> Unit = {},
    onDismissEditUsername: () -> Unit = {},
    onDraftUsernameChanged: (String) -> Unit = {},
    onCheckUsernameAvailability: () -> Unit = {},
    onSaveUsername: () -> Unit = {},
    onPickPhotoClick: () -> Unit = {},
    onRemovePhotoClick: () -> Unit = {},
    onOpenSettingsRoute: (SettingsRoute) -> Unit = {},
    onSettingsBack: () -> Unit = {},
    onLanguageSelected: (AppLanguage) -> Unit = {},
    onThemeSelected: (AppThemeMode) -> Unit = {},
    onLastSeenChange: (PrivacyVisibility) -> Unit = {},
    onOnlineChange: (OnlineVisibility) -> Unit = {},
    onPhotoPrivacyChange: (PrivacyVisibility) -> Unit = {},
    onAboutPrivacyChange: (PrivacyVisibility) -> Unit = {},
    onStatusPrivacyChange: (PrivacyVisibility) -> Unit = {},
    onReadReceiptsChange: (Boolean) -> Unit = {},
    onAppLockChange: (Boolean) -> Unit = {},
    onBiometricChange: (Boolean) -> Unit = {},
    onLockTimeoutChange: (LockTimeout) -> Unit = {},
    onRefreshStorage: () -> Unit = {},
    onClearCacheClick: () -> Unit = {},
    onDismissClearCacheDialog: () -> Unit = {},
    onConfirmClearCache: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onDismissLogoutDialog: () -> Unit = {},
    onConfirmLogout: () -> Unit = {},
    onDeleteAccountClick: () -> Unit = {},
    onDismissDeleteAccountDialog: () -> Unit = {},
    onConfirmDeleteAccount: () -> Unit = {},
    onDismissStatusMessage: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val spacing = SiamoTheme.spacing
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevelRoute = currentRoute == null || HomeDestination.entries.any { it.route == currentRoute }
    val currentDestination = HomeDestination.fromRoute(currentRoute)

    val navigateTo: (HomeDestination) -> Unit = { destination ->
        onDestinationSelected(destination)
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val resolvedMessage = when (val msg = settingsState.statusMessage) {
        is StatusFeedback.CacheCleared -> stringResource(
            R.string.storage_clear_cache_success,
            formatBytes(msg.freedBytes)
        )
        StatusFeedback.PhotoSaved -> stringResource(R.string.profile_photo_saved)
        StatusFeedback.PhotoError -> stringResource(R.string.profile_photo_error)
        StatusFeedback.LoggedOut -> stringResource(R.string.logout_success)
        StatusFeedback.DeleteAccountUnavailable -> stringResource(R.string.delete_account_unavailable)
        StatusFeedback.BiometricUnavailable -> stringResource(R.string.privacy_biometric_unavailable)
        null -> null
    }

    LaunchedEffect(resolvedMessage) {
        if (resolvedMessage != null) {
            snackbarHostState.showSnackbar(resolvedMessage)
            onDismissStatusMessage()
        }
    }

    val activeSearchQuery = when (currentDestination) {
        HomeDestination.CHATS -> chatListState.searchQuery
        HomeDestination.CALLS -> callsState.searchQuery
        HomeDestination.STATUS -> statusState.searchQuery
        HomeDestination.PROFILE -> ""
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isTopLevelRoute && !useNavigationRail) {
                    SiamoBottomNavBar(
                        selectedDestination = currentDestination,
                        onDestinationSelected = navigateTo
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (isTopLevelRoute) Modifier.padding(innerPadding) else Modifier)
            ) {
                if (isTopLevelRoute && useNavigationRail) {
                    SiamoNavigationRail(
                        selectedDestination = currentDestination,
                        onDestinationSelected = navigateTo
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .then(if (isTopLevelRoute && useNavigationRail) Modifier.statusBarsPadding() else Modifier),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (isTopLevelRoute) {
                                    Modifier
                                        .widthIn(max = 640.dp)
                                        .padding(horizontal = spacing.xl)
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        if (isTopLevelRoute) {
                            SiamoTopBar(
                                appName = uiState.appName,
                                subtitle = stringResource(currentDestination.subtitleRes),
                                isProfileSelected = currentDestination == HomeDestination.PROFILE,
                                onProfileClick = { navigateTo(HomeDestination.PROFILE) }
                            )

                            val searchPlaceholderRes = currentDestination.searchPlaceholderRes
                            AnimatedVisibility(
                                visible = searchPlaceholderRes != null,
                                enter = fadeIn(tween(200)) + expandVertically(tween(200)),
                                exit = fadeOut(tween(150)) + shrinkVertically(tween(180))
                            ) {
                                Column {
                                    Spacer(modifier = Modifier.height(spacing.xs))
                                    SiamoSearchBar(
                                        query = activeSearchQuery,
                                        placeholder = stringResource(
                                            searchPlaceholderRes ?: R.string.search_placeholder_chats
                                        ),
                                        onQueryChange = { query ->
                                            when (currentDestination) {
                                                HomeDestination.CHATS -> onChatSearchChanged(query)
                                                HomeDestination.CALLS -> onCallsSearchChanged(query)
                                                HomeDestination.STATUS -> onStatusSearchChanged(query)
                                                HomeDestination.PROFILE -> Unit
                                            }
                                        },
                                        onClearClick = {
                                            when (currentDestination) {
                                                HomeDestination.CHATS -> onChatSearchCleared()
                                                HomeDestination.CALLS -> onCallsSearchCleared()
                                                HomeDestination.STATUS -> onStatusSearchCleared()
                                                HomeDestination.PROFILE -> Unit
                                            }
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(spacing.md))
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = HomeDestination.CHATS.route,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            enterTransition = {
                                fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 20 }
                            },
                            exitTransition = {
                                fadeOut(tween(150))
                            },
                            popEnterTransition = {
                                fadeIn(tween(220))
                            },
                            popExitTransition = {
                                fadeOut(tween(150)) + slideOutVertically(tween(150)) { it / 24 }
                            }
                        ) {
                            composable(HomeDestination.CHATS.route) {
                                ChatListScreen(
                                    uiState = chatListState,
                                    onClearSearch = onChatSearchCleared,
                                    onNewChatClick = { navController.navigate(ChatRoutes.NEW_CHAT) },
                                    onConversationClick = { conversationId ->
                                        navController.navigate(ChatRoutes.conversation(conversationId))
                                    },
                                    onRetry = onChatRetry
                                )
                            }

                            composable(
                                route = ChatRoutes.NEW_CHAT,
                                enterTransition = { slideInHorizontally(tween(240)) { it / 3 } + fadeIn(tween(200)) },
                                popExitTransition = { slideOutHorizontally(tween(200)) { it / 3 } + fadeOut(tween(160)) }
                            ) {
                                val vm: NewChatViewModel = viewModel(factory = NewChatViewModel.factory())
                                val state by vm.uiState.collectAsStateWithLifecycle()
                                NewChatScreen(
                                    uiState = state,
                                    onBack = { navController.popBackStack() },
                                    onModeChanged = vm::onModeChanged,
                                    onQueryChanged = vm::onQueryChanged,
                                    onFindUser = vm::onFindUser
                                )
                            }

                            composable(
                                route = ChatRoutes.CONVERSATION_PATTERN,
                                arguments = listOf(
                                    navArgument(ChatRoutes.ARG_CONVERSATION_ID) { type = NavType.StringType }
                                ),
                                enterTransition = { slideInHorizontally(tween(240)) { it / 3 } + fadeIn(tween(200)) },
                                popExitTransition = { slideOutHorizontally(tween(200)) { it / 3 } + fadeOut(tween(160)) }
                            ) { entry ->
                                val conversationId = entry.arguments?.getString(ChatRoutes.ARG_CONVERSATION_ID).orEmpty()
                                val appContainer = (LocalContext.current.applicationContext as SiamoApplication).appContainer
                                val vm: ConversationViewModel = viewModel(
                                    factory = ConversationViewModel.factory(
                                        conversationId = conversationId,
                                        observeUserIdentityUseCase = appContainer.observeUserIdentityUseCase,
                                        observeMessagesUseCase = appContainer.observeMessagesUseCase,
                                        sendMessageUseCase = appContainer.sendMessageUseCase,
                                        replyToMessageUseCase = appContainer.replyToMessageUseCase
                                    )
                                )
                                val state by vm.uiState.collectAsStateWithLifecycle()
                                ConversationScreen(
                                    uiState = state,
                                    onBack = { navController.popBackStack() },
                                    onDraftChanged = vm::onDraftChanged,
                                    onSendClick = vm::onSendClick,
                                    onInsertEmoji = vm::onInsertEmoji,
                                    onToggleEmojiPicker = vm::onToggleEmojiPicker,
                                    onOpenAttachmentSheet = vm::onOpenAttachmentSheet,
                                    onDismissAttachmentSheet = vm::onDismissAttachmentSheet,
                                    onAttachmentOptionSelected = vm::onAttachmentOptionSelected,
                                    onVoiceClick = vm::onVoiceClick,
                                    onMessageLongPressed = vm::onMessageLongPressed,
                                    onDismissMessageActions = vm::onDismissMessageActions,
                                    onSelectReply = vm::onSelectReply,
                                    onCancelReply = vm::onCancelReply,
                                    onSelectForward = vm::onSelectForward,
                                    onRetry = vm::observeMessages,
                                    onDismissFeedback = vm::onDismissFeedback
                                )
                            }

                            composable(HomeDestination.CALLS.route) {
                                CallsScreen(
                                    uiState = callsState,
                                    onClearSearch = onCallsSearchCleared
                                )
                            }

                            composable(HomeDestination.STATUS.route) {
                                StatusScreen(
                                    uiState = statusState,
                                    onClearSearch = onStatusSearchCleared
                                )
                            }

                            composable(HomeDestination.PROFILE.route) {
                                AnimatedContent(
                                    targetState = settingsState.activeRoute,
                                    transitionSpec = {
                                        (fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 20 })
                                            .togetherWith(fadeOut(tween(140)))
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                    label = "profileSettingsRoute"
                                ) { route ->
                                    val profileScrollState = rememberScrollState()
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(profileScrollState)
                                    ) {
                                        when (route) {
                                            SettingsRoute.HUB -> SiamoProfileContent(
                                                appName = uiState.appName,
                                                packageName = uiState.packageName,
                                                versionLabel = uiState.versionLabel,
                                                identity = uiState.userIdentity,
                                                localPhotoPath = settingsState.settings.localProfilePhotoPath,
                                                selectedLanguage = settingsState.settings.language,
                                                selectedTheme = settingsState.settings.themeMode,
                                                onPickPhotoClick = onPickPhotoClick,
                                                onRemovePhotoClick = onRemovePhotoClick,
                                                onEditDisplayNameClick = onEditDisplayNameClick,
                                                onEditUsernameClick = onEditUsernameClick,
                                                onOpenSettingsRoute = onOpenSettingsRoute,
                                                onLogoutClick = onLogoutClick,
                                                onDeleteAccountClick = onDeleteAccountClick
                                            )

                                            SettingsRoute.ACCOUNT -> AccountInfoScreen(
                                                identity = uiState.userIdentity,
                                                authUser = authUser,
                                                onBack = onSettingsBack
                                            )

                                            SettingsRoute.PRIVACY -> PrivacySecurityScreen(
                                                privacy = settingsState.settings.privacy,
                                                isBiometricSupported = settingsState.isBiometricSupported,
                                                onLastSeenChange = onLastSeenChange,
                                                onOnlineChange = onOnlineChange,
                                                onPhotoChange = onPhotoPrivacyChange,
                                                onAboutChange = onAboutPrivacyChange,
                                                onStatusChange = onStatusPrivacyChange,
                                                onReadReceiptsChange = onReadReceiptsChange,
                                                onAppLockChange = onAppLockChange,
                                                onBiometricChange = onBiometricChange,
                                                onTimeoutChange = onLockTimeoutChange,
                                                onBack = onSettingsBack
                                            )

                                            SettingsRoute.LANGUAGE -> LanguageSettingsScreen(
                                                selectedLanguage = settingsState.settings.language,
                                                onSelectLanguage = onLanguageSelected,
                                                onBack = onSettingsBack
                                            )

                                            SettingsRoute.APPEARANCE -> AppearanceSettingsScreen(
                                                selectedTheme = settingsState.settings.themeMode,
                                                onSelectTheme = onThemeSelected,
                                                onBack = onSettingsBack
                                            )

                                            SettingsRoute.BACKUP -> BackupRestoreScreen(
                                                summary = settingsState.backupSummary,
                                                onBack = onSettingsBack
                                            )

                                            SettingsRoute.STORAGE -> StorageManagementScreen(
                                                breakdown = settingsState.storageBreakdown,
                                                isMeasuring = settingsState.isMeasuringStorage,
                                                onRefresh = onRefreshStorage,
                                                onClearCacheClick = onClearCacheClick,
                                                onBack = onSettingsBack
                                            )

                                            SettingsRoute.HELP -> HelpAboutScreen(
                                                appName = uiState.appName,
                                                packageName = uiState.packageName,
                                                versionLabel = uiState.versionLabel,
                                                onBack = onSettingsBack
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Identity dialogs
    if (uiState.isEditUsernameDialogVisible) {
        EditUsernameDialog(
            draftUsername = uiState.draftUsername,
            availability = uiState.usernameAvailability,
            isSubmitting = uiState.isUpdatingIdentity,
            onDraftChange = onDraftUsernameChanged,
            onCheckAvailability = onCheckUsernameAvailability,
            onSave = onSaveUsername,
            onDismiss = onDismissEditUsername
        )
    }

    if (uiState.isEditDisplayNameDialogVisible) {
        EditDisplayNameDialog(
            draftDisplayName = uiState.draftDisplayName,
            isInvalid = uiState.isDisplayNameInvalid,
            isBackendNotConnected = uiState.isDisplayNameBackendPending,
            onDraftChange = onDraftDisplayNameChanged,
            onSave = onSaveDisplayName,
            onDismiss = onDismissEditDisplayName
        )
    }

    // Storage & account lifecycle confirmation dialogs
    if (settingsState.isClearCacheDialogVisible) {
        AlertDialog(
            onDismissRequest = onDismissClearCacheDialog,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.storage_clear_cache_dialog_title)) },
            text = { Text(stringResource(R.string.storage_clear_cache_dialog_body)) },
            dismissButton = {
                TextButton(onClick = onDismissClearCacheDialog) {
                    Text(stringResource(R.string.profile_cancel))
                }
            },
            confirmButton = {
                TextButton(onClick = onConfirmClearCache) {
                    Text(stringResource(R.string.storage_clear_cache_action))
                }
            }
        )
    }

    if (settingsState.isLogoutDialogVisible) {
        AlertDialog(
            onDismissRequest = onDismissLogoutDialog,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.logout_dialog_title)) },
            text = { Text(stringResource(R.string.logout_dialog_body)) },
            dismissButton = {
                TextButton(onClick = onDismissLogoutDialog) {
                    Text(stringResource(R.string.profile_cancel))
                }
            },
            confirmButton = {
                TextButton(onClick = onConfirmLogout) {
                    Text(stringResource(R.string.logout_confirm))
                }
            }
        )
    }

    if (settingsState.isDeleteAccountDialogVisible) {
        AlertDialog(
            onDismissRequest = onDismissDeleteAccountDialog,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.delete_account_dialog_title)) },
            text = { Text(stringResource(R.string.delete_account_dialog_body)) },
            dismissButton = {
                TextButton(onClick = onDismissDeleteAccountDialog) {
                    Text(stringResource(R.string.profile_cancel))
                }
            },
            confirmButton = {
                TextButton(onClick = onConfirmDeleteAccount) {
                    Text(
                        text = stringResource(R.string.delete_account_confirm),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        )
    }
}

@Preview(showBackground = true, name = "Light - Chats")
@Composable
private fun HomeScreenLightPreview() {
    SiamoTheme(darkTheme = false) {
        HomeScreen(
            uiState = HomeUiState(
                appName = "SIAMO",
                versionLabel = "v1.0.0 (1)",
                packageName = "com.siam.siamo",
                selectedDestination = HomeDestination.CHATS
            ),
            settingsState = SettingsUiState(),
            chatListState = ChatListUiState(),
            callsState = CallsUiState(),
            statusState = StatusUiState(),
            onDestinationSelected = {},
            onChatSearchChanged = {},
            onChatSearchCleared = {},
            onCallsSearchChanged = {},
            onCallsSearchCleared = {},
            onStatusSearchChanged = {},
            onStatusSearchCleared = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark - Chats")
@Composable
private fun HomeScreenDarkPreview() {
    SiamoTheme(darkTheme = true) {
        HomeScreen(
            uiState = HomeUiState(
                appName = "SIAMO",
                versionLabel = "v1.0.0 (1)",
                packageName = "com.siam.siamo",
                selectedDestination = HomeDestination.CHATS
            ),
            settingsState = SettingsUiState(),
            chatListState = ChatListUiState(),
            callsState = CallsUiState(),
            statusState = StatusUiState(),
            onDestinationSelected = {},
            onChatSearchChanged = {},
            onChatSearchCleared = {},
            onCallsSearchChanged = {},
            onCallsSearchCleared = {},
            onStatusSearchChanged = {},
            onStatusSearchCleared = {}
        )
    }
}
