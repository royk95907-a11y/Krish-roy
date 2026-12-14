package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.max

data class DailyRewardTier(
    val day: Int,
    val coins: Long,
    val bonusSpins: Int,
    val label: String
)

data class DailyClaimResult(
    val day: Int,
    val coinsEarned: Long,
    val spinsEarned: Int
)

class CasinoRepository(private val dao: CasinoDao) {

    companion object {
        const val DAILY_INTERVAL_MS: Long = 24L * 60L * 60L * 1000L
        const val STREAK_GRACE_MS: Long = 48L * 60L * 60L * 1000L

        val DAILY_REWARD_TIERS = listOf(
            DailyRewardTier(1, 1_500L, 3, "দিন ১"),
            DailyRewardTier(2, 2_500L, 4, "দিন ২"),
            DailyRewardTier(3, 4_000L, 5, "দিন ৩"),
            DailyRewardTier(4, 6_000L, 7, "দিন ৪"),
            DailyRewardTier(5, 8_500L, 8, "দিন ৫"),
            DailyRewardTier(6, 12_000L, 10, "দিন ৬"),
            DailyRewardTier(7, 25_000L, 15, "দিন ৭ মেগা")
        )

        private val DEFAULT_MISSIONS = listOf(
            MissionEntity(
                id = "spin_5",
                title = "স্লট স্পিনার",
                description = "যেকোনো স্লট মেশিনে ৫ বার স্পিন করুন",
                targetCount = 5,
                coinReward = 2_000L,
                spinReward = 2
            ),
            MissionEntity(
                id = "poker_3",
                title = "পোকার শার্ক",
                description = "পোকার টেবিলে ৩টি হ্যান্ড খেলুন",
                targetCount = 3,
                coinReward = 2_500L,
                spinReward = 3
            ),
            MissionEntity(
                id = "win_poker_1",
                title = "রয়্যাল জয়",
                description = "পোকারে অন্তত ১টি হ্যান্ড জিতুন",
                targetCount = 1,
                coinReward = 3_000L,
                spinReward = 3
            ),
            MissionEntity(
                id = "big_win_1",
                title = "জ্যাকপট হান্টার",
                description = "একবারে ১,৫০০+ কয়েন জিতুন",
                targetCount = 1,
                coinReward = 5_000L,
                spinReward = 5
            )
        )
    }

    val walletFlow: Flow<PlayerWalletEntity> = dao.observeWallet().map { it ?: PlayerWalletEntity() }
    val missionsFlow: Flow<List<MissionEntity>> = dao.observeMissions()
    val historyFlow: Flow<List<RewardHistoryEntity>> = dao.observeHistory()

    suspend fun ensureInitialized() {
        if (dao.getWalletOnce() == null) {
            dao.upsertWallet(PlayerWalletEntity())
            dao.insertHistory(
                RewardHistoryEntity(
                    title = "স্বাগতম বোনাস প্যাক",
                    coinsDelta = 10_000L,
                    spinsDelta = 5,
                    category = "DAILY_BONUS"
                )
            )
        }
        if (dao.getMissionsOnce().isEmpty()) {
            dao.insertMissions(DEFAULT_MISSIONS)
        }
    }

    fun isDailyLoginReady(wallet: PlayerWalletEntity, nowMs: Long = System.currentTimeMillis()): Boolean {
        return wallet.lastDailyLoginAt == 0L || (nowMs - wallet.lastDailyLoginAt) >= DAILY_INTERVAL_MS
    }

    fun getNextDailyLoginRemainingMs(wallet: PlayerWalletEntity, nowMs: Long = System.currentTimeMillis()): Long {
        if (wallet.lastDailyLoginAt == 0L) return 0L
        val elapsed = nowMs - wallet.lastDailyLoginAt
        return max(0L, DAILY_INTERVAL_MS - elapsed)
    }

