package net.reacollege.reacheckin.utils

/**
 * Screen defines the navigation routes in the application.
 * This sealed class represents all possible screens users can navigate to.
 *
 * Each screen has a route string that acts like a URL path for navigation.
 * This pattern centralizes route definitions and prevents typos in navigation code.
 */
sealed class Screen(val route: String) {

    /**
     * The room selection screen where users choose which location/room to view.
     * This is typically the first screen users see.
     *
     * 'data object' is a singleton that holds no additional data beyond the route.
     */
    data object SelectRoomScreen : Screen("select_room_screen")

    /**
     * The users list screen that shows people who can check in/out.
     * This screen accepts parameters in the URL path for filtering.
     *
     * Route template includes placeholders: {locationId}/{room}/{locationName}
     */
    data object UsersListScreen : Screen("users_list_screen/{locationId}/{room}/{locationName}") {

        /**
         * Helper function to create a properly formatted route with actual values.
         * This replaces the placeholders with real data for navigation.
         *
         * @param locationId ID of the selected location (null becomes -1)
         * @param room Name of the selected room (null becomes "null")
         * @param locationName Display name of the location (null becomes "null")
         * @return Complete route string ready for navigation
         */
        fun createRoute(locationId: Int?, room: String?, locationName: String?) =
            "users_list_screen/${locationId ?: -1}/${room ?: "null"}/${locationName ?: "null"}"
    }
}
