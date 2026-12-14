package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CasinoRepository
import com.example.data.DailyClaimResult
import com.example.data.MissionEntity
import com.example.data.PlayerWalletEntity
import com.example.data.RewardHistoryEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class WheelSegment(
    val label: String,
    val coins: Long,
    val bonusSpins: Int
)

data class CasinoUiState(
    val isReady: Boolean = false,
    val wallet: PlayerWalletEntity = PlayerWalletEntity(),
    val missions: List<MissionEntity> = emptyList(),
    val history: List<RewardHistoryEntity> = emptyList(),
    val isDailyBonusReady: Boolean = false,
    val dailyBonusRemainingMs: Long = 0L,
    val upcomingStreakDay: Int = 1,
    val showDailyBonusModal: Boolean = false,
    val lastDailyClaim: DailyClaimResult? = null,
    val isWheelReady: Boolean = false,
    val wheelRemainingMs: Long = 0L,
    val isWheelSpinning: Boolean = false,
    val wheelTargetSegmentIndex: Int? = null,
    val lastWheelReward: WheelSegment? = null,
    val hapticsEnabled: Boolean = true,
    val bannerMessage: String? = null
)

class CasinoViewModel(private val repository: CasinoRepository) : ViewModel() {

    companion object {
        val WHEEL_SEGMENTS = listOf(
            WheelSegment("1,000 + 1 স্পিন", 1_000L, 1),
            WheelSegment("2,500 কয়েন", 2_500L, 0),
            WheelSegment("500 + 3 স্পিন", 500L, 3),
            WheelSegment("5,000 কয়েন", 5_000L, 0),
            WheelSegment("1,500 + 2 স্পিন", 1_500L, 2),
            WheelSegment("10,000 জ্যাকপট", 10_000L, 2),
            WheelSegment("750 + 4 স্পিন", 750L, 4),
            WheelSegment("3,500 + 1 স্পিন", 3_500L, 1)
        )
    }

    private val nowTickerFlow = MutableStateFlow(System.currentTimeMillis())
    private val modalStateFlow = MutableStateFlow(false)
    private val lastClaimFlow = MutableStateFlow<DailyClaimResult?>(null)
    private val wheelUiFlow = MutableStateFlow(WheelUiInternal())
    private val hapticsFlow = MutableStateFlow(true)
    private val bannerFlow = MutableStateFlow<String?>(null)
    private val initializedFlow = MutableStateFlow(false)

    private data class WheelUiInternal(
        val isSpinning: Boolean = false,
        val targetIndex: Int? = null,
        val lastReward: WheelSegment? = null
    )

    private var hasAutoCheckedDailyModal = false

    val uiState: StateFlow<CasinoUiState> = combine(
        repository.walletFlow,
        repository.missionsFlow,
        repository.historyFlow,
        nowTickerFlow,
        combine(modalStateFlow, lastClaimFlow, wheelUiFlow, hapticsFlow, bannerFlow) { modal, claim, wheel, haptics, banner ->
            ExtraUiBundle(modal, claim, wheel, haptics, banner)
        },
        initializedFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val wallet = values[0] as PlayerWalletEntity
        @Suppress("UNCHECKED_CAST")
        val missions = values[1] as List<MissionEntity>
        @Suppress("UNCHECKED_CAST")
        val history = values[2] as List<RewardHistoryEntity>
        val now = values[3] as Long
        val extra = values[4] as ExtraUiBundle
        val ready = values[5] as Boolean

        val dailyReady = repository.isDailyLoginReady(wallet, now)
        val dailyRem = repository.getNextDailyLoginRemainingMs(wallet, now)
        val upcomingDay = repository.getUpcomingStreakDay(wallet, now)
        val wheelReady = repository.isWheelSpinReady(wallet, now)
        val wheelRem = repository.getNextWheelRemainingMs(wallet, now)

        CasinoUiState(
            isReady = ready,
            wallet = wallet,
            missions = missions,
            history = history,
            isDailyBonusReady = dailyReady,
            dailyBonusRemainingMs = dailyRem,
            upcomingStreakDay = upcomingDay,
            showDailyBonusModal = extra.showModal,
            lastDailyClaim = extra.lastClaim,
            isWheelReady = wheelReady,
            wheelRemainingMs = wheelRem,
            isWheelSpinning = extra.wheel.isSpinning,
            wheelTargetSegmentIndex = extra.wheel.targetIndex,
            lastWheelReward = extra.wheel.lastReward,
            hapticsEnabled = extra.haptics,
            bannerMessage = extra.banner
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CasinoUiState()
    )

    private data class ExtraUiBundle(
        val showModal: Boolean,
        val lastClaim: DailyClaimResult?,
        val wheel: WheelUiInternal,
        val haptics: Boolean,
        val banner: String?
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            initializedFlow.value = true
            // Check 24h daily login bonus immediately when app opens
            repository.walletFlow.collect { wallet ->
                if (!hasAutoCheckedDailyModal) {
                    hasAutoCheckedDailyModal = true
                    if (repository.isDailyLoginReady(wallet, System.currentTimeMillis())) {
                        modalStateFlow.value = true
                    }
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                nowTickerFlow.value = System.currentTimeMillis()
            }
        }
    }

    fun openDailyBonusModal() {
        lastClaimFlow.value = null
        modalStateFlow.value = true
    }

    fun dismissDailyBonusModal() {
        modalStateFlow.value = false
        lastClaimFlow.value = null
    }

    fun claimDailyBonus() {
        viewModelScope.launch {
            val result = repository.claimDailyLoginBonus()
            if (result != null) {
                lastClaimFlow.value = result
                bannerFlow.value = "দৈনিক বোনাস সংগৃহীত: +${result.coinsEarned} কয়েন এবং +${result.spinsEarned} বোনাস স্পিন!"
            }
        }
    }

    fun spinLuckyWheel() {
        val current = uiState.value
        if (!current.isWheelReady || current.isWheelSpinning) return

        val chosenIndex = Random.nextInt(WHEEL_SEGMENTS.size)
        val segment = WHEEL_SEGMENTS[chosenIndex]

        viewModelScope.launch {
            wheelUiFlow.value = WheelUiInternal(isSpinning = true, targetIndex = chosenIndex, lastReward = null)
            delay(3_200L)
            val saved = repository.recordWheelSpinReward(segment.coins, segment.bonusSpins)
            wheelUiFlow.value = WheelUiInternal(
                isSpinning = false,
                targetIndex = chosenIndex,
                lastReward = if (saved) segment else null
            )
            if (saved) {
                bannerFlow.value = "লাকি হুইল জয়: ${segment.label}!"
            }
        }
    }

    fun clearWheelResult() {
        wheelUiFlow.value = wheelUiFlow.value.copy(lastReward = null)
    }

    fun claimMission(missionId: String) {
        viewModelScope.launch {
            if (repository.claimMission(missionId)) {
                bannerFlow.value = "মিশন পুরস্কার আপনার ওয়ালেটে যোগ হয়েছে!"
            }
        }
    }

    fun refillCoins() {
        viewModelScope.launch {
            if (repository.emergencyCoinRefill()) {
                bannerFlow.value = "+৫০০ ফ্রি কয়েন যোগ করা হয়েছে!"
            } else {
                bannerFlow.value = "কয়েন ৫০০-এর কম হলেই রিফিল পাবেন।"
            }
        }
    }

    fun toggleHaptics() {
        hapticsFlow.value = !hapticsFlow.value
    }

    fun clearBanner() {
        bannerFlow.value = null
    }

    class Factory(private val repository: CasinoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CasinoViewModel(repository) as T
        }
    }
}
