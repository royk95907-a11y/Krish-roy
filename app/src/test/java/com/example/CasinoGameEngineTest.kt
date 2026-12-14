package com.example

import com.example.data.CasinoRepository
import com.example.data.PlayerWalletEntity
import com.example.game.HandCategory
import com.example.game.PlayingCard
import com.example.game.PokerEngine
import com.example.game.Rank
import com.example.game.SlotEngine
import com.example.game.SlotThemeId
import com.example.game.Suit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CasinoGameEngineTest {

    @Test
    fun pokerEngine_identifiesRoyalFlushFromSevenCards() {
        val cards = listOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            PlayingCard(Rank.KING, Suit.SPADES),
            PlayingCard(Rank.QUEEN, Suit.SPADES),
            PlayingCard(Rank.JACK, Suit.SPADES),
            PlayingCard(Rank.TEN, Suit.SPADES),
            PlayingCard(Rank.TWO, Suit.HEARTS),
            PlayingCard(Rank.SEVEN, Suit.CLUBS)
        )
        val result = PokerEngine.evaluateBest7Cards(cards)
        assertEquals(HandCategory.ROYAL_FLUSH, result.category)
    }

    @Test
    fun pokerEngine_distinguishesJacksOrBetterFromLowPair() {
        val jacks = listOf(
            PlayingCard(Rank.JACK, Suit.SPADES),
            PlayingCard(Rank.JACK, Suit.HEARTS),
            PlayingCard(Rank.TWO, Suit.CLUBS),
            PlayingCard(Rank.FIVE, Suit.DIAMONDS),
            PlayingCard(Rank.NINE, Suit.SPADES)
        )
        val deuces = listOf(
            PlayingCard(Rank.TWO, Suit.SPADES),
            PlayingCard(Rank.TWO, Suit.HEARTS),
            PlayingCard(Rank.FOUR, Suit.CLUBS),
            PlayingCard(Rank.SEVEN, Suit.DIAMONDS),
            PlayingCard(Rank.NINE, Suit.SPADES)
        )
        assertEquals(HandCategory.JACKS_OR_BETTER, PokerEngine.evaluateVideoPoker5Cards(jacks).category)
        assertEquals(HandCategory.ONE_PAIR, PokerEngine.evaluateVideoPoker5Cards(deuces).category)
    }

    @Test
    fun slotEngine_producesValid3x3GridForAllMachines() {
        SlotThemeId.entries.forEach { themeId ->
            val config = SlotEngine.getMachine(themeId)
            val result = SlotEngine.spin(config, bet = 100L, cascadeMultiplier = 2, random = Random(42))
            assertEquals(3, result.grid.size)
            assertTrue(result.grid.all { it.size == 3 })
            assertTrue(result.totalPayout >= 0L)
        }
    }

    @Test
    fun dailyBonus_enforces24HourCooldownAndStreakIncrement() {
        val repo = CasinoRepository(FakeCasinoDao())
        val baseTime = 1_700_000_000_000L

        val freshWallet = PlayerWalletEntity(lastDailyLoginAt = 0L, loginStreak = 0)
        assertTrue(repo.isDailyLoginReady(freshWallet, baseTime))
        assertEquals(1, repo.getUpcomingStreakDay(freshWallet, baseTime))

        val claimed12HoursAgo = PlayerWalletEntity(lastDailyLoginAt = baseTime, loginStreak = 1)
        assertFalse(repo.isDailyLoginReady(claimed12HoursAgo, baseTime + 12L * 3600L * 1000L))

        val claimed25HoursAgo = PlayerWalletEntity(lastDailyLoginAt = baseTime, loginStreak = 1)
        assertTrue(repo.isDailyLoginReady(claimed25HoursAgo, baseTime + 25L * 3600L * 1000L))
        assertEquals(2, repo.getUpcomingStreakDay(claimed25HoursAgo, baseTime + 25L * 3600L * 1000L))
    }

    private class FakeCasinoDao : com.example.data.CasinoDao {
        override fun observeWallet() = kotlinx.coroutines.flow.flowOf(null)
        override suspend fun getWalletOnce() = null
        override suspend fun upsertWallet(wallet: PlayerWalletEntity) {}
        override fun observeMissions() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.data.MissionEntity>())
        override suspend fun getMissionsOnce() = emptyList<com.example.data.MissionEntity>()
        override suspend fun insertMissions(missions: List<com.example.data.MissionEntity>) {}
        override suspend fun updateMission(mission: com.example.data.MissionEntity) {}
        override fun observeHistory() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.data.RewardHistoryEntity>())
        override suspend fun insertHistory(entry: com.example.data.RewardHistoryEntity) {}
    }
}
