package com.northfield.loreturn.data.local

import androidx.room.TypeConverter
import com.northfield.loreturn.domain.model.CodexKind
import com.northfield.loreturn.domain.model.CombatantRole
import com.northfield.loreturn.domain.model.ConditionEffect
import com.northfield.loreturn.domain.model.Disposition
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

class LoreTypeConverters {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @TypeConverter
    fun fromConditionsList(value: List<ConditionEffect>): String =
        json.encodeToString(ListSerializer(ConditionEffect.serializer()), value)

    @TypeConverter
    fun toConditionsList(raw: String): List<ConditionEffect> = runCatching {
        if (raw.isBlank()) {
            emptyList()
        } else {
            json.decodeFromString(ListSerializer(ConditionEffect.serializer()), raw)
        }
    }.getOrDefault(emptyList())

    @TypeConverter
    fun fromCombatantRole(role: CombatantRole): String = role.name

    @TypeConverter
    fun toCombatantRole(raw: String): CombatantRole = runCatching {
        CombatantRole.valueOf(raw)
    }.getOrDefault(CombatantRole.MONSTER)

    @TypeConverter
    fun fromCodexKind(kind: CodexKind): String = kind.name

    @TypeConverter
    fun toCodexKind(raw: String): CodexKind = runCatching {
        CodexKind.valueOf(raw)
    }.getOrDefault(CodexKind.NPC)

    @TypeConverter
    fun fromDisposition(disposition: Disposition): String = disposition.name

    @TypeConverter
    fun toDisposition(raw: String): Disposition = runCatching {
        Disposition.valueOf(raw)
    }.getOrDefault(Disposition.NEUTRAL)
}
