package net.reacollege.reacheckin.data.api

import kotlinx.serialization.json.Json
import net.reacollege.reacheckin.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * InitializeRetrofit is a singleton object that configures the HTTP client.
 * In Kotlin, 'object' creates a singleton - only one instance exists throughout the app.
 * This is similar to a static class in other languages.
 *
 * Retrofit is a library that converts HTTP API interfaces into actual network calls.
 */
object InitializeRetrofit {

    /**
     * Creates and configures the HTTP API client for check-in operations.
     * 'by lazy' means this is initialized only when first accessed (lazy loading).
     * This is thread-safe and ensures the expensive network setup happens only once.
     */
    val checkinApi: CheckinApi by lazy {
        Retrofit.Builder()
            // Set the base URL for all API calls - all endpoints are relative to this
            .baseUrl("${BuildConfig.API_BASE_URL}api/checkin/")
            // Configure JSON serialization - converts Kotlin objects to/from JSON automatically
            .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
            // Build the configured Retrofit instance
            .build()
            // Create an implementation of the CheckinApi interface
            .create(CheckinApi::class.java)
    }
}
