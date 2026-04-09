package com.life360.apiclient

import java.time.Instant

/**
 * Stored credentials for Life360 API authentication.
 */
data class Credentials(
    val clientId: String?,
    val clientSecret: String?,
    val phone: String?,
    val accessToken: String?,
    val refreshToken: String? = null,
    val expiresAt: Instant? = null
) {
    /**
     * Check if the access token has expired.
     * Returns true if expired or no expiry time is set.
     */
    fun isExpired(): Boolean {
        return expiresAt?.isBefore(Instant.now()) ?: true
    }
}

/**
 * Token response from login API.
 */
data class TokenResponse(
    val accessToken: String,
    val refreshToken: String?,
    val expiresAt: Instant?
)
