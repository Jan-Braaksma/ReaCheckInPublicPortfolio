package net.reacollege.reacheckin.data.api

import net.reacollege.reacheckin.domain.model.Location
import net.reacollege.reacheckin.domain.model.User
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * CheckinApi defines the contract for communicating with the server.
 * This is an interface that Retrofit (HTTP client library) implements automatically.
 * Think of this like defining method signatures that will make HTTP requests.
 *
 * Each method corresponds to a specific server endpoint (URL).
 */
interface CheckinApi {

    /**
     * Retrieves all available locations from the server.
     * @GET annotation means this will be an HTTP GET request to "rooms.php"
     * 'suspend' keyword means this is an asynchronous function (won't block the UI)
     *
     * @return List of Location objects parsed from JSON response
     */
    @GET("rooms.php")
    suspend fun getLocations(): List<Location>

    /**
     * Retrieves users, optionally filtered by location and/or room.
     * @Query annotations add parameters to the URL (e.g., "students.php?location=1&room=ict")
     * Default values of null mean these parameters are optional
     *
     * @param location Filter by specific location ID (optional)
     * @param room Filter by specific room name (optional)
     * @return List of User objects matching the criteria
     */
    @GET("students.php")
    suspend fun getUsers(
        @Query("location") location: Int? = null,
        @Query("room") room: String? = null
    ): List<User>

    /**
     * Retrieves a specific user by their ID.
     *
     * @param userId The unique identifier of the user to fetch
     * @return Single User object
     */
    @GET("student.php")
    suspend fun getUser(@Query("id") userId: Int): User

    /**
     * Updates a user's check-in status on the server.
     * @POST means this sends data to the server (modifying state)
     * @Body means the User object will be converted to JSON and sent in the request body
     *
     * @param user The user object with updated check-in status
     */
    @POST("update-check.php")
    suspend fun updateCheck(@Body() user: User)
}
