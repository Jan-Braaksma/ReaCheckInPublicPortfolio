package net.reacollege.reacheckin

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import net.reacollege.reacheckin.data.api.InitializeRetrofit
import net.reacollege.reacheckin.data.local.PreferencesManager
import net.reacollege.reacheckin.data.repository.CheckinRepositoryImpl
import net.reacollege.reacheckin.domain.repository.CheckinRepository
import net.reacollege.reacheckin.presentation.list.ListUsersScreen
import net.reacollege.reacheckin.presentation.list.ListUsersViewModel
import net.reacollege.reacheckin.presentation.select.SelectRoomScreen
import net.reacollege.reacheckin.presentation.select.SelectRoomViewModel
import net.reacollege.reacheckin.presentation.splash.SPLASH_ROUTE
import net.reacollege.reacheckin.presentation.splash.SplashStart
import net.reacollege.reacheckin.ui.theme.ReaCheckInTheme
import net.reacollege.reacheckin.utils.Screen

/**
 * MainActivity serves as the main entry point for the ReaCheckIn Android application.
 * This Activity manages the navigation graph and screen flow for the entire app.
 *
 * Key responsibilities:
 * - Setting up the navigation host with three screens: Splash, SelectRoom, and UsersList
 * - Processing deep links for direct navigation to specific locations/rooms
 * - Keeping the screen on during active use for kiosk-like behavior
 * - Managing dependency injection for repositories and ViewModels
 *
 * Navigation flow:
 * 1. Splash screen processes deep links and navigates to SelectRoom
 * 2. SelectRoom allows location and room selection
 * 3. UsersList displays filterable user check-in list based on selected location/room
 */
class MainActivity : ComponentActivity() {

    /**
     * Called when the Activity is first created or recreated after a configuration change.
     * Sets up the UI, processes deep links, and configures the navigation graph.
     *
     * @param savedInstanceState Bundle containing the activity's previously saved state,
     *                           or null if this is a fresh launch
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val startUri = intent?.data

        // Enable edge-to-edge display (uses full screen including status bar area)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        // setContent defines what the user sees - similar to setting up a main window
        setContent {
            // Apply the app's custom theme/styling
            ReaCheckInTheme {
                // Scaffold provides basic layout structure (like a main container)
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    // Create navigation controller - manages moving between different screens
                    val navController = rememberNavController()

                    // NavHost defines all possible screens and how to navigate between them
                    // Think of this like a router in web applications
                    NavHost(
                        navController = navController,
                        startDestination = SPLASH_ROUTE,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(SPLASH_ROUTE) {
                            SplashStart(
                                navController = navController,
                                startUriString = startUri?.toString()
                            )
                        }
                        // Define the Users List Screen route
                        // This screen shows a list of users that can be checked in/out
                        composable(
                            route = Screen.UsersListScreen.route,
                            // Define parameters that can be passed to this screen
                            arguments = listOf(
                                navArgument("locationId") {
                                    type = NavType.StringType
                                    nullable = true
                                },
                                navArgument("room") {
                                    type = NavType.StringType
                                    nullable = true
                                },
                                navArgument("locationName") {
                                    type = NavType.StringType
                                    nullable = true
                                }
                            )
                        ) { backStackEntry ->

                            // Extract parameters passed to this screen and validate them
                            val locationId = backStackEntry.arguments?.getString("locationId")
                                ?.takeIf { it != "null" && it != "-1" }?.toIntOrNull()
                            val room = backStackEntry.arguments?.getString("room")
                                ?.takeIf { it != "null" }
                            val locationName = backStackEntry.arguments?.getString("locationName")
                                ?.takeIf { it != "null" }

                            // Create repository - handles data operations (like a data access layer)
                            val repository: CheckinRepository = CheckinRepositoryImpl(InitializeRetrofit.checkinApi)

                            // Create ViewModel - manages UI data and business logic
                            // ViewModels survive screen rotations and other configuration changes
                            val users = viewModel<ListUsersViewModel> {
                                ListUsersViewModel(repository, locationId, room)
                            }

                            // Display the actual screen UI
                            ListUsersScreen(users, locationName, room)
                        }

                        // Define the Room Selection Screen route
                        // This screen lets users choose which room/location to check into
                        composable(route = Screen.SelectRoomScreen.route) {
                            // Create dependencies for this screen
                            val repository: CheckinRepository = CheckinRepositoryImpl(InitializeRetrofit.checkinApi)
                            val preferencesManager = PreferencesManager(this@MainActivity)

                            // Create ViewModel for room selection logic
                            val viewModel = viewModel<SelectRoomViewModel> {
                                SelectRoomViewModel(repository, preferencesManager)
                            }

                            // Display the room selection screen
                            SelectRoomScreen(navController, viewModel)
                        }
                    }
                }
            }
        }
        // Immersive sticky system bars hide
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }
}
