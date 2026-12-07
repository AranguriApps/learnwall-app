package com.aranguriapps.learnwall.domain.validation

import kotlin.test.Test
import kotlin.test.assertEquals

class UsernameValidatorTest {
    @Test
    fun acceptsLowercaseLettersDigitsAndUnderscores() {
        listOf("lucia", "lu_cia_99", "abc", "a".repeat(USERNAME_MAX_LENGTH)).forEach {
            assertEquals(UsernameValidation.Valid, UsernameValidator.validate(it), it)
        }
    }

    @Test
    fun rejectsTwoCharacters() {
        assertEquals(UsernameValidation.TooShort, UsernameValidator.validate("ab"))
    }

    @Test
    fun rejectsTwentyOneCharacters() {
        assertEquals(UsernameValidation.TooLong, UsernameValidator.validate("a".repeat(USERNAME_MAX_LENGTH + 1)))
    }

    @Test
    fun rejectsUppercaseAndSymbols() {
        listOf("Lucia", "lucía", "lu-cia", "lu.cia", "lu cia", "lucia!").forEach {
            assertEquals(UsernameValidation.InvalidCharacters, UsernameValidator.validate(it), it)
        }
    }

    @Test
    fun normalizesTypedInput() {
        assertEquals("lucia_dev", UsernameValidator.normalize("  @Lucia_Dev "))
    }
}
