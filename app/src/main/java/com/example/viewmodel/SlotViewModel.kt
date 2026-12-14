package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CasinoRepository
import com.example.data.PlayerWalletEntity
import com.example.game.SlotEngine
import com.example.game.SlotMachineConfig
import com.example.game.SlotSymbol
import com.example.game.SlotThemeId
import com.example.game.WinningLine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SlotUiState(
    val machine: SlotMachineConfig = SlotEngine.getMachine(SlotThemeId.NEON_777),
    val wallet: PlayerWalletEntity = PlayerWalletEntity(),
    val grid: List<List<SlotSymbol>> = SlotEngine.initialGrid(SlotEngine.getMachine(SlotThemeId.NEON_777)),
    val selectedBet: Long = 100L,
    val betOptions: List<Long> = listOf(50L, 100L, 250L, 500L, 1_000L),
    val isSpinning: Boolean = false,
    val lockedColumns: List<Boolean> = listOf(true, true, true),
    val winningLines: List<WinningLine> = emptyList(),
    val lastPayout: Long = 0L,
    val lastFreeSpinsWon: Int = 0,
    val isBigWin: Boolean = false,
    val cascadeMultiplier: Int = 1,
    val machineFreeSpins: Int = 0,
    val autoSpinActive: Boolean = false,
    val statusMessage: String? = null
)

