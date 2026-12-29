package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.faragDataStore: DataStore<Preferences> by preferencesDataStore(name = "farag_prefs")

object PinHasher {
    private const val SALT = "farag_chat_vault_salt_v1:"
    val DEFAULT_PIN_HASH: String = hash("1234")

    fun hash(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((SALT + pin.trim()).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun matches(attempt: String, storedHash: String): Boolean {
        return hash(attempt) == storedHash
    }
}

data class UserPrefs(
    val isLoggedIn: Boolean = true,
    val username: String = "farag_alaa",
    val displayName: String = "فرج علاء",
    val bio: String = "مطور تطبيقات ومحب للقهوة وجولات اللايف ⚡",
    val avatarKey: String = "farag",
    val customAvatarUri: String = "",
    val darkMode: Boolean = true,
    val isRtl: Boolean = true,
    val vaultPinHash: String = PinHasher.DEFAULT_PIN_HASH,
    val isDefaultPin: Boolean = true,
    val vaultAutoLockEnabled: Boolean = true,
    val disguiseMode: Boolean = false,
    val focusMode: Boolean = false,
    val defaultAutoDelete: String = AutoDeleteTimer.OFF.name,
    val vibeMeterOptIn: Boolean = true,
    val offlineMode: Boolean = false,
    val totalVotesCast: Int = 18,
    val roundsWon: Int = 6,
    val pwaBannerDismissed: Boolean = false,
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USERNAME = stringPreferencesKey("username")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val BIO = stringPreferencesKey("bio")
        val AVATAR_KEY = stringPreferencesKey("avatar_key")
        val CUSTOM_AVATAR_URI = stringPreferencesKey("custom_avatar_uri")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val IS_RTL = booleanPreferencesKey("is_rtl")
        val LEGACY_VAULT_PIN = stringPreferencesKey("vault_pin")
        val VAULT_PIN_HASH = stringPreferencesKey("vault_pin_hash")
        val VAULT_AUTO_LOCK = booleanPreferencesKey("vault_auto_lock")
        val DISGUISE_MODE = booleanPreferencesKey("disguise_mode")
        val FOCUS_MODE = booleanPreferencesKey("focus_mode")
        val DEFAULT_AUTO_DELETE = stringPreferencesKey("default_auto_delete")
        val VIBE_METER_OPT_IN = booleanPreferencesKey("vibe_meter_opt_in")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode")
        val TOTAL_VOTES = intPreferencesKey("total_votes")
        val ROUNDS_WON = intPreferencesKey("rounds_won")
        val PWA_BANNER_DISMISSED = booleanPreferencesKey("pwa_banner_dismissed")
    }

    val userPrefs: Flow<UserPrefs> = context.faragDataStore.data.map { p ->
        val storedHash = p[Keys.VAULT_PIN_HASH]
            ?: p[Keys.LEGACY_VAULT_PIN]?.let { PinHasher.hash(it) }
            ?: PinHasher.DEFAULT_PIN_HASH
        UserPrefs(
            isLoggedIn = p[Keys.IS_LOGGED_IN] ?: true,
            username = p[Keys.USERNAME] ?: "farag_alaa",
            displayName = p[Keys.DISPLAY_NAME] ?: "فرج علاء",
            bio = p[Keys.BIO] ?: "مطور تطبيقات ومحب للقهوة وجولات اللايف ⚡",
            avatarKey = p[Keys.AVATAR_KEY] ?: "farag",
            customAvatarUri = p[Keys.CUSTOM_AVATAR_URI] ?: "",
            darkMode = p[Keys.DARK_MODE] ?: true,
            isRtl = p[Keys.IS_RTL] ?: true,
            vaultPinHash = storedHash,
            isDefaultPin = storedHash == PinHasher.DEFAULT_PIN_HASH,
            vaultAutoLockEnabled = p[Keys.VAULT_AUTO_LOCK] ?: true,
            disguiseMode = p[Keys.DISGUISE_MODE] ?: false,
            focusMode = p[Keys.FOCUS_MODE] ?: false,
            defaultAutoDelete = p[Keys.DEFAULT_AUTO_DELETE] ?: AutoDeleteTimer.OFF.name,
            vibeMeterOptIn = p[Keys.VIBE_METER_OPT_IN] ?: true,
            offlineMode = p[Keys.OFFLINE_MODE] ?: false,
            totalVotesCast = p[Keys.TOTAL_VOTES] ?: 18,
            roundsWon = p[Keys.ROUNDS_WON] ?: 6,
            pwaBannerDismissed = p[Keys.PWA_BANNER_DISMISSED] ?: false,
        )
    }

    suspend fun updateProfile(displayName: String, username: String, bio: String, avatarKey: String, customUri: String) {
        context.faragDataStore.edit { p ->
            p[Keys.IS_LOGGED_IN] = true
            p[Keys.DISPLAY_NAME] = displayName.ifBlank { "فرج علاء" }
            p[Keys.USERNAME] = username.ifBlank { "farag_alaa" }.removePrefix("@")
            p[Keys.BIO] = bio
            p[Keys.AVATAR_KEY] = avatarKey
            p[Keys.CUSTOM_AVATAR_URI] = customUri
        }
    }

    suspend fun setLoggedIn(loggedIn: Boolean) {
        context.faragDataStore.edit { it[Keys.IS_LOGGED_IN] = loggedIn }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.faragDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setRtl(enabled: Boolean) {
        context.faragDataStore.edit { it[Keys.IS_RTL] = enabled }
    }

    suspend fun setVaultPin(pin: String) {
        context.faragDataStore.edit { p ->
            p[Keys.VAULT_PIN_HASH] = PinHasher.hash(pin)
            p.remove(Keys.LEGACY_VAULT_PIN)
        }
    }

    suspend fun setVaultAutoLock(enabled: Boolean) {
        context.faragDataStore.edit { it[Keys.VAULT_AUTO_LOCK] = enabled }
    }

    suspend fun migrateLegacyPinIfNeeded() {
        context.faragDataStore.edit { p ->
            val legacy = p[Keys.LEGACY_VAULT_PIN]
            if (legacy != null) {
                p[Keys.VAULT_PIN_HASH] = PinHasher.hash(legacy)
                p.remove(Keys.LEGACY_VAULT_PIN)
            }
        }
    }

    suspend fun setDisguiseMode(enabled: Boolean) {
        context.faragDataStore.edit { it[Keys.DISGUISE_MODE] = enabled }
    }

    suspend fun setFocusMode(enabled: Boolean) {
        context.faragDataStore.edit { it[Keys.FOCUS_MODE] = enabled }
    }

    suspend fun setDefaultAutoDelete(timer: AutoDeleteTimer) {
        context.faragDataStore.edit { it[Keys.DEFAULT_AUTO_DELETE] = timer.name }
    }

    suspend fun setVibeMeterOptIn(enabled: Boolean) {
        context.faragDataStore.edit { it[Keys.VIBE_METER_OPT_IN] = enabled }
    }

    suspend fun setOfflineMode(enabled: Boolean) {
        context.faragDataStore.edit { it[Keys.OFFLINE_MODE] = enabled }
    }

    suspend fun incrementVotes() {
        context.faragDataStore.edit { p ->
            val current = p[Keys.TOTAL_VOTES] ?: 18
            p[Keys.TOTAL_VOTES] = current + 1
            if ((current + 1) % 3 == 0) {
                p[Keys.ROUNDS_WON] = (p[Keys.ROUNDS_WON] ?: 6) + 1
            }
        }
    }

    suspend fun dismissPwaBanner() {
        context.faragDataStore.edit { it[Keys.PWA_BANNER_DISMISSED] = true }
    }
}
