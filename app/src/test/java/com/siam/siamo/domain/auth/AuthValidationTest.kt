package com.siam.siamo.domain.auth

import com.siam.siamo.domain.model.AuthError
import com.siam.siamo.domain.model.AuthValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidationTest {

    @Test
    fun emailNormalizationAndValidation() {
        assertEquals("user@example.com", AuthValidation.normalizeEmail("  USER@Example.COM  "))
        assertEquals(AuthError.EMPTY_EMAIL, AuthValidation.validateEmail("   "))
        assertEquals(AuthError.INVALID_EMAIL, AuthValidation.validateEmail("not-an-email"))
        assertEquals(AuthError.INVALID_EMAIL, AuthValidation.validateEmail("a@b"))
        assertNull(AuthValidation.validateEmail("siam.user+1@example.com"))
    }

    @Test
    fun signInValidationRequiresEmailAndPassword() {
        assertEquals(AuthError.EMPTY_EMAIL, AuthValidation.validateSignIn("", "secret123"))
        assertEquals(AuthError.INVALID_EMAIL, AuthValidation.validateSignIn("bad", "secret123"))
        assertEquals(AuthError.EMPTY_PASSWORD, AuthValidation.validateSignIn("user@example.com", ""))
        assertNull(AuthValidation.validateSignIn("user@example.com", "secret123"))
    }

    @Test
    fun registrationValidationEnforcesLengthAndMatch() {
        assertEquals(
            AuthError.PASSWORD_TOO_SHORT,
            AuthValidation.validateRegistration("user@example.com", "12345", "12345")
        )
        assertEquals(
            AuthError.PASSWORD_MISMATCH,
            AuthValidation.validateRegistration("user@example.com", "secret123", "secret456")
        )
        assertNull(
            AuthValidation.validateRegistration("user@example.com", "secret123", "secret123")
        )
    }
}