    fun getUpcomingStreakDay(wallet: PlayerWalletEntity, nowMs: Long = System.currentTimeMillis()): Int {
        if (wallet.lastDailyLoginAt == 0L) return 1
        val elapsed = nowMs - wallet.lastDailyLoginAt
        if (elapsed > STREAK_GRACE_MS) return 1
        return (wallet.loginStreak % 7) + 1
    }

    fun isWheelSpinReady(wallet: PlayerWalletEntity, nowMs: Long = System.currentTimeMillis()): Boolean {
        return wallet.lastWheelSpinAt == 0L || (nowMs - wallet.lastWheelSpinAt) >= DAILY_INTERVAL_MS
    }

    fun getNextWheelRemainingMs(wallet: PlayerWalletEntity, nowMs: Long = System.currentTimeMillis()): Long {
        if (wallet.lastWheelSpinAt == 0L) return 0L
        val elapsed = nowMs - wallet.lastWheelSpinAt
        return max(0L, DAILY_INTERVAL_MS - elapsed)
    }

    suspend fun claimDailyLoginBonus(): DailyClaimResult? {
        val wallet = dao.getWalletOnce() ?: PlayerWalletEntity()
        val now = System.currentTimeMillis()
        if (!isDailyLoginReady(wallet, now)) return null

        val day = getUpcomingStreakDay(wallet, now)
        val tier = DAILY_REWARD_TIERS[(day - 1).coerceIn(0, 6)]
        val newXp = wallet.xp + 50
        val newVip = 1 + (newXp / 500)

        dao.upsertWallet(
            wallet.copy(
                coins = wallet.coins + tier.coins,
                bonusSpins = wallet.bonusSpins + tier.bonusSpins,
                loginStreak = day,
                lastDailyLoginAt = now,
                xp = newXp,
                vipLevel = newVip
            )
        )
        dao.insertHistory(
            RewardHistoryEntity(
                title = "ডেইলি লগইন বোনাস (${tier.label})",
                coinsDelta = tier.coins,
                spinsDelta = tier.bonusSpins,
                category = "DAILY_BONUS",
                timestamp = now
            )
        )
        return DailyClaimResult(day, tier.coins, tier.bonusSpins)
    }

    suspend fun recordWheelSpinReward(coins: Long, spins: Int): Boolean {
        val wallet = dao.getWalletOnce() ?: PlayerWalletEntity()
        val now = System.currentTimeMillis()
        if (!isWheelSpinReady(wallet, now)) return false

        val newXp = wallet.xp + 40
        dao.upsertWallet(
            wallet.copy(
                coins = wallet.coins + coins,
                bonusSpins = wallet.bonusSpins + spins,
                lastWheelSpinAt = now,
                xp = newXp,
                vipLevel = 1 + (newXp / 500)
            )
        )
        dao.insertHistory(
            RewardHistoryEntity(
                title = "লাকি বোনাস হুইল",
                coinsDelta = coins,
                spinsDelta = spins,
                category = "WHEEL",
                timestamp = now
            )
        )
        return true
    }

    suspend fun recordSlotSpin(
        machineTitle: String,
        bet: Long,
        payout: Long,
        usedBonusSpin: Boolean,
        extraSpinsWon: Int
    ): Boolean {
        val wallet = dao.getWalletOnce() ?: PlayerWalletEntity()
        if (usedBonusSpin && wallet.bonusSpins <= 0) return false
        if (!usedBonusSpin && wallet.coins < bet) return false

        val updatedCoins = if (usedBonusSpin) wallet.coins + payout else wallet.coins - bet + payout
        val updatedSpins = (wallet.bonusSpins - if (usedBonusSpin) 1 else 0) + extraSpinsWon
        val newXp = wallet.xp + 15
        val updatedWallet = wallet.copy(
            coins = max(0L, updatedCoins),
            bonusSpins = max(0, updatedSpins),
            totalWon = wallet.totalWon + payout,
            totalSpins = wallet.totalSpins + 1,
            biggestWin = max(wallet.biggestWin, payout),
            xp = newXp,
            vipLevel = 1 + (newXp / 500)
        )
        dao.upsertWallet(updatedWallet)

        if (payout > 0L || extraSpinsWon > 0) {
            dao.insertHistory(
                RewardHistoryEntity(
                    title = "$machineTitle জয়",
                    coinsDelta = payout,
                    spinsDelta = extraSpinsWon,
                    category = "SLOT"
                )
            )
        }

        incrementMission("spin_5", 1)
        if (payout >= 1_500L) {
            incrementMission("big_win_1", 1)
        }
        return true
    }

