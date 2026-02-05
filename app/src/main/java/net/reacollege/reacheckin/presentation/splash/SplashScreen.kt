package net.reacollege.reacheckin.presentation.splash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import net.reacollege.reacheckin.data.api.InitializeRetrofit
import net.reacollege.reacheckin.data.repository.CheckinRepositoryImpl
import net.reacollege.reacheckin.domain.usecase.DeepLinkParser
import net.reacollege.reacheckin.domain.usecase.ResolveDeepLinkUseCase
import net.reacollege.reacheckin.utils.Screen

/**
 * Route identifier for the splash screen in the navigation graph.
 */
const val SPLASH_ROUTE = "splash"

/**
 * SplashStart serves as the initial entry point of the application.
 * This composable handles app initialization, deep link processing, and initial navigation.
 *
 * Key responsibilities:
 * - Processing incoming deep links to determine initial navigation destination
 * - Resolving deep link data (location ID, room, location name) using the repository
 * - Setting up the navigation stack with SelectRoomScreen as the base
 * - Optionally navigating to UsersListScreen if a valid deep link is provided
 *
 * Navigation flow:
 * 1. Always navigates to SelectRoomScreen and removes splash from back stack
 * 2. If valid deep link exists, additionally navigates to UsersListScreen with resolved parameters
 * 3. This creates a stack where SelectRoomScreen is at the base and UsersListScreen is on top
 *
 * @param navController Navigation controller for managing app navigation and back stack
 * @param startUriString Optional deep link URI string to process on app launch (null for normal launches)
 */
@Composable
fun SplashStart(
    navController: NavHostController,
    startUriString: String?
) {
    LaunchedEffect(startUriString) {
//        println("DeepLink Debug: Received Uri = $startUriString")
        val parser = DeepLinkParser()
        val deepLinkData = parser.parse(startUriString?.toUri())
//        println("DeepLink Debug: Parsed data = $deepLinkData")

        val repository = CheckinRepositoryImpl(InitializeRetrofit.checkinApi)
        val useCase = ResolveDeepLinkUseCase(repository)
        val resolved = if (deepLinkData != null) useCase(deepLinkData) else null
//        println("DeepLink Debug: Resolved = $resolved")

        // Install SelectRoom at the base (removes splash)
        navController.navigate(Screen.SelectRoomScreen.route) {
            popUpTo(SPLASH_ROUTE) { inclusive = true }
            launchSingleTop = true
        }

        // If deep link resolves, push UsersList on top
        if (resolved != null) {
            val targetRoute = Screen.UsersListScreen.createRoute(
                locationId = resolved.locationId,
                room = resolved.room,
                locationName = resolved.locationName
            )
            navController.navigate(targetRoute) {
                launchSingleTop = true
            }
        }
    }
}
