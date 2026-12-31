package com.example.pakko.data.remote.api

/**
 * Every backend path in one place, relative to the Supabase project URL
 * (the HttpClient's base URL).
 */
object ApiEndpoints {

    private const val REST = "rest/v1"

    const val PROFILES = "$REST/profiles"
    const val PACKAGES = "$REST/packages"
    const val TRACKING_EVENTS = "$REST/tracking_events"
    const val NOTIFICATION_PREFERENCES = "$REST/notification_preferences"
    const val DEVICES = "$REST/devices"
}
