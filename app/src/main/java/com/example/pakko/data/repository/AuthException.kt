package com.example.pakko.data.repository

/** Auth failures reported by the backend, with user-facing messages. */
sealed class AuthException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class InvalidCredentials : AuthException("Incorrect email or password")
    class EmailNotConfirmed : AuthException("Confirm your email before signing in")
    class EmailAlreadyRegistered : AuthException("An account with this email already exists")
    class WeakPassword : AuthException("Choose a stronger password")
    class RateLimited : AuthException("Too many attempts. Please wait a moment and try again.")
    class Network(cause: Throwable) : AuthException("Can't reach the server. Check your connection and try again.", cause)
    class Unknown(cause: Throwable) : AuthException("Something went wrong. Please try again.", cause)
}
