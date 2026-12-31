package com.example.pakko.data.remote.api

import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.http.HttpHeaders

class SupabaseAuthHeadersConfig {
    lateinit var apiKey: String

    /** Returns the signed-in user's access token, or null when signed out. */
    var accessToken: () -> String? = { null }
}

/**
 * Adds the headers Supabase requires on every request. The user's JWT is used when signed in,
 * so Row Level Security sees `auth.uid()`; otherwise it falls back to the anon key.
 */
val SupabaseAuthHeaders = createClientPlugin("SupabaseAuthHeaders", ::SupabaseAuthHeadersConfig) {
    val apiKey = pluginConfig.apiKey
    val accessToken = pluginConfig.accessToken
    onRequest { request, _ ->
        request.headers["apikey"] = apiKey
        request.headers[HttpHeaders.Authorization] = "Bearer ${accessToken() ?: apiKey}"
    }
}
