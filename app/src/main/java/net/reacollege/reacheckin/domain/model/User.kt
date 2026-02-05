@file:OptIn(ExperimentalSerializationApi::class)

package net.reacollege.reacheckin.domain.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/**
 * User represents a person who can check in/out of rooms.
 * This is a data class - similar to a simple POJO/Bean in Java but with built-in
 * methods like equals(), hashCode(), toString(), and copy().
 *
 * @property id Unique identifier for the user
 * @property full_name The user's complete name (e.g., "Harry Nak")
 * @property location Name of the location/building where the user is checked in
 * @property checked Current check-in status (true = checked in, false = checked out)
 * @property room Name of the specific room within the location where the user is checked in
 *
 * @Serializable annotation enables automatic JSON conversion for network requests
 */
@Serializable
data class User(
    val id: Int,
    val full_name: String,
    val location: String,
//  @EncodeDefault means this field gets a default value during serialization
    @EncodeDefault val checked: Boolean = false,
    val room: String
)
