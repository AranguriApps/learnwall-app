package com.aranguriapps.learnwall.domain.validation

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CredentialsValidatorTest {
    @Test
    fun acceptsRegularEmails() {
        assertTrue(CredentialsValidator.isValidEmail("lucia@uba.ar"))
        assertTrue(CredentialsValidator.isValidEmail("  first.last+tag@mail.example.com "))
    }

    @Test
    fun rejectsMalformedEmails() {
        listOf("", "lucia", "lucia@", "@uba.ar", "lucia@uba", "lu cia@uba.ar", "lucia@uba.a").forEach {
            assertFalse(CredentialsValidator.isValidEmail(it), it)
        }
    }

    @Test
    fun requiresMinimumPasswordLength() {
        assertFalse(CredentialsValidator.isValidPassword("a".repeat(PASSWORD_MIN_LENGTH - 1)))
        assertTrue(CredentialsValidator.isValidPassword("a".repeat(PASSWORD_MIN_LENGTH)))
    }
}
