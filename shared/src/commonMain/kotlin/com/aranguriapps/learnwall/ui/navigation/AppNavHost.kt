package com.aranguriapps.learnwall.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.aranguriapps.learnwall.ui.screens.auth.AuthScreen
import com.aranguriapps.learnwall.ui.screens.home.HomeScreen
import com.aranguriapps.learnwall.ui.screens.onboarding.CreateProfileScreen
import com.aranguriapps.learnwall.ui.screens.onboarding.FirstSubjectScreen
import com.aranguriapps.learnwall.ui.screens.splash.SplashDestination
import com.aranguriapps.learnwall.ui.screens.splash.SplashScreen
import com.aranguriapps.learnwall.ui.screens.welcome.WelcomeScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = SplashRoute, modifier = modifier) {
        composable<SplashRoute> {
            SplashScreen(
                onDestination = { destination ->
                    val route: Any =
                        when (destination) {
                            SplashDestination.Welcome -> WelcomeRoute
                            SplashDestination.CreateProfile -> CreateProfileRoute
                            SplashDestination.FirstSubject -> FirstSubjectRoute
                            SplashDestination.Home -> HomeRoute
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
            FirstSubjectScreen(onContinue = { navController.replaceAll(HomeRoute) })
        }
        composable<HomeRoute> {
            HomeScreen(onSignedOut = { navController.replaceAll(WelcomeRoute) })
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
