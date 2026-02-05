package net.reacollege.reacheckin.domain.usecase

import android.net.Uri

/**
 * DeepLinkData represents the parsed components of a deep link URL.
 * Deep links allow users to open the app directly to a specific location and room
 * by clicking a URL (e.g., from an email or website).
 *
 * @property locationName The name of the location/building to navigate to
 * @property room The name of the specific room within the location
 */
data class DeepLinkData(
    val locationName: String,
    val room: String
)

/**
 * DeepLinkParser extracts location and room information from deep link URIs.
 * This use case handles the business logic of parsing incoming deep links
 * and converting them into domain model data.
 *
 * Example URI format: `dev.reacollege.net/checkin?location=groningen&groupname=dienstverlening+breed`
 */
class DeepLinkParser {
    /**
     * Parses a deep link URI to extract location and room information.
     * If parameters are missing, defaults to "Alle" (All) for both location and room.
     *
     * @param uri The deep link URI to parse (null if no deep link was provided)
     * @return Parsed deep link data, or null if the URI was null
     */
    fun parse(uri: Uri?): DeepLinkData? {
        if (uri == null) return null

        val location = uri.getQueryParameter("location") ?: "Alle"
        val room = uri.getQueryParameter("groupname") ?: "Alle"

        return DeepLinkData(location, room)
    }
}
