package com.life360.apiclient

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.Instant
import java.util.Base64
import java.util.concurrent.TimeUnit

/**
 * Handles phone-based login to Life360 API.
 *
 * Uses OAuth2 password grant with phone number as username and PIN as password.
 */
object PhoneLoginAuth {
    private val gson = Gson()

    // Use a browser-like User-Agent to avoid Cloudflare bot detection
    private const val USER_AGENT = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Perform phone login and return tokens.
     *
     * @param baseUrl API base URL (e.g., "https://develop.life360.com")
     * @param clientId OAuth client ID
     * @param clientSecret OAuth client secret
     * @param phone Phone number (e.g., "+14155551234")
     * @param pin PIN code (default "345678" for dev)
     */
    suspend fun login(
        baseUrl: String,
        clientId: String,
        clientSecret: String,
        phone: String,
        pin: String
    ): TokenResponse {
        val authHeader = createBasicAuthHeader(clientId, clientSecret)
        val tokenUrl = "${baseUrl.trimEnd('/')}/v3/oauth2/token.json"

        // Parse phone number: extract country code and number
        val (countryCode, phoneNumber) = parsePhoneNumber(phone)

        // OAuth2 password grant with phone + countryCode
        val body = FormBody.Builder()
            .add("grant_type", "password")
            .add("phone", phoneNumber)
            .add("countryCode", countryCode)
            .add("password", pin)
            .build()

        val request = Request.Builder()
            .url(tokenUrl)
            .addHeader("Authorization", authHeader)
            .addHeader("Accept", "application/json")
            .addHeader("User-Agent", USER_AGENT)
            .addHeader("Origin", baseUrl.trimEnd('/'))
            .addHeader("Referer", baseUrl.trimEnd('/') + "/")
            .post(body)
            .build()

        val response = try {
            client.newCall(request).execute()
        } catch (e: UnknownHostException) {
            throw NetworkException(
                "Cannot resolve hostname: ${e.message}\n" +
                "   - Check if you're connected to VPN (if internal hostname)\n" +
                "   - Verify the baseUrl is correct: $baseUrl"
            )
        } catch (e: SocketTimeoutException) {
            throw NetworkException("Connection timed out to $baseUrl - server may be unreachable")
        } catch (e: IOException) {
            throw NetworkException("Network error connecting to $baseUrl: ${e.message}")
        }

        if (!response.isSuccessful) {
            val contentType = response.header("Content-Type")
            val responseBody = response.body?.string() ?: ""
            val bodyPreview = if (responseBody.length > 500) responseBody.take(500) + "..." else responseBody
            throw AuthenticationException(
                "Login failed: ${response.code}\n" +
                "Content-Type: $contentType\n" +
                "Response: $bodyPreview"
            )
        }

        val contentType = response.header("Content-Type") ?: ""
        val tokenBody = response.body?.string()
            ?: throw AuthenticationException("Empty response from token endpoint")

        // Check if response is actually JSON
        if (!contentType.contains("json", ignoreCase = true)) {
            val bodyPreview = if (tokenBody.length > 500) tokenBody.take(500) + "..." else tokenBody
            throw AuthenticationException(
                "Expected JSON response but got: $contentType\n" +
                "Response: $bodyPreview"
            )
        }

        val tokenData = try {
            gson.fromJson(tokenBody, OAuthTokenResponse::class.java)
        } catch (e: Exception) {
            val bodyPreview = if (tokenBody.length > 500) tokenBody.take(500) + "..." else tokenBody
            throw AuthenticationException(
                "Failed to parse token response: ${e.message}\n" +
                "Response: $bodyPreview"
            )
        }

        return TokenResponse(
            accessToken = tokenData.accessToken,
            refreshToken = tokenData.refreshToken,
            expiresAt = tokenData.expiresIn?.let {
                Instant.now().plusSeconds(it.toLong())
            }
        )
    }

    private fun createBasicAuthHeader(clientId: String, clientSecret: String): String {
        val credentials = "$clientId:$clientSecret"
        val encoded = Base64.getEncoder().encodeToString(credentials.toByteArray())
        return "Basic $encoded"
    }

    /**
     * Parse phone number into country code and number.
     * Input: "+14155551234" -> ("1", "4155551234")
     * Input: "4155551234" -> ("1", "4155551234") // defaults to US
     */
    private fun parsePhoneNumber(phone: String): Pair<String, String> {
        val cleaned = phone.replace(Regex("[^0-9+]"), "")

        return when {
            // +1XXXXXXXXXX format (US/Canada)
            cleaned.startsWith("+1") && cleaned.length == 12 -> {
                "1" to cleaned.drop(2)
            }
            // +44XXXXXXXXXX format (UK)
            cleaned.startsWith("+44") -> {
                "44" to cleaned.drop(3)
            }
            // Other + prefixed numbers
            cleaned.startsWith("+") -> {
                // Try to extract country code (1-3 digits after +)
                val withoutPlus = cleaned.drop(1)
                when {
                    withoutPlus.length > 10 -> {
                        val countryCodeLen = withoutPlus.length - 10
                        withoutPlus.take(countryCodeLen) to withoutPlus.drop(countryCodeLen)
                    }
                    else -> "1" to withoutPlus // Default to US
                }
            }
            // No country code, assume US
            else -> "1" to cleaned
        }
    }

    // Response DTO for parsing OAuth token response
    private data class OAuthTokenResponse(
        @SerializedName("access_token") val accessToken: String,
        @SerializedName("refresh_token") val refreshToken: String?,
        @SerializedName("expires_in") val expiresIn: Int?,
        @SerializedName("token_type") val tokenType: String?
    )
}

/**
 * Exception thrown when authentication fails.
 */
class AuthenticationException(message: String) : Exception(message)

/**
 * Exception thrown when network operations fail.
 */
class NetworkException(message: String) : Exception(message)
