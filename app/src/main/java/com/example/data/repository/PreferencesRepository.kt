package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kavachDataStore: DataStore<Preferences> by preferencesDataStore(name = "kavach_prefs")

data class LocalAppPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val onboardingCompleted: Boolean = false,
    val guestModeActive: Boolean = false,
    val consentSaveScanMetadata: Boolean = true,
    val consentCloudAiAnalysis: Boolean = false,
    val notifyFamilyInvites: Boolean = true,
    val notifyFamilyAlerts: Boolean = true,
    val notifyLearningReminders: Boolean = false,
    val notifyProductUpdates: Boolean = false,
    val localCompletedModuleIds: Set<String> = emptySet(),
    val simpleModeEnabled: Boolean = false,
    val customPanicPhrase: String = ""
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val GUEST_MODE = booleanPreferencesKey("guest_mode")
        val CONSENT_SAVE_METADATA = booleanPreferencesKey("consent_save_metadata")
        val CONSENT_CLOUD_AI = booleanPreferencesKey("consent_cloud_ai")
        val NOTIFY_FAMILY_INVITES = booleanPreferencesKey("notify_family_invites")
        val NOTIFY_FAMILY_ALERTS = booleanPreferencesKey("notify_family_alerts")
        val NOTIFY_LEARNING = booleanPreferencesKey("notify_learning")
        val NOTIFY_UPDATES = booleanPreferencesKey("notify_updates")
        val LOCAL_COMPLETED_MODULES = stringSetPreferencesKey("local_completed_modules")
        val SIMPLE_MODE = booleanPreferencesKey("simple_mode_enabled")
        val CUSTOM_PANIC_PHRASE = stringPreferencesKey("custom_panic_phrase")
    }

    val preferencesFlow: Flow<LocalAppPreferences> = context.kavachDataStore.data.map { prefs ->
        LocalAppPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            themeMode = AppThemeMode.fromCode(prefs[Keys.THEME_MODE]),
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            guestModeActive = prefs[Keys.GUEST_MODE] ?: false,
            consentSaveScanMetadata = prefs[Keys.CONSENT_SAVE_METADATA] ?: true,
            consentCloudAiAnalysis = prefs[Keys.CONSENT_CLOUD_AI] ?: false,
            notifyFamilyInvites = prefs[Keys.NOTIFY_FAMILY_INVITES] ?: true,
            notifyFamilyAlerts = prefs[Keys.NOTIFY_FAMILY_ALERTS] ?: true,
            notifyLearningReminders = prefs[Keys.NOTIFY_LEARNING] ?: false,
            notifyProductUpdates = prefs[Keys.NOTIFY_UPDATES] ?: false,
            localCompletedModuleIds = prefs[Keys.LOCAL_COMPLETED_MODULES] ?: emptySet(),
            simpleModeEnabled = prefs[Keys.SIMPLE_MODE] ?: false,
            customPanicPhrase = prefs[Keys.CUSTOM_PANIC_PHRASE] ?: ""
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.kavachDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.kavachDataStore.edit { it[Keys.THEME_MODE] = mode.code }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.kavachDataStore.edit { it[Keys.ONBOARDING_DONE] = completed }
    }

    suspend fun setGuestMode(active: Boolean) {
        context.kavachDataStore.edit { it[Keys.GUEST_MODE] = active }
    }

    suspend fun setPrivacyConsents(saveMetadata: Boolean, allowCloudAi: Boolean) {
        context.kavachDataStore.edit {
            it[Keys.CONSENT_SAVE_METADATA] = saveMetadata
            it[Keys.CONSENT_CLOUD_AI] = allowCloudAi
        }
    }

    suspend fun setNotificationPreferences(
        familyInvites: Boolean,
        familyAlerts: Boolean,
        learningReminders: Boolean,
        productUpdates: Boolean
    ) {
        context.kavachDataStore.edit {
            it[Keys.NOTIFY_FAMILY_INVITES] = familyInvites
            it[Keys.NOTIFY_FAMILY_ALERTS] = familyAlerts
            it[Keys.NOTIFY_LEARNING] = learningReminders
            it[Keys.NOTIFY_UPDATES] = productUpdates
        }
    }

    suspend fun markLocalModuleCompleted(moduleId: String) {
        context.kavachDataStore.edit { prefs ->
            val current = prefs[Keys.LOCAL_COMPLETED_MODULES] ?: emptySet()
            prefs[Keys.LOCAL_COMPLETED_MODULES] = current + moduleId
        }
    }

    suspend fun setSimpleMode(enabled: Boolean) {
        context.kavachDataStore.edit { it[Keys.SIMPLE_MODE] = enabled }
    }

    suspend fun setCustomPanicPhrase(phrase: String) {
        context.kavachDataStore.edit { it[Keys.CUSTOM_PANIC_PHRASE] = phrase.trim().take(120) }
    }

    suspend fun clearAllLocal() {
        context.kavachDataStore.edit { it.clear() }
    }
}
