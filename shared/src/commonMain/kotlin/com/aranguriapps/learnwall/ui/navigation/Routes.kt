package com.aranguriapps.learnwall.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute

@Serializable
data object WelcomeRoute

@Serializable
data class AuthRoute(
    val signUp: Boolean,
)

@Serializable
data object CreateProfileRoute

@Serializable
data object FirstSubjectRoute

@Serializable
data object MainRoute

@Serializable
data object RecallRoute

@Serializable
data class UserProfileRoute(
    val username: String,
)

@Serializable
data object SearchRoute

@Serializable
data object SettingsRoute

@Serializable
data class SubjectRoute(
    val subjectId: String,
)

@Serializable
data class CompendiumRoute(
    val subjectId: String,
)

@Serializable
data class StudyGuideRoute(
    val subjectId: String,
)
