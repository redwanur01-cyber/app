package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dmsDataStore: DataStore<Preferences> by preferencesDataStore(name = "fortune_crop_prefs")

data class DmsPreferences(
    val forceOfflineMode: Boolean = false,
    val lastSyncTimestamp: Long = System.currentTimeMillis() - 18 * 60_000L,
    val notifyOrders: Boolean = true,
    val notifyLowStock: Boolean = true,
    val notifyPayments: Boolean = true,
    val notifySync: Boolean = true,
    val notifyAdvisory: Boolean = true,
    val pushEnabled: Boolean = true,
    val currencySymbol: String = "৳",
    val themeMode: String = "SYSTEM", // SYSTEM, LIGHT, DARK
    val autoSyncOnReconnect: Boolean = true,
    val languageCode: String = "EN", // EN, BN
    val isLoggedIn: Boolean = false,
    val userRole: String = "COMPANY", // COMPANY, DEALER, OFFICER
    val userDisplayName: String = "Fortune Crop HQ",
    val userIdentifier: String = "admin@fortunecrop.com",
    // Company Profile & Branding
    val companyName: String = "Fortune Crop Science",
    val companyAddress: String = "House 14, Road 7, Agro Park, Bogura-5800",
    val companyPhone: String = "+880 1711-000450",
    val companyEmail: String = "info@fortunecrop.com",
    val companyLogoPath: String = "",
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val FORCE_OFFLINE = booleanPreferencesKey("force_offline_mode")
        val LAST_SYNC = longPreferencesKey("last_sync_timestamp")
        val NOTIFY_ORDERS = booleanPreferencesKey("notify_orders")
        val NOTIFY_LOW_STOCK = booleanPreferencesKey("notify_low_stock")
        val NOTIFY_PAYMENTS = booleanPreferencesKey("notify_payments")
        val NOTIFY_SYNC = booleanPreferencesKey("notify_sync")
        val NOTIFY_ADVISORY = booleanPreferencesKey("notify_advisory")
        val PUSH_ENABLED = booleanPreferencesKey("push_enabled")
        val CURRENCY = stringPreferencesKey("currency_symbol")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AUTO_SYNC = booleanPreferencesKey("auto_sync_reconnect")
        val LANGUAGE = stringPreferencesKey("language_code")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_ROLE = stringPreferencesKey("user_role")
        val USER_NAME = stringPreferencesKey("user_display_name")
        val USER_IDENTIFIER = stringPreferencesKey("user_identifier")
        val COMPANY_NAME = stringPreferencesKey("company_name")
        val COMPANY_ADDRESS = stringPreferencesKey("company_address")
        val COMPANY_PHONE = stringPreferencesKey("company_phone")
        val COMPANY_EMAIL = stringPreferencesKey("company_email")
        val COMPANY_LOGO_PATH = stringPreferencesKey("company_logo_path")
    }

    val preferencesFlow: Flow<DmsPreferences> = context.dmsDataStore.data.map { prefs ->
        DmsPreferences(
            forceOfflineMode = prefs[Keys.FORCE_OFFLINE] ?: false,
            lastSyncTimestamp = prefs[Keys.LAST_SYNC] ?: (System.currentTimeMillis() - 18 * 60_000L),
            notifyOrders = prefs[Keys.NOTIFY_ORDERS] ?: true,
            notifyLowStock = prefs[Keys.NOTIFY_LOW_STOCK] ?: true,
            notifyPayments = prefs[Keys.NOTIFY_PAYMENTS] ?: true,
            notifySync = prefs[Keys.NOTIFY_SYNC] ?: true,
            notifyAdvisory = prefs[Keys.NOTIFY_ADVISORY] ?: true,
            pushEnabled = prefs[Keys.PUSH_ENABLED] ?: true,
            currencySymbol = prefs[Keys.CURRENCY] ?: "৳",
            themeMode = prefs[Keys.THEME_MODE] ?: "SYSTEM",
            autoSyncOnReconnect = prefs[Keys.AUTO_SYNC] ?: true,
            languageCode = prefs[Keys.LANGUAGE] ?: "EN",
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            userRole = prefs[Keys.USER_ROLE] ?: "COMPANY",
            userDisplayName = prefs[Keys.USER_NAME] ?: "Fortune Crop HQ",
            userIdentifier = prefs[Keys.USER_IDENTIFIER] ?: "admin@fortunecrop.com",
            companyName = prefs[Keys.COMPANY_NAME] ?: "Fortune Crop Science",
            companyAddress = prefs[Keys.COMPANY_ADDRESS] ?: "House 14, Road 7, Agro Park, Bogura-5800",
            companyPhone = prefs[Keys.COMPANY_PHONE] ?: "+880 1711-000450",
            companyEmail = prefs[Keys.COMPANY_EMAIL] ?: "info@fortunecrop.com",
            companyLogoPath = prefs[Keys.COMPANY_LOGO_PATH] ?: "",
        )
    }

    suspend fun setForceOffline(offline: Boolean) {
        context.dmsDataStore.edit { it[Keys.FORCE_OFFLINE] = offline }
    }

    suspend fun setLastSyncTimestamp(ts: Long) {
        context.dmsDataStore.edit { it[Keys.LAST_SYNC] = ts }
    }

    suspend fun setCurrencySymbol(symbol: String) {
        context.dmsDataStore.edit { it[Keys.CURRENCY] = symbol }
    }

    suspend fun setThemeMode(mode: String) {
        context.dmsDataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setPushEnabled(enabled: Boolean) {
        context.dmsDataStore.edit { it[Keys.PUSH_ENABLED] = enabled }
    }

    suspend fun setAutoSync(enabled: Boolean) {
        context.dmsDataStore.edit { it[Keys.AUTO_SYNC] = enabled }
    }

    suspend fun setLanguage(code: String) {
        context.dmsDataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun saveSession(role: String, displayName: String, identifier: String) {
        context.dmsDataStore.edit {
            it[Keys.IS_LOGGED_IN] = true
            it[Keys.USER_ROLE] = role
            it[Keys.USER_NAME] = displayName
            it[Keys.USER_IDENTIFIER] = identifier
        }
    }

    suspend fun clearSession() {
        context.dmsDataStore.edit {
            it[Keys.IS_LOGGED_IN] = false
        }
    }

    suspend fun saveCompanyProfile(
        name: String,
        address: String,
        phone: String,
        email: String,
    ) {
        context.dmsDataStore.edit {
            it[Keys.COMPANY_NAME] = name.trim().ifBlank { "Fortune Crop Science" }
            it[Keys.COMPANY_ADDRESS] = address.trim()
            it[Keys.COMPANY_PHONE] = phone.trim()
            it[Keys.COMPANY_EMAIL] = email.trim()
        }
    }

    suspend fun saveCompanyLogoPath(path: String) {
        context.dmsDataStore.edit {
            it[Keys.COMPANY_LOGO_PATH] = path
        }
    }

    suspend fun setNotificationToggle(category: String, enabled: Boolean) {
        context.dmsDataStore.edit { prefs ->
            when (category) {
                NotificationCategory.ORDER -> prefs[Keys.NOTIFY_ORDERS] = enabled
                NotificationCategory.STOCK -> prefs[Keys.NOTIFY_LOW_STOCK] = enabled
                NotificationCategory.PAYMENT -> prefs[Keys.NOTIFY_PAYMENTS] = enabled
                NotificationCategory.SYNC -> prefs[Keys.NOTIFY_SYNC] = enabled
                NotificationCategory.ADVISORY -> prefs[Keys.NOTIFY_ADVISORY] = enabled
            }
        }
    }
}
