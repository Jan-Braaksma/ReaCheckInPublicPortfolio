package net.reacollege.reacheckin.domain.usecase

import net.reacollege.reacheckin.data.repository.CheckinRepositoryImpl
import net.reacollege.reacheckin.utils.Result

/**
 * ResolvedDeepLink represents a validated deep link with actual IDs and names from the server.
 * This data class contains the resolved location and room information after matching
 * the deep link parameters against the available locations from the API.
 *
 * @property locationId The unique identifier of the matched location
 * @property locationName The validated name of the location (may differ in casing from deep link)
 * @property room The validated room name (may differ in casing from deep link)
 */
data class ResolvedDeepLink(
    val locationId: Int,
    val locationName: String,
    val room: String
)

/**
 * ResolveDeepLinkUseCase validates and resolves deep link data against actual server data.
 * This use case performs case-insensitive matching of location and room names from the
 * deep link against the list of available locations from the API to ensure the deep link
 * points to a valid location and room combination.
 *
 * The resolution process:
 * 1. Fetches available locations from the repository
 * 2. Matches the location name (case-insensitive)
 * 3. Verifies the room exists in that location (case-insensitive)
 * 4. Returns resolved data with actual IDs and validated names
 *
 * @property repository The repository used to fetch available locations
 */
class ResolveDeepLinkUseCase(
    private val repository: CheckinRepositoryImpl
) {
    /**
     * Resolves and validates deep link data against server data.
     * Performs case-insensitive matching to find the correct location and room.
     *
     * @param deepLinkData The parsed deep link containing location and room names
     * @return Validated deep link with location ID and confirmed names, or null if:
     *         - Repository call fails
     *         - Location name doesn't match any available location
     *         - Room name doesn't exist in the matched location
     */
    suspend operator fun invoke(deepLinkData: DeepLinkData): ResolvedDeepLink? {
        val locationsResult = repository.getLocations()

        if (locationsResult !is Result.Success) return null

        val locations = locationsResult.data ?: return null
        val matchingLocation = locations.find {
            it.name.equals(deepLinkData.locationName, ignoreCase = true)
        } ?: return null

        val validRoom = matchingLocation.rooms.find {
            it.equals(deepLinkData.room, ignoreCase = true)
        } ?: return null

        return ResolvedDeepLink(
            locationId = matchingLocation.id,
            locationName = matchingLocation.name,
            room = validRoom
        )
    }
}
