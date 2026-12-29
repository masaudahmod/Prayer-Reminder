package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.amalDataStore: DataStore<Preferences> by preferencesDataStore(name = "amal_settings")

data class TasbihState(
    val selectedDhikrId: String = "subhanallah",
    val currentCount: Int = 0,
    val targetCount: Int = 33, // 33, 99, or 0 for unlimited
    val lifetimeTotal: Long = 0L,
)

class AmalPreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_DHIKR = stringPreferencesKey("tasbih_dhikr_id")
        val CURRENT_COUNT = intPreferencesKey("tasbih_current_count")
        val TARGET_COUNT = intPreferencesKey("tasbih_target_count")
        val LIFETIME_TOTAL = longPreferencesKey("tasbih_lifetime_total")
    }

    val tasbihFlow: Flow<TasbihState> = context.amalDataStore.data.map { prefs ->
        TasbihState(
            selectedDhikrId = prefs[Keys.SELECTED_DHIKR] ?: "subhanallah",
            currentCount = prefs[Keys.CURRENT_COUNT] ?: 0,
            targetCount = prefs[Keys.TARGET_COUNT] ?: 33,
            lifetimeTotal = prefs[Keys.LIFETIME_TOTAL] ?: 0L,
        )
    }

    suspend fun increment(): Boolean {
        var reachedTarget = false
        context.amalDataStore.edit { prefs ->
            val current = prefs[Keys.CURRENT_COUNT] ?: 0
            val target = prefs[Keys.TARGET_COUNT] ?: 33
            val total = prefs[Keys.LIFETIME_TOTAL] ?: 0L

            val nextCount = current + 1
            if (target > 0 && nextCount == target) {
                reachedTarget = true
            }
            prefs[Keys.CURRENT_COUNT] = if (target > 0 && current >= target) 1 else nextCount
            prefs[Keys.LIFETIME_TOTAL] = total + 1L
        }
        return reachedTarget
    }

    suspend fun selectDhikr(dhikrId: String) {
        context.amalDataStore.edit { prefs ->
            prefs[Keys.SELECTED_DHIKR] = dhikrId
        }
    }

    suspend fun setTarget(target: Int) {
        context.amalDataStore.edit { prefs ->
            prefs[Keys.TARGET_COUNT] = target
        }
    }

    suspend fun resetCurrentCount() {
        context.amalDataStore.edit { prefs ->
            prefs[Keys.CURRENT_COUNT] = 0
        }
    }
}
