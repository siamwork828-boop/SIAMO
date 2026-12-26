package com.siam.siamo.core.di

import android.content.Context
import com.siam.siamo.data.local.LocalProfilePhotoStore
import com.siam.siamo.data.repository.DefaultAppInfoRepository
import com.siam.siamo.data.repository.FirebaseAuthRepository
import com.siam.siamo.data.repository.LocalSettingsRepository
import com.siam.siamo.data.repository.LocalStorageRepository
import com.siam.siamo.data.repository.UnconfiguredBackupRepository
import com.siam.siamo.data.repository.UnconfiguredChatRepository
import com.siam.siamo.data.repository.UnconfiguredIdentityRepository
import com.siam.siamo.domain.repository.AppInfoRepository
import com.siam.siamo.domain.repository.AuthRepository
import com.siam.siamo.domain.repository.BackupRepository
import com.siam.siamo.domain.repository.ChatRepository
import com.siam.siamo.domain.repository.IdentityRepository
import com.siam.siamo.domain.repository.SettingsRepository
import com.siam.siamo.domain.repository.StorageRepository
import com.siam.siamo.domain.usecase.CheckUsernameAvailabilityUseCase
import com.siam.siamo.domain.usecase.GetAppInfoUseCase
import com.siam.siamo.domain.usecase.ObserveUserIdentityUseCase
import com.siam.siamo.domain.usecase.UpdateDisplayNameUseCase
import com.siam.siamo.domain.usecase.UpdateUsernameUseCase
import com.siam.siamo.domain.usecase.auth.ObserveAuthStateUseCase
import com.siam.siamo.domain.usecase.auth.RegisterWithEmailUseCase
import com.siam.siamo.domain.usecase.auth.SignInWithEmailUseCase
import com.siam.siamo.domain.usecase.auth.SignOutUseCase
import com.siam.siamo.domain.usecase.chat.DeleteExpiredMessagesUseCase
import com.siam.siamo.domain.usecase.chat.DeleteMessageUseCase
import com.siam.siamo.domain.usecase.chat.EditMessageUseCase
import com.siam.siamo.domain.usecase.chat.ForwardMessageUseCase
import com.siam.siamo.domain.usecase.chat.ManagePendingOutboundMessagesUseCase
import com.siam.siamo.domain.usecase.chat.MarkMessagesDeliveredUseCase
import com.siam.siamo.domain.usecase.chat.MarkMessagesReadUseCase
import com.siam.siamo.domain.usecase.chat.ObserveConversationsUseCase
import com.siam.siamo.domain.usecase.chat.ObserveMessagesUseCase
import com.siam.siamo.domain.usecase.chat.ReplyToMessageUseCase
import com.siam.siamo.domain.usecase.chat.SearchChatUseCase
import com.siam.siamo.domain.usecase.chat.SendMessageUseCase

/**
 * Lightweight manual dependency container scoped to the application lifecycle.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val appInfoRepository: AppInfoRepository by lazy {
        DefaultAppInfoRepository()
    }

    private val authRepository: AuthRepository by lazy {
        FirebaseAuthRepository()
    }

    private val identityRepository: IdentityRepository by lazy {
        UnconfiguredIdentityRepository()
    }

    val chatRepository: ChatRepository by lazy {
        UnconfiguredChatRepository()
    }

    val settingsRepository: SettingsRepository by lazy {
        LocalSettingsRepository(appContext)
    }

    val storageRepository: StorageRepository by lazy {
        LocalStorageRepository(appContext)
    }

    val backupRepository: BackupRepository by lazy {
        UnconfiguredBackupRepository()
    }

    val profilePhotoStore: LocalProfilePhotoStore by lazy {
        LocalProfilePhotoStore(appContext)
    }

    // Authentication use cases
    val observeAuthStateUseCase: ObserveAuthStateUseCase by lazy {
        ObserveAuthStateUseCase(authRepository)
    }

    val signInWithEmailUseCase: SignInWithEmailUseCase by lazy {
        SignInWithEmailUseCase(authRepository)
    }

    val registerWithEmailUseCase: RegisterWithEmailUseCase by lazy {
        RegisterWithEmailUseCase(authRepository)
    }

    val signOutUseCase: SignOutUseCase by lazy {
        SignOutUseCase(authRepository)
    }

    // Core & Identity use cases
    val getAppInfoUseCase: GetAppInfoUseCase by lazy {
        GetAppInfoUseCase(appInfoRepository)
    }

    val observeUserIdentityUseCase: ObserveUserIdentityUseCase by lazy {
        ObserveUserIdentityUseCase(identityRepository)
    }

    val checkUsernameAvailabilityUseCase: CheckUsernameAvailabilityUseCase by lazy {
        CheckUsernameAvailabilityUseCase(identityRepository)
    }

    val updateUsernameUseCase: UpdateUsernameUseCase by lazy {
        UpdateUsernameUseCase(identityRepository)
    }

    val updateDisplayNameUseCase: UpdateDisplayNameUseCase by lazy {
        UpdateDisplayNameUseCase(identityRepository)
    }

    // Messaging use cases
    val observeConversationsUseCase: ObserveConversationsUseCase by lazy {
        ObserveConversationsUseCase(chatRepository)
    }

    val observeMessagesUseCase: ObserveMessagesUseCase by lazy {
        ObserveMessagesUseCase(chatRepository)
    }

    val sendMessageUseCase: SendMessageUseCase by lazy {
        SendMessageUseCase(chatRepository)
    }

    val replyToMessageUseCase: ReplyToMessageUseCase by lazy {
        ReplyToMessageUseCase(sendMessageUseCase)
    }

    val editMessageUseCase: EditMessageUseCase by lazy {
        EditMessageUseCase(chatRepository)
    }

    val deleteMessageUseCase: DeleteMessageUseCase by lazy {
        DeleteMessageUseCase(chatRepository)
    }

    val forwardMessageUseCase: ForwardMessageUseCase by lazy {
        ForwardMessageUseCase(chatRepository)
    }

    val markMessagesDeliveredUseCase: MarkMessagesDeliveredUseCase by lazy {
        MarkMessagesDeliveredUseCase(chatRepository)
    }

    val markMessagesReadUseCase: MarkMessagesReadUseCase by lazy {
        MarkMessagesReadUseCase(chatRepository, settingsRepository)
    }

    val searchChatUseCase: SearchChatUseCase by lazy {
        SearchChatUseCase(chatRepository)
    }

    val managePendingOutboundMessagesUseCase: ManagePendingOutboundMessagesUseCase by lazy {
        ManagePendingOutboundMessagesUseCase(chatRepository)
    }

    val deleteExpiredMessagesUseCase: DeleteExpiredMessagesUseCase by lazy {
        DeleteExpiredMessagesUseCase(chatRepository)
    }
}
