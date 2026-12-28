package com.northfield.loreturn.data.local

import com.northfield.loreturn.domain.model.Campaign
import com.northfield.loreturn.domain.model.CodexKind
import com.northfield.loreturn.domain.model.CombatLogEvent
import com.northfield.loreturn.domain.model.Combatant
import com.northfield.loreturn.domain.model.CombatantRole
import com.northfield.loreturn.domain.model.ConditionEffect
import com.northfield.loreturn.domain.model.Disposition
import com.northfield.loreturn.domain.model.EncounterMonsterSlot
import com.northfield.loreturn.domain.model.NpcEntry

object LoreSeedData {

    const val DEFAULT_CAMPAIGN_ID = "camp_emberveil"

    fun defaultCampaign(now: Long): Campaign = Campaign(
        id = DEFAULT_CAMPAIGN_ID,
        name = "Ashen Keep of Emberveil",
        settingTag = "5e High Fantasy",
        partySize = 4,
        partyLevel = 5,
        encountersCompleted = 6,
        totalDamageDealt = 412,
        totalHealingDone = 138,
        playerDowns = 2,
        updatedAtEpochMs = now,
    )

    fun defaultCombatants(campaignId: String = DEFAULT_CAMPAIGN_ID): List<Combatant> = listOf(
        Combatant(
            id = "pc_lyra",
            campaignId = campaignId,
            name = "Lyra Vance (Ranger)",
            role = CombatantRole.PLAYER,
            initiativeTotal = 21,
            dexModifier = 4,
            maxHp = 44,
            currentHp = 38,
            tempHp = 4,
            armorClass = 16,
            isConcentrating = true,
            concentrationSpell = "Hunter's Mark",
            conditions = listOf(ConditionEffect("c_mark", "Hunter's Mark", 8, isConcentration = true)),
            notes = "Sharpshooter · Darkvision 60ft",
        ),
        Combatant(
            id = "mon_wraith",
            campaignId = campaignId,
            name = "Ashbound Wraith",
            role = CombatantRole.BOSS,
            initiativeTotal = 18,
            dexModifier = 3,
            maxHp = 67,
            currentHp = 54,
            armorClass = 14,
            conditions = listOf(ConditionEffect("c_faerie", "Faerie Fire", 3)),
            notes = "Sunlight sensitivity · Life Drain +6",
        ),
        Combatant(
            id = "pc_torin",
            campaignId = campaignId,
            name = "Torin Ironbrow (Cleric)",
            role = CombatantRole.PLAYER,
            initiativeTotal = 15,
            dexModifier = 1,
            maxHp = 48,
            currentHp = 42,
            armorClass = 18,
            isConcentrating = true,
            concentrationSpell = "Bless",
            conditions = listOf(ConditionEffect("c_bless", "Bless", 5, isConcentration = true)),
            notes = "War Caster · Spirit Guardians ready",
        ),
        Combatant(
            id = "mon_cult1",
            campaignId = campaignId,
            name = "Obsidian Cultist #1",
            role = CombatantRole.MONSTER,
            initiativeTotal = 13,
            dexModifier = 1,
            maxHp = 18,
            currentHp = 14,
            armorClass = 13,
            notes = "Scimitar +3 · Dark Devotion",
        ),
        Combatant(
            id = "pc_seraphina",
            campaignId = campaignId,
            name = "Seraphina Thorne (Wizard)",
            role = CombatantRole.PLAYER,
            initiativeTotal = 11,
            dexModifier = 2,
            maxHp = 32,
            currentHp = 27,
            armorClass = 15,
            notes = "Shield slot 2/4 · Counterspell",
        ),
        Combatant(
            id = "mon_cult2",
            campaignId = campaignId,
            name = "Obsidian Cultist #2",
            role = CombatantRole.MONSTER,
            initiativeTotal = 9,
            dexModifier = 1,
            maxHp = 18,
            currentHp = 18,
            armorClass = 13,
            conditions = listOf(ConditionEffect("c_prone", "Prone", 1)),
            notes = "Flanking north archway",
        ),
    )

    fun defaultEncounterSlots(campaignId: String = DEFAULT_CAMPAIGN_ID): List<EncounterMonsterSlot> = listOf(
        EncounterMonsterSlot(
            id = "slot_seed_wraith",
            campaignId = campaignId,
            monsterName = "Shadow Wraith",
            challengeRating = "5",
            xpPerMonster = 1800,
            count = 1,
            maxHp = 67,
            armorClass = 13,
            dexModifier = 3,
        ),
        EncounterMonsterSlot(
            id = "slot_seed_cultist",
            campaignId = campaignId,
            monsterName = "Obsidian Cultist",
            challengeRating = "1/8",
            xpPerMonster = 25,
            count = 3,
            maxHp = 9,
            armorClass = 12,
            dexModifier = 1,
        ),
    )

    fun defaultCodexEntries(now: Long, campaignId: String = DEFAULT_CAMPAIGN_ID): List<NpcEntry> = listOf(
        NpcEntry(
            id = "npc_vesper",
            campaignId = campaignId,
            name = "Magistrate Vesper Quill",
            kind = CodexKind.NPC,
            titleOrRegion = "High Archivist · Silverhold",
            faction = "Silver Order",
            disposition = Disposition.ALLIED,
            questHook = "Needs the Sunstone Astrolabe recovered from the Sunken Vault before the eclipse.",
            secretDmNote = "Secretly forged the truce with the Obsidian Circle 12 years ago.",
            voiceTranscript = "Quiet raspy whisper; taps brass ring twice before speaking. " +
                "Warned the party not to trust the Harbor Guild.",
            updatedAtEpochMs = now,
        ),
        NpcEntry(
            id = "loc_emberveil",
            campaignId = campaignId,
            name = "Ashen Keep Reliquary",
            kind = CodexKind.LOCATION,
            titleOrRegion = "Sunken Tier · Blackwater Ridge",
            faction = "Obsidian Circle",
            disposition = Disposition.HOSTILE,
            questHook = "Brazier runes weaken necrotic immunity when doused with holy water.",
            secretDmNote = "Collapsed floor tile behind altar opens into the Smuggler's Cistern.",
            voiceTranscript = "Echoing stone hall, smell of sulfur and old beeswax.",
            updatedAtEpochMs = now - 60_000L,
        ),
        NpcEntry(
            id = "npc_garrett",
            campaignId = campaignId,
            name = "Captain Garrett Rook",
            kind = CodexKind.NPC,
            titleOrRegion = "Harbor Watch · Saltgate",
            faction = "City Watch",
            disposition = Disposition.NEUTRAL,
            questHook = "Offers 250 gp bounty for proof of cultist smuggling routes beneath Pier 4.",
            secretDmNote = "Owed gambling debts to the Thieves' Guild; easily bribed with favors.",
            voiceTranscript = "Gruff baritone, impatient, checks pocket watch mid-sentence.",
            updatedAtEpochMs = now - 120_000L,
        ),
    )

    fun defaultLogs(now: Long, campaignId: String = DEFAULT_CAMPAIGN_ID): List<CombatLogEvent> = listOf(
        CombatLogEvent(
            id = "log_seed_1",
            campaignId = campaignId,
            roundNumber = 2,
            actorName = "Lyra Vance (Ranger)",
            summary = "Longbow Volley dealt 13 damage to Ashbound Wraith",
            damageDelta = -13,
            createdAtEpochMs = now - 30_000L,
        ),
    )
}
