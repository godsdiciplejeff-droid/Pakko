package com.example.pakko.di

import com.example.pakko.BuildConfig
import com.example.pakko.data.remote.api.SupabaseAuthHeaders
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.auth.Auth
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.accept
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    /**
     * HttpClient for the Supabase REST API. Paths come from `ApiEndpoints`.
     * Requests with a body must set `contentType(ContentType.Application.Json)`.
     */
    @Provides
    @Singleton
    fun provideHttpClient(json: Json, auth: Auth): HttpClient = HttpClient(OkHttp) {
        expectSuccess = true // non-2xx responses throw ResponseException

        defaultRequest {
            url(BuildConfig.SUPABASE_URL.trimEnd('/') + "/")
            accept(ContentType.Application.Json)
        }
        install(SupabaseAuthHeaders) {
            apiKey = BuildConfig.SUPABASE_ANON_KEY
            accessToken = { auth.currentAccessTokenOrNull() }
        }
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            requestTimeoutMillis = 30_000
        }
        if (BuildConfig.DEBUG) {
            install(Logging) { level = LogLevel.INFO }
        }
    }
}
