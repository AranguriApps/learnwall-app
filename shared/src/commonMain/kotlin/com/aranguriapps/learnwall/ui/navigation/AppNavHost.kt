package com.aranguriapps.learnwall.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.aranguriapps.learnwall.ui.screens.auth.AuthScreen
import com.aranguriapps.learnwall.ui.screens.compendium.CompendiumScreen
import com.aranguriapps.learnwall.ui.screens.main.MainScaffold
import com.aranguriapps.learnwall.ui.screens.onboarding.CreateProfileScreen
import com.aranguriapps.learnwall.ui.screens.onboarding.FirstSubjectScreen
import com.aranguriapps.learnwall.ui.screens.profile.ProfileScreen
import com.aranguriapps.learnwall.ui.screens.recall.RecallScreen
import com.aranguriapps.learnwall.ui.screens.search.SearchScreen
import com.aranguriapps.learnwall.ui.screens.settings.SettingsScreen
import com.aranguriapps.learnwall.ui.screens.splash.SplashDestination
import com.aranguriapps.learnwall.ui.screens.splash.SplashScreen
import com.aranguriapps.learnwall.ui.screens.studyguide.StudyGuideScreen
import com.aranguriapps.learnwall.ui.screens.subject.SubjectScreen
import com.aranguriapps.learnwall.ui.screens.welcome.WelcomeScreen

/** Bumped by the recall session so Today reloads its recall card and points. */
private const val RECALLS_DONE_KEY = "recalls_done"
private const val NAV_ANIM_MS = 280
private const val NAV_SLIDE_DIVISOR = 6

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = SplashRoute,
        modifier = modifier,
        enterTransition = {
            fadeIn(tween(NAV_ANIM_MS)) + slideInHorizontally(tween(NAV_ANIM_MS)) { it / NAV_SLIDE_DIVISOR }
        },
        exitTransition = { fadeOut(tween(NAV_ANIM_MS)) },
        popEnterTransition = { fadeIn(tween(NAV_ANIM_MS)) },
        popExitTransition = {
            fadeOut(tween(NAV_ANIM_MS)) + slideOutHorizontally(tween(NAV_ANIM_MS)) { it / NAV_SLIDE_DIVISOR }
        },
    ) {
        composable<SplashRoute> {
            SplashScreen(
                onDestination = { destination ->
                    val route: Any =
                        when (destination) {
                            SplashDestination.Welcome -> WelcomeRoute
                            SplashDestination.CreateProfile -> CreateProfileRoute
                            SplashDestination.FirstSubject -> FirstSubjectRoute
                            SplashDestination.Home -> MainRoute
                        }
                    navController.replaceAll(route)
                },
            )
        }
        composable<WelcomeRoute> {
            WelcomeScreen(
                onStartClick = { navController.navigate(AuthRoute(signUp = true)) },
                onSignInClick = { navController.navigate(AuthRoute(signUp = false)) },
            )
        }
        composable<AuthRoute> { entry ->
            AuthScreen(
                signUp = entry.toRoute<AuthRoute>().signUp,
                // The splash decides where a fresh session goes (onboarding or home).
                onSignedIn = { navController.replaceAll(SplashRoute) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<CreateProfileRoute> {
            CreateProfileScreen(onContinue = { navController.replaceAll(SplashRoute) })
        }
        composable<FirstSubjectRoute> {
            FirstSubjectScreen(onContinue = { navController.replaceAll(MainRoute) })
        }
        composable<MainRoute> { entry ->
            val recallsDone by entry.savedStateHandle.getStateFlow(RECALLS_DONE_KEY, 0).collectAsStateWithLifecycle()
            MainScaffold(
                onStartRecall = { navController.navigate(RecallRoute) },
                onPersonClick = { navController.navigate(UserProfileRoute(it)) },
                onSearchClick = { navController.navigate(SearchRoute) },
                onSettingsClick = { navController.navigate(SettingsRoute) },
                onSubjectClick = { navController.navigate(SubjectRoute(it)) },
                todayRefreshKey = recallsDone.takeIf { it > 0 },
            )
        }
        composable<UserProfileRoute> { entry ->
            ProfileScreen(
                username = entry.toRoute<UserProfileRoute>().username,
                onPersonClick = { navController.navigate(UserProfileRoute(it)) },
                onBack = { navController.popBackStack() },
                onSettingsClick = { navController.navigate(SettingsRoute) },
                modifier = Modifier.safeDrawingPadding(),
            )
        }
        composable<SearchRoute> {
            SearchScreen(
                onPersonClick = { navController.navigate(UserProfileRoute(it)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<SubjectRoute> { entry ->
            val subjectId = entry.toRoute<SubjectRoute>().subjectId
            SubjectScreen(
                subjectId = subjectId,
                onBack = { navController.popBackStack() },
                onCompendiumClick = { navController.navigate(CompendiumRoute(subjectId)) },
                onStudyGuideClick = { navController.navigate(StudyGuideRoute(subjectId)) },
                onStartRecall = { navController.navigate(RecallRoute) },
            )
        }
        composable<CompendiumRoute> { entry ->
            CompendiumScreen(
                subjectId = entry.toRoute<CompendiumRoute>().subjectId,
                onBack = { navController.popBackStack() },
            )
        }
        composable<StudyGuideRoute> { entry ->
            val subjectId = entry.toRoute<StudyGuideRoute>().subjectId
            StudyGuideScreen(
                subjectId = subjectId,
                onBack = { navController.popBackStack() },
                onOpenCompendium = {
                    navController.navigate(CompendiumRoute(subjectId)) { popUpTo<StudyGuideRoute> { inclusive = true } }
                },
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(
                onSignedOut = { navController.replaceAll(WelcomeRoute) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<RecallRoute> {
            RecallScreen(
                onClose = {
                    navController.previousBackStackEntry?.savedStateHandle?.let { handle ->
                        handle[RECALLS_DONE_KEY] = (handle.get<Int>(RECALLS_DONE_KEY) ?: 0) + 1
                    }
                    navController.popBackStack()
                },
            )
        }
    }
}

/** Navigates to [route] clearing the whole back stack. */
private fun NavHostController.replaceAll(route: Any) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