    suspend fun deductPokerBet(amount: Long): Boolean {
        val wallet = dao.getWalletOnce() ?: PlayerWalletEntity()
        if (wallet.coins < amount) return false
        dao.upsertWallet(wallet.copy(coins = wallet.coins - amount))
        return true
    }

    suspend fun settlePokerHand(
        gameTitle: String,
        payout: Long,
        won: Boolean
    ) {
        val wallet = dao.getWalletOnce() ?: PlayerWalletEntity()
        val newXp = wallet.xp + if (won) 35 else 10
        dao.upsertWallet(
            wallet.copy(
                coins = wallet.coins + payout,
                totalWon = wallet.totalWon + payout,
                pokerHandsPlayed = wallet.pokerHandsPlayed + 1,
                pokerHandsWon = wallet.pokerHandsWon + if (won) 1 else 0,
                biggestWin = max(wallet.biggestWin, payout),
                xp = newXp,
                vipLevel = 1 + (newXp / 500)
            )
        )
        if (payout > 0L) {
            dao.insertHistory(
                RewardHistoryEntity(
                    title = "$gameTitle পুরস্কার",
                    coinsDelta = payout,
                    spinsDelta = 0,
                    category = "POKER"
                )
            )
        }
        incrementMission("poker_3", 1)
        if (won) incrementMission("win_poker_1", 1)
        if (payout >= 1_500L) incrementMission("big_win_1", 1)
    }

    suspend fun claimMission(missionId: String): Boolean {
        val missions = dao.getMissionsOnce()
        val mission = missions.find { it.id == missionId } ?: return false
        if (mission.claimed || mission.currentCount < mission.targetCount) return false

        val wallet = dao.getWalletOnce() ?: PlayerWalletEntity()
        val newXp = wallet.xp + 60
        dao.upsertWallet(
            wallet.copy(
                coins = wallet.coins + mission.coinReward,
                bonusSpins = wallet.bonusSpins + mission.spinReward,
                xp = newXp,
                vipLevel = 1 + (newXp / 500)
            )
        )
        dao.updateMission(mission.copy(claimed = true))
        dao.insertHistory(
            RewardHistoryEntity(
                title = "মিশন: ${mission.title}",
                coinsDelta = mission.coinReward,
                spinsDelta = mission.spinReward,
                category = "MISSION"
            )
        )
        return true
    }

    suspend fun emergencyCoinRefill(): Boolean {
        val wallet = dao.getWalletOnce() ?: PlayerWalletEntity()
        if (wallet.coins >= 500L) return false
        dao.upsertWallet(wallet.copy(coins = wallet.coins + 500L))
        dao.insertHistory(
            RewardHistoryEntity(
                title = "ফ্রি কয়েন রিফিল",
                coinsDelta = 500L,
                spinsDelta = 0,
                category = "REFILL"
            )
        )
        return true
    }

    private suspend fun incrementMission(missionId: String, amount: Int) {
        val missions = dao.getMissionsOnce()
        val mission = missions.find { it.id == missionId } ?: return
        if (mission.claimed) return
        val next = (mission.currentCount + amount).coerceAtMost(mission.targetCount)
        if (next != mission.currentCount) {
            dao.updateMission(mission.copy(currentCount = next))
        }
    }
}
