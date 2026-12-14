package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CasinoDao {
    @Query("SELECT * FROM player_wallet WHERE id = 1")
    fun observeWallet(): Flow<PlayerWalletEntity?>

    @Query("SELECT * FROM player_wallet WHERE id = 1")
    suspend fun getWalletOnce(): PlayerWalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWallet(wallet: PlayerWalletEntity)

    @Query("SELECT * FROM missions")
    fun observeMissions(): Flow<List<MissionEntity>>

    @Query("SELECT * FROM missions")
    suspend fun getMissionsOnce(): List<MissionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissions(missions: List<MissionEntity>)

    @Update
    suspend fun updateMission(mission: MissionEntity)

    @Query("SELECT * FROM reward_history ORDER BY timestamp DESC LIMIT 25")
    fun observeHistory(): Flow<List<RewardHistoryEntity>>

    @Insert
    suspend fun insertHistory(entry: RewardHistoryEntity)
}