class SlotViewModel(
    private val repository: CasinoRepository,
    themeId: SlotThemeId
) : ViewModel() {

    private val machineConfig = SlotEngine.getMachine(themeId)
    private val internalState = MutableStateFlow(
        InternalSlotState(
            grid = SlotEngine.initialGrid(machineConfig)
        )
    )
    private var autoSpinJob: Job? = null

    private data class InternalSlotState(
        val grid: List<List<SlotSymbol>>,
        val selectedBet: Long = 100L,
        val isSpinning: Boolean = false,
        val lockedColumns: List<Boolean> = listOf(true, true, true),
        val winningLines: List<WinningLine> = emptyList(),
        val lastPayout: Long = 0L,
        val lastFreeSpinsWon: Int = 0,
        val isBigWin: Boolean = false,
        val cascadeMultiplier: Int = 1,
        val machineFreeSpins: Int = 0,
        val autoSpinActive: Boolean = false,
        val statusMessage: String? = null
    )

    val uiState: StateFlow<SlotUiState> = combine(
        repository.walletFlow,
        internalState
    ) { wallet, local ->
        SlotUiState(
            machine = machineConfig,
            wallet = wallet,
            grid = local.grid,
            selectedBet = local.selectedBet,
            isSpinning = local.isSpinning,
            lockedColumns = local.lockedColumns,
            winningLines = local.winningLines,
            lastPayout = local.lastPayout,
            lastFreeSpinsWon = local.lastFreeSpinsWon,
            isBigWin = local.isBigWin,
            cascadeMultiplier = local.cascadeMultiplier,
            machineFreeSpins = local.machineFreeSpins,
            autoSpinActive = local.autoSpinActive,
            statusMessage = local.statusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SlotUiState(machine = machineConfig)
    )

    fun selectBet(bet: Long) {
        if (internalState.value.isSpinning) return
        internalState.value = internalState.value.copy(selectedBet = bet, statusMessage = null)
    }

    fun spin(useAccountBonusSpin: Boolean = false) {
        val current = uiState.value
        if (current.isSpinning) return

        val usingMachineFree = current.machineFreeSpins > 0
        val effectiveUseBonus = !usingMachineFree && useAccountBonusSpin
        val bet = if (effectiveUseBonus) 250L else current.selectedBet

        if (!usingMachineFree && !effectiveUseBonus && current.wallet.coins < bet) {
            internalState.value = internalState.value.copy(
                autoSpinActive = false,
                statusMessage = "কয়েন কম! ফ্রি রিফিল অথবা ডেইলি বোনাস নিন।"
            )
            return
        }
        if (effectiveUseBonus && current.wallet.bonusSpins <= 0) {
            internalState.value = internalState.value.copy(
                statusMessage = "কোনো বোনাস স্পিন বাকি নেই!"
            )
            return
        }

        viewModelScope.launch {
            performSingleSpin(
                bet = bet,
                usingMachineFree = usingMachineFree,
                usingAccountBonusSpin = effectiveUseBonus
            )
        }
    }

    fun toggleAutoSpin() {
        val current = internalState.value
        if (current.autoSpinActive) {
            autoSpinJob?.cancel()
            internalState.value = current.copy(autoSpinActive = false)
        } else {
            internalState.value = current.copy(autoSpinActive = true)
            autoSpinJob?.cancel()
            autoSpinJob = viewModelScope.launch {
                while (internalState.value.autoSpinActive) {
                    val snap = uiState.value
                    if (!snap.isSpinning) {
                        val usingMachineFree = snap.machineFreeSpins > 0
                        if (!usingMachineFree && snap.wallet.coins < snap.selectedBet) {
                            internalState.value = internalState.value.copy(
                                autoSpinActive = false,
                                statusMessage = "অটো স্পিন থামানো হয়েছে: পর্যাপ্ত কয়েন নেই"
                            )
                            break
                        }
                        performSingleSpin(
                            bet = snap.selectedBet,
                            usingMachineFree = usingMachineFree,
                            usingAccountBonusSpin = false
                        )
                    }
                    delay(900L)
                }
            }
        }
    }

    private suspend fun performSingleSpin(
        bet: Long,
        usingMachineFree: Boolean,
        usingAccountBonusSpin: Boolean
    ) {
        val prevState = internalState.value
        val activeMultiplier = if (machineConfig.supportsCascadingMultiplier) prevState.cascadeMultiplier else 1
        val result = SlotEngine.spin(machineConfig, bet, activeMultiplier)

        internalState.value = prevState.copy(
            isSpinning = true,
            lockedColumns = listOf(false, false, false),
            winningLines = emptyList(),
            lastPayout = 0L,
            lastFreeSpinsWon = 0,
            isBigWin = false,
            statusMessage = when {
                usingMachineFree -> "ফ্রি স্পিন চলছে!"
                usingAccountBonusSpin -> "বোনাস স্পিন ব্যবহৃত হচ্ছে..."
                else -> null
            }
        )

        // Tumbling animation frames across 3 reels with staggered locking
        for (tick in 0 until 8) {
            delay(85L)
            val randomFrame = List(3) { r ->
                List(3) { c ->
                    val lockCol0 = tick >= 4
                    val lockCol1 = tick >= 6
                    when {
                        c == 0 && lockCol0 -> result.grid[r][0]
                        c == 1 && lockCol1 -> result.grid[r][1]
                        else -> machineConfig.symbols.random()
                    }
                }
            }
            internalState.value = internalState.value.copy(
                grid = randomFrame,
                lockedColumns = listOf(tick >= 4, tick >= 6, false)
            )
        }

        // Persist outcome cleanly
        val deductedBonus = usingAccountBonusSpin
        val effectiveBetForDb = if (usingMachineFree || usingAccountBonusSpin) 0L else bet
        repository.recordSlotSpin(
            machineTitle = machineConfig.title,
            bet = effectiveBetForDb,
            payout = result.totalPayout,
            usedBonusSpin = deductedBonus,
            extraSpinsWon = 0
        )

        val nextCascade = if (machineConfig.supportsCascadingMultiplier) {
            if (result.totalPayout > 0L) {
                when (activeMultiplier) {
                    1 -> 2
                    2 -> 3
                    3 -> 5
                    else -> 5
                }
            } else {
                1
            }
        } else 1

        val nextMachineFreeSpins = (internalState.value.machineFreeSpins - if (usingMachineFree) 1 else 0) + result.freeSpinsWon

        val winSummary = when {
            result.totalPayout > 0L && result.freeSpinsWon > 0 ->
                "দারুণ জয়! +${result.totalPayout} কয়েন ও +${result.freeSpinsWon} ফ্রি স্পিন!"
            result.totalPayout > 0L ->
                "অভিনন্দন! আপনি +${result.totalPayout} কয়েন জিতেছেন!"
            result.freeSpinsWon > 0 ->
                "স্কারাব বোনাস! +${result.freeSpinsWon} ফ্রি স্পিন পেয়েছেন!"
            else -> null
        }

        internalState.value = internalState.value.copy(
            grid = result.grid,
            isSpinning = false,
            lockedColumns = listOf(true, true, true),
            winningLines = result.winningLines,
            lastPayout = result.totalPayout,
            lastFreeSpinsWon = result.freeSpinsWon,
            isBigWin = result.isBigWin,
            cascadeMultiplier = nextCascade,
            machineFreeSpins = nextMachineFreeSpins,
            statusMessage = winSummary
        )
    }

    fun dismissBigWin() {
        internalState.value = internalState.value.copy(isBigWin = false)
    }

    override fun onCleared() {
        autoSpinJob?.cancel()
        super.onCleared()
    }

    class Factory(
        private val repository: CasinoRepository,
        private val themeId: SlotThemeId
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SlotViewModel(repository, themeId) as T
        }
    }
}
