package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_wallet")
data class PlayerWalletEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Long = 10_000L,
    val bonusSpins: Int = 5,
    val totalWon: Long = 0L,
    val totalSpins: Int = 0,
    val pokerHandsPlayed: Int = 0,
    val pokerHandsWon: Int = 0,
    val biggestWin: Long = 0L,
    val loginStreak: Int = 0,
    val lastDailyLoginAt: Long = 0L,
    val lastWheelSpinAt: Long = 0L,
    val xp: Int = 0,
    val vipLevel: Int = 1
)

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val coinReward: Long,
    val spinReward: Int,
    val claimed: Boolean = false
)

@Entity(tableName = "reward_history")
data class RewardHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val coinsDelta: Long,
    val spinsDelta: Int = 0,
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
)
