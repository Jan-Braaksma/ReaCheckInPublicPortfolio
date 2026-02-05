package net.reacollege.reacheckin.domain.model

import kotlinx.serialization.Serializable

/**
 * Location represents a building or facility that contains multiple rooms.
 * This data class models the hierarchical relationship: Location -> Rooms -> Users
 *
 * @property id Unique identifier for the location
 * @property name Display name of the location (e.g., "Leeuwarden", "Groningen")
 * @property rooms List of room names available in this location
 *
 * @Serializable enables automatic JSON parsing from server responses
 */
@Serializable
data class Location(
    val id: Int,
    val name: String,
    val rooms: List<String>
)
