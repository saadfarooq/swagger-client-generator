package com.life360.apiclient

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Life360 API client with persistent authentication.
 *
 * Usage in IntelliJ scratch file:
 * ```kotlin
 * // First time - logs in and saves credentials
 * val client = Life360ApiClient.create(
 *     baseUrl = "https://develop.life360.com",
 *     clientId = "abc123",
 *     clientSecret = "xyz789",
 *     phone = "+14155551234"
 * )
 *
 * // Next time - uses saved credentials
 * val client = Life360ApiClient.create(baseUrl = "https://develop.life360.com")
 *
 * // Create API interfaces
 * val meetupsApi = client.api<MeetupsRetrofitApi>()
 * ```
 */
class Life360ApiClient private constructor(
    val retrofit: Retrofit
) {
    companion object {
        /**
         * Create an authenticated API client.
         *
         * If saved credentials exist and are valid, they will be used.
         * Otherwise, login will be performed with the provided credentials.
         *
         * @param baseUrl API base URL (e.g., "https://develop.life360.com")
         * @param clientId OAuth client ID (required for first login, saved after)
         * @param clientSecret OAuth client secret (required for first login, saved after)
         * @param phone Phone number for login (required for first login, saved after)
         * @param pin PIN code, defaults to "345678"
         * @param enableLogging Enable HTTP request/response logging
         */
        suspend fun create(
            baseUrl: String,
            clientId: String? = null,
            clientSecret: String? = null,
            phone: String? = null,
            pin: String = "345678",
            enableLogging: Boolean = false
        ): Life360ApiClient {
            val store = CredentialStore()

            // Try to use saved credentials
            val saved = store.load()
            if (saved?.accessToken != null && !saved.isExpired()) {
                println("🔐 Using saved credentials from local.properties")
                return buildClient(baseUrl, saved.accessToken, enableLogging)
            }

            // Need to login - get credentials from params or saved values
            val id = clientId ?: saved?.clientId
                ?: throw IllegalArgumentException("clientId required for first login")
            val secret = clientSecret ?: saved?.clientSecret
                ?: throw IllegalArgumentException("clientSecret required for first login")
            val phoneNum = phone ?: saved?.phone
                ?: throw IllegalArgumentException("phone required for first login")

            println("🔑 Logging in with phone $phoneNum...")

            val tokens = PhoneLoginAuth.login(
                baseUrl = baseUrl,
                clientId = id,
                clientSecret = secret,
                phone = phoneNum,
                pin = pin
            )

            // Save everything for next time
            store.save(
                Credentials(
                    clientId = id,
                    clientSecret = secret,
                    phone = phoneNum,
                    accessToken = tokens.accessToken,
                    refreshToken = tokens.refreshToken,
                    expiresAt = tokens.expiresAt
                )
            )

            println("✅ Logged in! Credentials saved to local.properties")
            return buildClient(baseUrl, tokens.accessToken, enableLogging)
        }

        /**
         * Create a client with a manual access token.
         * Useful for testing or when you already have a token.
         */
        fun createWithToken(
            baseUrl: String,
            accessToken: String,
            enableLogging: Boolean = false
        ): Life360ApiClient {
            return buildClient(baseUrl, accessToken, enableLogging)
        }

        /**
         * Clear saved credentials from local.properties.
         */
        fun logout() {
            CredentialStore().clear()
            println("🚪 Credentials cleared from local.properties")
        }

        private fun buildClient(
            baseUrl: String,
            accessToken: String,
            enableLogging: Boolean
        ): Life360ApiClient {
            val authInterceptor = Interceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("Authorization", "Bearer $accessToken")
                    .build()
                chain.proceed(request)
            }

            val okHttpBuilder = OkHttpClient.Builder()
                .addInterceptor(authInterceptor)

            if (enableLogging) {
                val loggingInterceptor = HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
                okHttpBuilder.addInterceptor(loggingInterceptor)
            }

            val retrofit = Retrofit.Builder()
                .baseUrl(baseUrl.trimEnd('/') + "/")
                .client(okHttpBuilder.build())
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            return Life360ApiClient(retrofit)
        }
    }

    /**
     * Create a Retrofit API interface.
     *
     * Usage:
     * ```kotlin
     * val meetupsApi = client.api<MeetupsRetrofitApi>()
     * val response = meetupsApi.getMeetups(circleId)
     * ```
     */
    inline fun <reified T> api(): T = retrofit.create(T::class.java)
}
