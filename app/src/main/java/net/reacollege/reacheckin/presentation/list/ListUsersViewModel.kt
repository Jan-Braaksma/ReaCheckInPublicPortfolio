package net.reacollege.reacheckin.presentation.list

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import net.reacollege.reacheckin.domain.model.User
import net.reacollege.reacheckin.domain.repository.CheckinRepository
import net.reacollege.reacheckin.utils.Result

/**
 * ListUsersViewModel manages the state and business logic for the users list screen.
 * This ViewModel handles real-time user check-in data through WebSocket connections,
 * allowing multiple users to see live updates when someone checks in or out.
 *
 * Key responsibilities:
 * - Maintaining filtered user list based on location and room parameters
 * - Managing WebSocket connection for real-time updates
 * - Handling optimistic UI updates with server synchronization
 * - Providing manual and automatic refresh capabilities
 *
 * @property repository Repository for data operations and WebSocket communication
 * @property locationId Filter to show users from a specific location (null shows all locations)
 * @property room Filter to show users from a specific room (null shows all rooms)
 */
class ListUsersViewModel(
    private val repository: CheckinRepository,
    private val locationId: Int?,
    private val room: String?
) : ViewModel() {

    // State management using Compose's state system
    // This is similar to React's useState - when this changes, UI automatically updates

    /**
     * Private mutable state that only this ViewModel can modify.
     * Only this ViewModel can modify this state to maintain data integrity.
     * MutableState automatically triggers UI recomposition when changed.
     */
    private val _users: MutableState<List<User>> = mutableStateOf(emptyList())

    /**
     * Public read-only state exposing the user list to UI components.
     * This follows the principle of exposing immutable state externally.
     * UI automatically recomposes when this value changes.
     */
    var users: State<List<User>> = _users

    /**
     * WebSocket connection status for displaying connection indicators in the UI.
     * When false, the UI can show a reconnection dialog.
     */
    val isWebSocketConnected = repository.isWebSocketConnected

    /**
     * init block runs when the ViewModel is created (like a constructor).
     * This sets up real-time communication and loads initial data.
     */
    init {
        // Establish WebSocket connection for real-time updates
        repository.connectWebSocket()

        // Subscribe to checkbox update events from other devices/users
        // This creates a reactive stream - when someone else checks in/out, we get notified
        repository.checkboxUpdates?.let { updates ->
            viewModelScope.launch {
                updates.collect { userId ->
                    // When we receive an update, refresh just that specific user
                    refreshUserById(userId)
                }
            }
        }

        // Subscribe to "checkout all" events (when everyone is checked out at once)
        repository.checkoutAllUpdates?.let { updates ->
            viewModelScope.launch {
                updates.collect {
                    // Refresh all users when a bulk checkout happens
                    refreshAllUsers()
                }
            }
        }

        // Load initial user data when the screen opens
        viewModelScope.launch {
            when (val result = repository.getUsers(locationId, room)) {
                is Result.Error -> println("Error")
                is Result.Loading -> println("Loading")
                is Result.Success -> {
                    // Update the UI state with loaded users
                    _users.value = result.data ?: emptyList()
                }
            }
        }
    }

    /**
     * Refreshes a specific user's data when notified of changes via WebSocket.
     * Only updates the user if they exist in the current filtered list.
     *
     * @param userId The ID of the user whose data needs to be refreshed
     */
    private fun refreshUserById(userId: Int) {
        viewModelScope.launch {
//            println("Refreshing user with ID: $userId")
            val currentUsers = _users.value
            val userExists = currentUsers.any { it.id == userId }

            // Only refresh if the user is actually in our current list
            if (!userExists) {
                return@launch
            }

            // Fetch the updated user data from server
            val result = repository.getUser(userId)
            if (result is Result.Success) {
                val updatedUser = result.data
                if (updatedUser != null) {
//                    println("Got updated user: ${updatedUser.full_name}, checked: ${updatedUser.checked}")
                    // Update just this user in our local list
                    val updatedUsersList = _users.value.toMutableList()
                    val index = updatedUsersList.indexOfFirst { it.id == userId }
                    if (index != -1) {
//                        println("Updating user at index $index")
//                        println("Before: ${currentUsers[index].checked}")
                        // Replace the old user data with updated data
                        updatedUsersList[index] = updatedUser
                        _users.value = updatedUsersList
//                        println("State updated - triggering recomposition")
//                        println("After: ${_users.value[index].checked}")
//                        println("Total users count: ${_users.value.size}")
//                        println("State updated. New list size: ${_users.value.size}, updated user checked: ${_users.value.find { it.id == userId }?.checked}")
                    } else {
                        println("User with ID $userId not found in current list")
                    }
                }
            }
        }
    }

    /**
     * Refreshes the entire user list from the server.
     * Used for manual pull-to-refresh, bulk checkout events, and scheduled daily refreshes.
     *
     * @param onComplete Callback invoked when the refresh operation completes (success or failure)
     */
    fun refreshAllUsers(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val result = repository.getUsers(locationId, room)
                if (result is Result.Success) {
                    _users.value = result.data ?: emptyList()
                }
            } finally {
                // Always call completion callback, even if there was an error
                onComplete()
            }
        }
    }

    /**
     * Toggles a user's check-in status with optimistic UI updates.
     * Updates the UI immediately for better user experience, then synchronizes with the server.
     * If the server update fails, the UI change is reverted.
     *
     * @param userIndex The index of the user in the current user list to toggle
     */
    fun toggleUserCheck(userIndex: Int) {
        val currentUsers = _users.value.toMutableList()
        val user = currentUsers[userIndex]

        // Create new user object with flipped checked status
        // Kotlin's copy() creates a new instance with modified properties
        val updatedUser = user.copy(checked = !user.checked)

        // Optimistically update UI immediately for better user experience
        currentUsers[userIndex] = updatedUser
        _users.value = currentUsers

        // Then sync the change with the server
        viewModelScope.launch {
            when (val result = repository.updateCheck(updatedUser)) {
                is Result.Error -> {
                    // If server update fails, revert the UI change
                    println("Failed to update user: ${result.message}")
                    val revertedUser = _users.value.toMutableList()
                    // Restore original state
                    revertedUser[userIndex] = user
                    _users.value = revertedUser
                }

                is Result.Success -> {
                    // Success: notify other connected clients via WebSocket
                    repository.sendCheckboxUpdate(user.id)
                }

                is Result.Loading -> {
                    // Will throw an exception without this.
                    // Loading state could be handled here if needed.
                }
            }
        }
    }

    /**
     * Called when the ViewModel is destroyed (when user leaves the screen).
     * Cleans up resources when the ViewModel is destroyed.
     * Disconnects the WebSocket to prevent memory leaks and unnecessary network activity.
     */
    override fun onCleared() {
        super.onCleared()
        // Clean up WebSocket connection
        repository.disconnectWebSocket()
    }

    /**
     * Manually reconnects the WebSocket connection.
     * Used when the connection is lost and the user initiates a manual reconnection
     * through the UI dialog.
     */
    fun manualReconnect() {
        repository.manualReconnectWebSocket()
    }
}
