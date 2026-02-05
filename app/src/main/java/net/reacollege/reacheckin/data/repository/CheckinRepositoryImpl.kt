package net.reacollege.reacheckin.data.repository

import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import net.reacollege.reacheckin.data.api.CheckinApi
import net.reacollege.reacheckin.data.websocket.WebSocketManager
import net.reacollege.reacheckin.domain.model.Location
import net.reacollege.reacheckin.domain.model.User
import net.reacollege.reacheckin.domain.repository.CheckinRepository
import net.reacollege.reacheckin.utils.Result

/**
 * CheckinRepository acts as the data access layer for the application.
 * This follows the Repository pattern - it abstracts data sources and provides
 * a clean API for the rest of the app to access data.
 *
 * Think of this as a service layer that coordinates between:
 * - HTTP API calls (for CRUD operations)
 * - WebSocket connections (for real-time updates)
 * - Error handling and data transformation
 */
class CheckinRepositoryImpl(
    /** HTTP API client for making server requests */
    val api: CheckinApi,
) : CheckinRepository {
    /** WebSocket manager for real-time communication with server */
    private val webSocketManager: WebSocketManager = WebSocketManager()

    // Expose reactive streams from WebSocket for real-time updates
    // These are like event listeners that UI components can subscribe to

    /**
     * Stream of checkbox update events (when someone checks in/out)
     * SharedFlow is like a broadcast channel - multiple subscribers can listen
     * The Int represents the user ID that was updated
     */
    override val checkboxUpdates: SharedFlow<Int> = webSocketManager.checkboxUpdates

    /**
     * Stream of "checkout all" events (when everyone is checked out at once)
     * Unit type means no data is passed, just the event notification
     */
    override val checkoutAllUpdates: SharedFlow<Unit> = webSocketManager.checkoutAllUpdates

    /**
     * Current WebSocket connection status
     * StateFlow holds the current state and notifies when it changes
     */
    override val isWebSocketConnected: StateFlow<Boolean> = webSocketManager.isConnected

    /**
     * Fetches all available locations from the server.
     * Uses try-catch to handle network errors gracefully.
     *
     * @return Result wrapper containing either success data or error message
     */
    override suspend fun getLocations(): Result<List<Location>> {
        val response = try {
            api.getLocations()
        } catch (e: Exception) {
            // Convert any exception into a standardized error format
            return Result.Error(e.message ?: "Unknown Error")
        }
        return Result.Success(response)
    }

    /**
     * Fetches users, optionally filtered by location and room.
     *
     * @param locationId Optional location filter (null means all locations)
     * @param room Optional room filter (null means all rooms)
     * @return Result containing list of users or error message
     */
    override suspend fun getUsers(locationId: Int?, room: String?): Result<List<User>> {
        val response = try {
            api.getUsers(locationId, room)
        } catch (e: Exception) {
            return Result.Error(e.message ?: "Unknown Error")
        }
        return Result.Success(response)
    }

    /**
     * Fetches a specific user by ID.
     *
     * @param userId Unique identifier of the user
     * @return Result containing the user or error message
     */
    override suspend fun getUser(userId: Int): Result<User> {
        val response = try {
            api.getUser(userId)
        } catch (e: Exception) {
            return Result.Error(e.message ?: "Unknown Error")
        }
        return Result.Success(response)
    }

//    Debug function
//    override suspend fun getUsers(locationId: Int?, room: String?) : Result<List<User>> {
//        println("DEBUG: Repository called with locationId: $locationId, room: $room")
//        val response = try {
//            val result = api.getUsers(locationId, room)
//            println("DEBUG: API returned ${result.size} users")
//            result
//        } catch(e: Exception) {
//            println("DEBUG: API call failed: ${e.message}")
//            return Result.Error(e.message ?: "Unknown Error")
//        }
//        return Result.Success(response)
//    }

    /**
     * Updates a user's check-in status on the server.
     *
     * @param user User object with updated check-in status
     * @return Result indicating success or failure
     */
    override suspend fun updateCheck(user: User): Result<Unit> {
        return try {
            api.updateCheck(user)
            Result.Success(Unit) // Unit means "no return value" - just success/failure
        } catch (e: Exception) {
            Result.Error(e.message ?: "Unknown Error")
        }
    }

    // WebSocket management methods
    // These handle real-time communication for live updates

    /** Establish WebSocket connection for real-time updates */
    override fun connectWebSocket() = webSocketManager.connect()

    /** Close WebSocket connection */
    override fun disconnectWebSocket() = webSocketManager.disconnect()

    /** Send checkbox update notification to other connected clients */
    override fun sendCheckboxUpdate(userId: Int) = webSocketManager.sendCheckboxUpdate(userId)

    /** Manually reconnect WebSocket if connection was lost */
    override fun manualReconnectWebSocket() = webSocketManager.manualReconnect()
}
