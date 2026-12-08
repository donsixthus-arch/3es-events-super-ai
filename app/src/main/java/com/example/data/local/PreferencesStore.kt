package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.CurrencyUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "three_es_prefs")

data class UserPreferences(
    val businessName: String = "3ES EVENTS PALACE & SCHOOL",
    val businessLocation: String = "Moniya, Ibadan, Oyo State, Nigeria",
    val businessPhone: String = "+234 800 337 3836",
    val studentOrPlannerName: String = "3ES Hospitality Pro",
    val dailyAiCallsUsed: Int = 0,
    val dailyFreeLimit: Int = 50,
    val lastQuotaDate: String = "",
    val lastModelUsed: String = "gemini-3.8-flash",
    val cacheEnabled: Boolean = true,
) {
    val remainingDailyCalls: Int
        get() = (dailyFreeLimit - dailyAiCallsUsed).coerceAtLeast(0)
}

class PreferencesStore(private val context: Context) {
    private object Keys {
        val BUSINESS_NAME = stringPreferencesKey("business_name")
        val BUSINESS_LOCATION = stringPreferencesKey("business_location")
        val BUSINESS_PHONE = stringPreferencesKey("business_phone")
        val USER_NAME = stringPreferencesKey("user_name")
        val DAILY_AI_CALLS = intPreferencesKey("daily_ai_calls")
        val LAST_QUOTA_DATE = stringPreferencesKey("last_quota_date")
        val LAST_MODEL_USED = stringPreferencesKey("last_model_used")
        val CACHE_ENABLED = booleanPreferencesKey("cache_enabled")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val today = CurrencyUtils.todayKey()
        val savedDate = prefs[Keys.LAST_QUOTA_DATE] ?: today
        val calls = if (savedDate == today) prefs[Keys.DAILY_AI_CALLS] ?: 0 else 0
        UserPreferences(
            businessName = prefs[Keys.BUSINESS_NAME] ?: "3ES EVENTS PALACE & SCHOOL",
            businessLocation = prefs[Keys.BUSINESS_LOCATION] ?: "Moniya, Ibadan, Oyo State, Nigeria",
            businessPhone = prefs[Keys.BUSINESS_PHONE] ?: "+234 800 337 3836",
            studentOrPlannerName = prefs[Keys.USER_NAME] ?: "3ES Hospitality Pro",
            dailyAiCallsUsed = calls,
            lastQuotaDate = today,
            lastModelUsed = prefs[Keys.LAST_MODEL_USED] ?: "gemini-3.8-flash",
            cacheEnabled = prefs[Keys.CACHE_ENABLED] ?: true,
        )
    }

    suspend fun updateProfile(
        businessName: String,
        businessLocation: String,
        businessPhone: String,
        userName: String,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BUSINESS_NAME] = businessName.ifBlank { "3ES EVENTS PALACE & SCHOOL" }
            prefs[Keys.BUSINESS_LOCATION] = businessLocation.ifBlank { "Moniya, Ibadan, Oyo State, Nigeria" }
            prefs[Keys.BUSINESS_PHONE] = businessPhone
            prefs[Keys.USER_NAME] = userName.ifBlank { "3ES Hospitality Pro" }
        }
    }

    suspend fun setCacheEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CACHE_ENABLED] = enabled
        }
    }

    suspend fun recordAiCall(modelUsed: String) {
        val today = CurrencyUtils.todayKey()
        context.dataStore.edit { prefs ->
            val prevDate = prefs[Keys.LAST_QUOTA_DATE] ?: today
            val prevCalls = if (prevDate == today) prefs[Keys.DAILY_AI_CALLS] ?: 0 else 0
            prefs[Keys.LAST_QUOTA_DATE] = today
            prefs[Keys.DAILY_AI_CALLS] = prevCalls + 1
            prefs[Keys.LAST_MODEL_USED] = modelUsed
        }
    }
}
