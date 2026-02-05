package net.reacollege.reacheckin.presentation.select

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import net.reacollege.reacheckin.data.local.PreferencesManager
import net.reacollege.reacheckin.domain.model.Location
import net.reacollege.reacheckin.domain.repository.CheckinRepository
import net.reacollege.reacheckin.utils.Result

/**
 * SelectRoomViewModel manages the state and logic for the room selection screen.
 * This screen allows users to choose which location and room they want to view users for.
 *
 * Key responsibilities:
 * - Loading available locations from the server
 * - Managing user's current location and room selection with cascading behavior
 * - Persisting user preferences for future app launches
 * - Filtering available rooms based on selected location
 * - Providing refresh functionality for location data
 *
 * @property repository Repository for fetching location data from the API
 * @property preferencesManager Manager for saving and loading user preferences locally
 */
class SelectRoomViewModel(
    private val repository: CheckinRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    // State management for UI components
    // These properties automatically trigger UI updates when changed

    /**
     * Private mutable state containing the list of available locations.
     * Only this ViewModel can modify this state to maintain data integrity.
     * MutableState automatically triggers UI recomposition when changed.
     */
    private val _locations: MutableState<List<Location>> = mutableStateOf(emptyList())

    /**
     * Public read-only state exposing the locations list to UI components.
     * This follows the principle of exposing immutable state externally.
     * UI automatically recomposes when this value changes.
     */
    var locations: State<List<Location>> = _locations

    /**
     * Private mutable state for the currently selected location name.
     * Only this ViewModel can modify this state to maintain data integrity.
     * Stored as String to match dropdown display values including "Alle" (All).
     */
    private val _selectedLocationName: MutableState<String?> = mutableStateOf(null)

    /**
     * Public read-only state for the selected location name.
     * This follows the principle of exposing immutable state externally.
     * UI components use this to display the current selection.
     */
    val selectedLocationName: State<String?> = _selectedLocationName

    /**
     * Private mutable state for the currently selected room name.
     * Only this ViewModel can modify this state to maintain data integrity.
     * Stored as String to match dropdown display values including "Alle" (All).
     */
    private val _selectedRoom: MutableState<String?> = mutableStateOf(null)

    /**
     * Public read-only state for the selected room name.
     * This follows the principle of exposing immutable state externally.
     * UI components use this to display the current selection.
     */
    val selectedRoom: State<String?> = _selectedRoom

    /**
     * Initialization block that runs when ViewModel is created.
     * Loads locations from the server and restores user's previous selections from preferences.
     * Defaults to "Alle" (All) for both location and room if no previous selection exists.
     */
    init {
        viewModelScope.launch {
            // Fetch available locations from the server
            val result = repository.getLocations()

            when (result) {
                is Result.Error -> println("Error")
                is Result.Loading -> println("Loading")
                is Result.Success -> {
                    // Store loaded locations in state
                    _locations.value = result.data ?: emptyList()
//                    println(result.data)

                    // Restore user's previous selections from saved preferences
                    // Default to "Alle" (All) if no previous selection exists
                    val savedLocation = preferencesManager.getSelectedLocation() ?: "Alle"
                    val savedRoom = preferencesManager.getSelectedRoom() ?: "Alle"

                    _selectedLocationName.value = savedLocation
                    _selectedRoom.value = savedRoom
                }
            }
        }
    }

    /**
     * Updates the selected location and persists the choice to preferences.
     * Implements cascading behavior: if the currently selected room is not available
     * in the new location, automatically resets room selection to "Alle" (All Rooms).
     *
     * @param locationName Name of the selected location, or "Alle" to select all locations
     */
    fun selectLocation(locationName: String) {
        _selectedLocationName.value = locationName
        preferencesManager.saveSelectedLocation(locationName)

        // Get available rooms for the new location
        val availableRooms = getAvailableRooms()

        // Keep current room selection if it exists in the new location
        // Otherwise default to "Alle"
        val currentRoom = _selectedRoom.value
        if (currentRoom == null || currentRoom !in availableRooms) {
            _selectedRoom.value = "Alle"
            preferencesManager.saveSelectedRoom("Alle")
        }
    }

    /**
     * Updates the selected room and persists the choice to preferences.
     *
     * @param room Name of the selected room, or "Alle" to select all rooms
     */
    fun selectRoom(room: String) {
        _selectedRoom.value = room
        preferencesManager.saveSelectedRoom(room)
    }

    /**
     * Gets the list of rooms available for the currently selected location.
     * If "Alle" (All locations) is selected, returns all unique rooms from all locations.
     * Otherwise, returns only rooms from the selected location.
     *
     * @return List of room names, sorted alphabetically with duplicates removed
     */
    fun getAvailableRooms(): List<String> {
        return if (_selectedLocationName.value == "Alle") {
            // Flatten all rooms from all locations, remove duplicates, and sort
            _locations.value.flatMap { it.rooms }.distinct().sorted()
        } else {
            // Get rooms only from the selected location
            _locations.value.find { it.name == _selectedLocationName.value }?.rooms ?: emptyList()
        }
    }

    /**
     * Gets the ID of the currently selected location for API filtering.
     * Returns null if "Alle" (All locations) is selected, indicating no location filter.
     *
     * @return Location ID for API filtering, or null to include all locations
     */
    fun getSelectedLocationId(): Int? {
        return if (_selectedLocationName.value == "Alle") null
        else _locations.value.find { it.name == _selectedLocationName.value }?.id
    }

    /**
     * Gets the currently selected room name for API filtering.
     * Returns null if "Alle" (All rooms) is selected, indicating no room filter.
     *
     * @return Room name for API filtering, or null to include all rooms
     */
    fun getSelectedRoom(): String? {
        return if (_selectedRoom.value == "Alle") null
        else _selectedRoom.value
    }

    /**
     * Refreshes the list of locations from the server.
     * Used for manual pull-to-refresh to get the latest location and room data.
     *
     * @param onComplete Callback invoked when the refresh operation completes (success or failure)
     */
    fun refreshLocations(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val result = repository.getLocations()
                if (result is Result.Success) {
                    _locations.value = result.data ?: emptyList()
                }
            } finally {
                onComplete()
            }
        }
    }
}
