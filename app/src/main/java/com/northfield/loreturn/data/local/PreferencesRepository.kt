package com.northfield.loreturn.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.loreDataStore: DataStore<Preferences> by preferencesDataStore(name = "lore_turn_prefs")

data class LorePreferences(
    val activeCampaignId: String = LoreSeedData.DEFAULT_CAMPAIGN_ID,
    val encounterTitle: String = "Ashen Keep Reliquary",
    val currentRound: Int = 2,
    val activeCombatantId: String? = "pc_lyra",
    val useDynamicColor: Boolean = false,
    val darkMode: Boolean = true,
    val playerSafeShare: Boolean = true,
    val proPreviewEnabled: Boolean = false,
    val cachedProEntitlement: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ACTIVE_CAMPAIGN_ID = stringPreferencesKey("active_campaign_id")
        val ENCOUNTER_TITLE = stringPreferencesKey("encounter_title")
        val CURRENT_ROUND = intPreferencesKey("current_round")
        val ACTIVE_COMBATANT_ID = stringPreferencesKey("active_combatant_id")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val PLAYER_SAFE_SHARE = booleanPreferencesKey("player_safe_share")
        val PRO_PREVIEW_ENABLED = booleanPreferencesKey("pro_preview_enabled")
        val CACHED_PRO_ENTITLEMENT = booleanPreferencesKey("cached_pro_entitlement")
        val LAST_SYNC_EPOCH_MS = longPreferencesKey("last_sync_epoch_ms")
    }

    val preferencesFlow: Flow<LorePreferences> = context.loreDataStore.data.map { prefs ->
        LorePreferences(
            activeCampaignId = prefs[Keys.ACTIVE_CAMPAIGN_ID] ?: LoreSeedData.DEFAULT_CAMPAIGN_ID,
            encounterTitle = prefs[Keys.ENCOUNTER_TITLE] ?: "Ashen Keep Reliquary",
            currentRound = prefs[Keys.CURRENT_ROUND] ?: 2,
            activeCombatantId = prefs[Keys.ACTIVE_COMBATANT_ID] ?: "pc_lyra",
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            playerSafeShare = prefs[Keys.PLAYER_SAFE_SHARE] ?: true,
            proPreviewEnabled = prefs[Keys.PRO_PREVIEW_ENABLED] ?: false,
            cachedProEntitlement = prefs[Keys.CACHED_PRO_ENTITLEMENT] ?: false,
            lastSyncEpochMs = prefs[Keys.LAST_SYNC_EPOCH_MS] ?: 0L,
        )
    }

    suspend fun getSnapshot(): LorePreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun updateCombatSession(
        campaignId: String,
        encounterTitle: String,
        round: Int,
        activeCombatantId: String?,
    ) = withContext(Dispatchers.IO) {
        context.loreDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_CAMPAIGN_ID] = campaignId
            prefs[Keys.ENCOUNTER_TITLE] = encounterTitle
            prefs[Keys.CURRENT_ROUND] = round
            if (activeCombatantId != null) {
                prefs[Keys.ACTIVE_COMBATANT_ID] = activeCombatantId
            } else {
                prefs.remove(Keys.ACTIVE_COMBATANT_ID)
            }
        }
    }

    suspend fun setActiveCampaign(campaignId: String) = withContext(Dispatchers.IO) {
        context.loreDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_CAMPAIGN_ID] = campaignId
        }
    }

    suspend fun setDarkMode(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.loreDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.loreDataStore.edit { prefs ->
            prefs[Keys.USE_DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun setPlayerSafeShare(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.loreDataStore.edit { prefs ->
            prefs[Keys.PLAYER_SAFE_SHARE] = enabled
        }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.loreDataStore.edit { prefs ->
            prefs[Keys.PRO_PREVIEW_ENABLED] = enabled
        }
    }

    suspend fun setCachedProEntitlement(entitled: Boolean) = withContext(Dispatchers.IO) {
        context.loreDataStore.edit { prefs ->
            prefs[Keys.CACHED_PRO_ENTITLEMENT] = entitled
        }
    }

    suspend fun setLastSyncEpochMs(epochMs: Long) = withContext(Dispatchers.IO) {
        context.loreDataStore.edit { prefs ->
            prefs[Keys.LAST_SYNC_EPOCH_MS] = epochMs
        }
    }
}
