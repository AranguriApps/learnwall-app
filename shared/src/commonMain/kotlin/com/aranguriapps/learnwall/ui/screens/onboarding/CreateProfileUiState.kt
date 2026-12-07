package com.aranguriapps.learnwall.ui.screens.onboarding

import com.aranguriapps.learnwall.domain.model.Country
import com.aranguriapps.learnwall.ui.common.UiError

/** Avatar colors offered during onboarding: the first six palette entries. */
const val AVATAR_COLOR_COUNT = 6
const val DISPLAY_NAME_MAX_LENGTH = 40
const val UNIVERSITY_MAX_LENGTH = 80

enum class UsernameStatus { Empty, TooShort, TooLong, InvalidCharacters, Checking, Available, Taken, CheckFailed }

data class CreateProfileUiState(
    val displayName: String = "",
    val username: String = "",
    val usernameStatus: UsernameStatus = UsernameStatus.Empty,
    val country: Country? = null,
    val countryPickerOpen: Boolean = false,
    val countryQuery: String = "",
    val university: String = "",
    val avatarColor: Int = 0,
    val isSubmitting: Boolean = false,
    val error: UiError? = null,
) {
    val canSubmit: Boolean
        get() =
            displayName.isNotBlank() && usernameStatus == UsernameStatus.Available && country != null &&
                !isSubmitting
}

sealed interface CreateProfileUiEvent {
    data class DisplayNameChanged(
        val value: String,
    ) : CreateProfileUiEvent

    data class UsernameChanged(
        val value: String,
    ) : CreateProfileUiEvent

    data class CountryDetected(
        val code: String?,
    ) : CreateProfileUiEvent

    data object OpenCountryPicker : CreateProfileUiEvent

    data object CloseCountryPicker : CreateProfileUiEvent

    data class CountryQueryChanged(
        val value: String,
    ) : CreateProfileUiEvent

    data class CountrySelected(
        val country: Country,
    ) : CreateProfileUiEvent

    data class UniversityChanged(
        val value: String,
    ) : CreateProfileUiEvent

    data class AvatarColorSelected(
        val index: Int,
    ) : CreateProfileUiEvent

    data object Submit : CreateProfileUiEvent
}

sealed interface CreateProfileEffect {
    data object Created : CreateProfileEffect
}
