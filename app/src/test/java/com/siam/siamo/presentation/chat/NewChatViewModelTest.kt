package com.siam.siamo.presentation.chat

import com.siam.siamo.domain.model.UsernameValidationError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NewChatViewModelTest {

    @Test
    fun invalidUsernameReportsValidationError() {
        val vm = NewChatViewModel()
        vm.onModeChanged(LookupMode.USERNAME)
        vm.onQueryChanged("ab")
        vm.onFindUser()

        val status = vm.uiState.value.lookupStatus
        assertTrue(status is NewChatLookupStatus.InvalidUsername)
        assertEquals(UsernameValidationError.TOO_SHORT, (status as NewChatLookupStatus.InvalidUsername).error)
    }

    @Test
    fun validUsernameReportsHonestBackendUnavailable() {
        val vm = NewChatViewModel()
        vm.onModeChanged(LookupMode.USERNAME)
        vm.onQueryChanged("@valid_handle")
        vm.onFindUser()

        assertEquals(NewChatLookupStatus.BackendUnavailable, vm.uiState.value.lookupStatus)
    }

    @Test
    fun invalidSiamoIdReportsFormatErrorAndValidReportsBackendUnavailable() {
        val vm = NewChatViewModel()
        vm.onModeChanged(LookupMode.SIAMO_ID)

        vm.onQueryChanged("")
        vm.onFindUser()
        assertEquals(
            NewChatLookupStatus.InvalidSiamoId(SiamoIdValidationError.EMPTY),
            vm.uiState.value.lookupStatus
        )

        vm.onQueryChanged("INVALID-123")
        vm.onFindUser()
        assertEquals(
            NewChatLookupStatus.InvalidSiamoId(SiamoIdValidationError.INVALID_FORMAT),
            vm.uiState.value.lookupStatus
        )

        vm.onQueryChanged("sm-1234-abcd")
        vm.onFindUser()
        assertEquals(NewChatLookupStatus.BackendUnavailable, vm.uiState.value.lookupStatus)
    }
}
