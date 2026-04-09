package com.life360.apiclient

import java.io.File
import java.time.Instant
import java.util.Properties

/**
 * Reads and writes Life360 API credentials to local.properties.
 *
 * Credentials are stored with the "life360." prefix to avoid conflicts
 * with other properties (like sdk.dir for Android).
 */
class CredentialStore(
    private val file: File = File("local.properties")
) {
    companion object {
        private const val PREFIX = "life360."
        private const val KEY_CLIENT_ID = "${PREFIX}clientId"
        private const val KEY_CLIENT_SECRET = "${PREFIX}clientSecret"
        private const val KEY_PHONE = "${PREFIX}phone"
        private const val KEY_ACCESS_TOKEN = "${PREFIX}accessToken"
        private const val KEY_REFRESH_TOKEN = "${PREFIX}refreshToken"
        private const val KEY_EXPIRES_AT = "${PREFIX}expiresAt"
    }

    /**
     * Load credentials from local.properties.
     * Returns null if the file doesn't exist.
     */
    fun load(): Credentials? {
        if (!file.exists()) return null

        val props = Properties().apply {
            file.inputStream().use { load(it) }
        }

        return Credentials(
            clientId = props.getProperty(KEY_CLIENT_ID),
            clientSecret = props.getProperty(KEY_CLIENT_SECRET),
            phone = props.getProperty(KEY_PHONE),
            accessToken = props.getProperty(KEY_ACCESS_TOKEN),
            refreshToken = props.getProperty(KEY_REFRESH_TOKEN),
            expiresAt = props.getProperty(KEY_EXPIRES_AT)?.let {
                runCatching { Instant.parse(it) }.getOrNull()
            }
        )
    }

    /**
     * Save credentials to local.properties.
     * Preserves existing properties that don't have the life360.* prefix.
     */
    fun save(creds: Credentials) {
        val props = Properties()

        // Load existing properties to preserve them
        if (file.exists()) {
            file.inputStream().use { props.load(it) }
        }

        // Set life360 credentials
        creds.clientId?.let { props.setProperty(KEY_CLIENT_ID, it) }
        creds.clientSecret?.let { props.setProperty(KEY_CLIENT_SECRET, it) }
        creds.phone?.let { props.setProperty(KEY_PHONE, it) }
        creds.accessToken?.let { props.setProperty(KEY_ACCESS_TOKEN, it) }
        creds.refreshToken?.let { props.setProperty(KEY_REFRESH_TOKEN, it) }
        creds.expiresAt?.let { props.setProperty(KEY_EXPIRES_AT, it.toString()) }

        // Write back to file
        file.outputStream().use { props.store(it, null) }
    }

    /**
     * Clear all life360.* credentials from local.properties.
     * Preserves other properties.
     */
    fun clear() {
        if (!file.exists()) return

        val props = Properties()
        file.inputStream().use { props.load(it) }

        // Remove only life360.* properties
        props.stringPropertyNames()
            .filter { it.startsWith(PREFIX) }
            .forEach { props.remove(it) }

        file.outputStream().use { props.store(it, null) }
    }
}
