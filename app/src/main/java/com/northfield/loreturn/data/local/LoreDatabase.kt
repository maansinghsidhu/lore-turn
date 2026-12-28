package com.northfield.loreturn.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        CampaignEntity::class,
        CombatantEntity::class,
        EncounterSlotEntity::class,
        NpcEntity::class,
        CombatLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(LoreTypeConverters::class)
abstract class LoreDatabase : RoomDatabase() {

    abstract fun loreDao(): LoreDao

    companion object {
        @Volatile
        private var instance: LoreDatabase? = null

        fun getInstance(context: Context): LoreDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LoreDatabase::class.java,
                    "lore_turn.db",
                ).build().also { instance = it }
            }
    }
}
