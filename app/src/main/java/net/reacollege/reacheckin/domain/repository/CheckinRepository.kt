package net.reacollege.reacheckin.domain.repository

import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import net.reacollege.reacheckin.domain.model.Location
import net.reacollege.reacheckin.domain.model.User
import net.reacollege.reacheckin.utils.Result

/**
 * Contract for the check-in repository defining all data operations.
 *
 * This interface follows the Repository pattern, abstracting data source details
 * from the rest of the application. It combines HTTP API calls with real-time
 * WebSocket updates for collaborative check-in/check-out functionality.
 */
interface CheckinRepository {
    /**
     * Hot stream of user check-in/check-out updates received via WebSocket.
     * Emits the user ID whenever any client updates that user's check status.
     * Null if WebSocket is not connected.
     */
    val checkboxUpdates: SharedFlow<Int>?

    /**
     * Hot stream notifying when all users are checked out via WebSocket.
     * Emits Unit (like void) whenever the "check-out all" action is triggered.
     * Null if WebSocket is not connected.
     */
    val checkoutAllUpdates: SharedFlow<Unit>?

    /**
     * Observable state of WebSocket connection (true = connected, false = disconnected).
     * StateFlow always has a current value and notifies observers of changes.
     */
    val isWebSocketConnected: StateFlow<Boolean>

    /**
     * Fetches all available check-in locations from the API.
     *
     * @return Result.Success with list of locations, or Result.Error on failure.
     */
    suspend fun getLocations(): Result<List<Location>>

    /**
     * Fetches users filtered by optional location ID and/or room name.
     *
     * @param locationId Filter by specific location (null = no filter).
     * @param room Filter by room name (null = no filter).
     * @return Result.Success with filtered user list, or Result.Error on failure.
     */
    suspend fun getUsers(locationId: Int?, room: String?): Result<List<User>>

    /**
     * Fetches a single user by their unique ID.
     *
     * @param userId The user's unique identifier.
     * @return Result.Success with the user, or Result.Error if not found.
     */
    suspend fun getUser(userId: Int): Result<User>

    /**
     * Updates a user's check-in status on the server.
     *
     * @param user The user object with updated check status.
     * @return Result.Success if update succeeds, Result.Error on failure.
     */
    suspend fun updateCheck(user: User): Result<Unit>

    /**
     * Establishes WebSocket connection for real-time updates.
     * Safe to call multiple times; no-op if already connected.
     */
    fun connectWebSocket()

    /**
     * Closes the WebSocket connection gracefully.
     * Safe to call when already disconnected.
     */
    fun disconnectWebSocket()

    /**
     * Broadcasts a check-in/check-out update for a user via WebSocket.
     *
     * @param userId The ID of the user whose status changed.
     */
    fun sendCheckboxUpdate(userId: Int)

    /**
     * Forces WebSocket reconnection by closing and reopening the connection.
     * Useful for recovering from connection issues.
     */
    fun manualReconnectWebSocket()
}
