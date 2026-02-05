package net.reacollege.reacheckin.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * PreferencesManager handles persistent storage of user preferences.
 * This uses Android's SharedPreferences - a simple key-value storage system
 * that persists data between app sessions (like browser localStorage).
 *
 * This is useful for remembering user choices so they don't have to
 * re-select their preferred location/room every time they open the app.
 */
class PreferencesManager(context: Context) {

    /**
     * SharedPreferences instance for storing app data.
     * "Checkin_prefs" is the file name, MODE_PRIVATE means only this app can access it.
     */
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("Checkin_prefs", Context.MODE_PRIVATE)

    /**
     * Saves the user's selected location name to persistent storage.
     * This allows the app to remember their choice for next time.
     *
     * @param locationName The name of the location to remember
     */
    fun saveSelectedLocation(locationName: String) {
        sharedPreferences.edit { putString("selected_location", locationName) }
    }

    /**
     * Retrieves the previously saved location name.
     *
     * @return The saved location name, or null if none was saved
     */
    fun getSelectedLocation(): String? {
        return sharedPreferences.getString("selected_location", null)
    }

    /**
     * Saves the user's selected room name to persistent storage.
     *
     * @param room The name of the room to remember
     */
    fun saveSelectedRoom(room: String) {
        sharedPreferences.edit { putString("selected_room", room) }
    }

    /**
     * Retrieves the previously saved room name.
     *
     * @return The saved room name, or null if none was saved
     */
    fun getSelectedRoom(): String? {
        return sharedPreferences.getString("selected_room", null)
    }
}
