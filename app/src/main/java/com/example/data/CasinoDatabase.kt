package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlayerWalletEntity::class, MissionEntity::class, RewardHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CasinoDatabase : RoomDatabase() {
    abstract fun casinoDao(): CasinoDao

    companion object {
        @Volatile
        private var INSTANCE: CasinoDatabase? = null

        fun getInstance(context: Context): CasinoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CasinoDatabase::class.java,
                    "royal_ace_casino.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
