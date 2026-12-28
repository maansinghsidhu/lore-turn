package com.northfield.loreturn.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.loreturn.domain.model.Campaign
import com.northfield.loreturn.domain.model.CodexKind
import com.northfield.loreturn.domain.model.CombatLogEvent
import com.northfield.loreturn.domain.model.Combatant
import com.northfield.loreturn.domain.model.CombatantRole
import com.northfield.loreturn.domain.model.ConditionEffect
import com.northfield.loreturn.domain.model.Disposition
import com.northfield.loreturn.domain.model.EncounterMonsterSlot
import com.northfield.loreturn.domain.model.NpcEntry

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey val id: String,
    val name: String,
    val settingTag: String,
    val partySize: Int,
    val partyLevel: Int,
    val encountersCompleted: Int,
    val totalDamageDealt: Int,
    val totalHealingDone: Int,
    val playerDowns: Int,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): Campaign = Campaign(
        id = id,
        name = name,
        settingTag = settingTag,
        partySize = partySize,
        partyLevel = partyLevel,
        encountersCompleted = encountersCompleted,
        totalDamageDealt = totalDamageDealt,
        totalHealingDone = totalHealingDone,
        playerDowns = playerDowns,
        updatedAtEpochMs = updatedAtEpochMs,
    )
}

fun Campaign.toEntity(): CampaignEntity = CampaignEntity(
    id = id,
    name = name,
    settingTag = settingTag,
    partySize = partySize,
    partyLevel = partyLevel,
    encountersCompleted = encountersCompleted,
    totalDamageDealt = totalDamageDealt,
    totalHealingDone = totalHealingDone,
    playerDowns = playerDowns,
    updatedAtEpochMs = updatedAtEpochMs,
)

@Entity(
    tableName = "combatants",
    foreignKeys = [
        ForeignKey(
            entity = CampaignEntity::class,
            parentColumns = ["id"],
            childColumns = ["campaignId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("campaignId")],
)
data class CombatantEntity(
    @PrimaryKey val id: String,
    val campaignId: String,
    val name: String,
    val role: CombatantRole,
    val initiativeTotal: Int,
    val dexModifier: Int,
    val initiativeBonus: Int,
    val maxHp: Int,
    val currentHp: Int,
    val tempHp: Int,
    val armorClass: Int,
    val isConcentrating: Boolean,
    val concentrationSpell: String,
    val deathSaveSuccesses: Int,
    val deathSaveFailures: Int,
    val conditions: List<ConditionEffect>,
    val notes: String,
) {
    fun toDomain(): Combatant = Combatant(
        id = id,
        campaignId = campaignId,
        name = name,
        role = role,
        initiativeTotal = initiativeTotal,
        dexModifier = dexModifier,
        initiativeBonus = initiativeBonus,
        maxHp = maxHp,
        currentHp = currentHp,
        tempHp = tempHp,
        armorClass = armorClass,
        isConcentrating = isConcentrating,
        concentrationSpell = concentrationSpell,
        deathSaveSuccesses = deathSaveSuccesses,
        deathSaveFailures = deathSaveFailures,
        conditions = conditions,
        notes = notes,
    )
}

fun Combatant.toEntity(): CombatantEntity = CombatantEntity(
    id = id,
    campaignId = campaignId,
    name = name,
    role = role,
    initiativeTotal = initiativeTotal,
    dexModifier = dexModifier,
    initiativeBonus = initiativeBonus,
    maxHp = maxHp,
    currentHp = currentHp,
    tempHp = tempHp,
    armorClass = armorClass,
    isConcentrating = isConcentrating,
    concentrationSpell = concentrationSpell,
    deathSaveSuccesses = deathSaveSuccesses,
    deathSaveFailures = deathSaveFailures,
    conditions = conditions,
    notes = notes,
)

@Entity(
    tableName = "encounter_slots",
    foreignKeys = [
        ForeignKey(
            entity = CampaignEntity::class,
            parentColumns = ["id"],
            childColumns = ["campaignId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("campaignId")],
)
data class EncounterSlotEntity(
    @PrimaryKey val id: String,
    val campaignId: String,
    val monsterName: String,
    val challengeRating: String,
    val xpPerMonster: Int,
    val count: Int,
    val maxHp: Int,
    val armorClass: Int,
    val dexModifier: Int,
) {
    fun toDomain(): EncounterMonsterSlot = EncounterMonsterSlot(
        id = id,
        campaignId = campaignId,
        monsterName = monsterName,
        challengeRating = challengeRating,
        xpPerMonster = xpPerMonster,
        count = count,
        maxHp = maxHp,
        armorClass = armorClass,
        dexModifier = dexModifier,
    )
}

fun EncounterMonsterSlot.toEntity(): EncounterSlotEntity = EncounterSlotEntity(
    id = id,
    campaignId = campaignId,
    monsterName = monsterName,
    challengeRating = challengeRating,
    xpPerMonster = xpPerMonster,
    count = count,
    maxHp = maxHp,
    armorClass = armorClass,
    dexModifier = dexModifier,
)

@Entity(
    tableName = "npc_entries",
    foreignKeys = [
        ForeignKey(
            entity = CampaignEntity::class,
            parentColumns = ["id"],
            childColumns = ["campaignId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("campaignId")],
)
data class NpcEntity(
    @PrimaryKey val id: String,
    val campaignId: String,
    val name: String,
    val kind: CodexKind,
    val titleOrRegion: String,
    val faction: String,
    val disposition: Disposition,
    val questHook: String,
    val secretDmNote: String,
    val voiceTranscript: String,
    val audioFilePath: String?,
    val audioDurationSec: Int,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): NpcEntry = NpcEntry(
        id = id,
        campaignId = campaignId,
        name = name,
        kind = kind,
        titleOrRegion = titleOrRegion,
        faction = faction,
        disposition = disposition,
        questHook = questHook,
        secretDmNote = secretDmNote,
        voiceTranscript = voiceTranscript,
        audioFilePath = audioFilePath,
        audioDurationSec = audioDurationSec,
        updatedAtEpochMs = updatedAtEpochMs,
    )
}

fun NpcEntry.toEntity(): NpcEntity = NpcEntity(
    id = id,
    campaignId = campaignId,
    name = name,
    kind = kind,
    titleOrRegion = titleOrRegion,
    faction = faction,
    disposition = disposition,
    questHook = questHook,
    secretDmNote = secretDmNote,
    voiceTranscript = voiceTranscript,
    audioFilePath = audioFilePath,
    audioDurationSec = audioDurationSec,
    updatedAtEpochMs = updatedAtEpochMs,
)

@Entity(
    tableName = "combat_logs",
    foreignKeys = [
        ForeignKey(
            entity = CampaignEntity::class,
            parentColumns = ["id"],
            childColumns = ["campaignId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("campaignId")],
)
data class CombatLogEntity(
    @PrimaryKey val id: String,
    val campaignId: String,
    val roundNumber: Int,
    val actorName: String,
    val summary: String,
    val damageDelta: Int,
    val createdAtEpochMs: Long,
) {
    fun toDomain(): CombatLogEvent = CombatLogEvent(
        id = id,
        campaignId = campaignId,
        roundNumber = roundNumber,
        actorName = actorName,
        summary = summary,
        damageDelta = damageDelta,
        createdAtEpochMs = createdAtEpochMs,
    )
}

fun CombatLogEvent.toEntity(): CombatLogEntity = CombatLogEntity(
    id = id,
    campaignId = campaignId,
    roundNumber = roundNumber,
    actorName = actorName,
    summary = summary,
    damageDelta = damageDelta,
    createdAtEpochMs = createdAtEpochMs,
)
