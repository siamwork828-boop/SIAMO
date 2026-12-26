package com.siam.siamo

import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.siam.siamo.core.locale.LocaleHelper
import com.siam.siamo.domain.model.AppThemeMode
import com.siam.siamo.presentation.auth.AuthLoadingScreen
import com.siam.siamo.presentation.auth.AuthScreen
import com.siam.siamo.presentation.auth.AuthViewModel
import com.siam.siamo.presentation.calls.CallsViewModel
import com.siam.siamo.presentation.chat.ChatListViewModel
import com.siam.siamo.presentation.home.HomeScreen
import com.siam.siamo.presentation.home.HomeViewModel
import com.siam.siamo.presentation.settings.SettingsViewModel
import com.siam.siamo.presentation.status.StatusViewModel
import com.siam.siamo.ui.theme.SiamoTheme

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels {
        val c = (application as SiamoApplication).appContainer
        AuthViewModel.factory(
            observeAuthStateUseCase = c.observeAuthStateUseCase,
            signInWithEmailUseCase = c.signInWithEmailUseCase,
            registerWithEmailUseCase = c.registerWithEmailUseCase,
            signOutUseCase = c.signOutUseCase
        )
    }

    private val homeViewModel: HomeViewModel by viewModels {
        val c = (application as SiamoApplication).appContainer
        HomeViewModel.factory(
            getAppInfoUseCase = c.getAppInfoUseCase,
            observeUserIdentityUseCase = c.observeUserIdentityUseCase,
            checkUsernameAvailabilityUseCase = c.checkUsernameAvailabilityUseCase,
            updateUsernameUseCase = c.updateUsernameUseCase,
            updateDisplayNameUseCase = c.updateDisplayNameUseCase
        )
    }

    private val settingsViewModel: SettingsViewModel by viewModels {
        val c = (application as SiamoApplication).appContainer
        SettingsViewModel.factory(
            settingsRepository = c.settingsRepository,
            storageRepository = c.storageRepository,
            backupRepository = c.backupRepository,
            profilePhotoStore = c.profilePhotoStore,
            isBiometricSupported = checkBiometricSupport()
        )
    }

    private val chatListViewModel: ChatListViewModel by viewModels {
        val c = (application as SiamoApplication).appContainer
        ChatListViewModel.factory(
            observeUserIdentityUseCase = c.observeUserIdentityUseCase,
            observeConversationsUseCase = c.observeConversationsUseCase,
            searchChatUseCase = c.searchChatUseCase
        )
    }

    private val callsViewModel: CallsViewModel by viewModels {
        CallsViewModel.factory()
    }

    private val statusViewModel: StatusViewModel by viewModels {
        StatusViewModel.factory()
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val authState by authViewModel.uiState.collectAsStateWithLifecycle()
            val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
            val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val chatListState by chatListViewModel.uiState.collectAsStateWithLifecycle()
            val callsState by callsViewModel.uiState.collectAsStateWithLifecycle()
            val statusState by statusViewModel.uiState.collectAsStateWithLifecycle()

            val darkTheme = when (settingsState.settings.themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            val photoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri ->
                if (uri != null) {
                    settingsViewModel.onProfilePhotoSelected(uri)
                }
            }

            SiamoTheme(darkTheme = darkTheme) {
                when {
                    authState.isCheckingSession -> AuthLoadingScreen()

                    authState.currentUser == null -> AuthScreen(
                        uiState = authState,
                        onModeChanged = authViewModel::onModeChanged,
                        onEmailChanged = authViewModel::onEmailChanged,
                        onPasswordChanged = authViewModel::onPasswordChanged,
                        onConfirmPasswordChanged = authViewModel::onConfirmPasswordChanged,
                        onTogglePasswordVisibility = authViewModel::onTogglePasswordVisibility,
                        onToggleConfirmPasswordVisibility = authViewModel::onToggleConfirmPasswordVisibility,
                        onSubmit = authViewModel::onSubmit
                    )

                    else -> HomeScreen(
                        uiState = uiState,
                        settingsState = settingsState,
                        chatListState = chatListState,
                        callsState = callsState,
                        statusState = statusState,
                        authUser = authState.currentUser,
                        onDestinationSelected = homeViewModel::onDestinationSelected,
                        onChatSearchChanged = chatListViewModel::onSearchQueryChanged,
                        onChatSearchCleared = chatListViewModel::onSearchCleared,
                        onCallsSearchChanged = callsViewModel::onSearchQueryChanged,
                        onCallsSearchCleared = callsViewModel::onSearchCleared,
                        onStatusSearchChanged = statusViewModel::onSearchQueryChanged,
                        onStatusSearchCleared = statusViewModel::onSearchCleared,
                        onChatRetry = chatListViewModel::onRetry,
                        onEditDisplayNameClick = homeViewModel::onOpenEditDisplayName,
                        onDismissEditDisplayName = homeViewModel::onDismissEditDisplayName,
                        onDraftDisplayNameChanged = homeViewModel::onDraftDisplayNameChanged,
                        onSaveDisplayName = homeViewModel::onSaveDisplayName,
                        onEditUsernameClick = homeViewModel::onOpenEditUsername,
                        onDismissEditUsername = homeViewModel::onDismissEditUsername,
                        onDraftUsernameChanged = homeViewModel::onDraftUsernameChanged,
                        onCheckUsernameAvailability = homeViewModel::onCheckUsernameAvailability,
                        onSaveUsername = homeViewModel::onSaveUsername,
                        onPickPhotoClick = { photoPickerLauncher.launch("image/*") },
                        onRemovePhotoClick = settingsViewModel::onRemoveProfilePhoto,
                        onOpenSettingsRoute = settingsViewModel::openRoute,
                        onSettingsBack = settingsViewModel::navigateBack,
                        onLanguageSelected = { language ->
                            if (language != settingsState.settings.language) {
                                settingsViewModel.setLanguage(language)
                                recreate()
                            }
                        },
                        onThemeSelected = settingsViewModel::setThemeMode,
                        onLastSeenChange = settingsViewModel::setLastSeenVisibility,
                        onOnlineChange = settingsViewModel::setOnlineVisibility,
                        onPhotoPrivacyChange = settingsViewModel::setProfilePhotoVisibility,
                        onAboutPrivacyChange = settingsViewModel::setAboutVisibility,
                        onStatusPrivacyChange = settingsViewModel::setStatusPrivacy,
                        onReadReceiptsChange = settingsViewModel::setReadReceiptsEnabled,
                        onAppLockChange = settingsViewModel::setAppLockEnabled,
                        onBiometricChange = settingsViewModel::setBiometricUnlockEnabled,
                        onLockTimeoutChange = settingsViewModel::setLockTimeout,
                        onRefreshStorage = settingsViewModel::refreshStorage,
                        onClearCacheClick = settingsViewModel::showClearCacheDialog,
                        onDismissClearCacheDialog = settingsViewModel::dismissClearCacheDialog,
                        onConfirmClearCache = settingsViewModel::confirmClearCache,
                        onLogoutClick = settingsViewModel::showLogoutDialog,
                        onDismissLogoutDialog = settingsViewModel::dismissLogoutDialog,
                        onConfirmLogout = {
                            settingsViewModel.confirmLogout()
                            authViewModel.signOut()
                        },
                        onDeleteAccountClick = settingsViewModel::showDeleteAccountDialog,
                        onDismissDeleteAccountDialog = settingsViewModel::dismissDeleteAccountDialog,
                        onConfirmDeleteAccount = settingsViewModel::confirmDeleteAccount,
                        onDismissStatusMessage = settingsViewModel::dismissStatusMessage
                    )
                }
            }
        }
    }

    private fun checkBiometricSupport(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        val manager = getSystemService(BiometricManager::class.java) ?: return false
        val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
        } else {
            @Suppress("DEPRECATION")
            manager.canAuthenticate()
        }
        return result == BiometricManager.BIOMETRIC_SUCCESS
    }
}
