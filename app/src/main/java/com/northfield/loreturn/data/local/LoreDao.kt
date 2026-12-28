package com.northfield.loreturn.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LoreDao {

    @Query("SELECT * FROM campaigns ORDER BY updatedAtEpochMs DESC")
    fun observeCampaigns(): Flow<List<CampaignEntity>>

    @Query("SELECT COUNT(*) FROM campaigns")
    suspend fun campaignCount(): Int

    @Upsert
    suspend fun upsertCampaign(campaign: CampaignEntity)

    @Upsert
    suspend fun upsertCampaigns(campaigns: List<CampaignEntity>)

    @Query("SELECT * FROM combatants WHERE campaignId = :campaignId")
    fun observeCombatants(campaignId: String): Flow<List<CombatantEntity>>

    @Upsert
    suspend fun upsertCombatant(combatant: CombatantEntity)

    @Upsert
    suspend fun upsertCombatants(combatants: List<CombatantEntity>)

    @Query("DELETE FROM combatants WHERE id = :combatantId")
    suspend fun deleteCombatant(combatantId: String)

    @Query("DELETE FROM combatants WHERE campaignId = :campaignId AND role IN ('MONSTER', 'BOSS')")
    suspend fun clearMonstersForCampaign(campaignId: String)

    @Query("SELECT * FROM encounter_slots WHERE campaignId = :campaignId")
    fun observeEncounterSlots(campaignId: String): Flow<List<EncounterSlotEntity>>

    @Upsert
    suspend fun upsertEncounterSlot(slot: EncounterSlotEntity)

    @Upsert
    suspend fun upsertEncounterSlots(slots: List<EncounterSlotEntity>)

    @Query("DELETE FROM encounter_slots WHERE id = :slotId")
    suspend fun deleteEncounterSlot(slotId: String)

    @Query("DELETE FROM encounter_slots WHERE campaignId = :campaignId")
    suspend fun clearEncounterSlots(campaignId: String)

    @Query("SELECT * FROM npc_entries WHERE campaignId = :campaignId ORDER BY updatedAtEpochMs DESC")
    fun observeCodexEntries(campaignId: String): Flow<List<NpcEntity>>

    @Upsert
    suspend fun upsertCodexEntry(entry: NpcEntity)

    @Upsert
    suspend fun upsertCodexEntries(entries: List<NpcEntity>)

    @Query("DELETE FROM npc_entries WHERE id = :entryId")
    suspend fun deleteCodexEntry(entryId: String)

    @Query("SELECT * FROM combat_logs WHERE campaignId = :campaignId ORDER BY createdAtEpochMs DESC LIMIT 100")
    fun observeCombatLogs(campaignId: String): Flow<List<CombatLogEntity>>

    @Upsert
    suspend fun upsertCombatLog(log: CombatLogEntity)

    @Upsert
    suspend fun upsertCombatLogs(logs: List<CombatLogEntity>)
}
