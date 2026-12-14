package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CasinoRepository
import com.example.data.PlayerWalletEntity
import com.example.game.EvaluatedHand
import com.example.game.HandCategory
import com.example.game.PlayingCard
import com.example.game.PokerEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HoldemStage {
    IDLE, PRE_FLOP, FLOP, TURN, RIVER, SHOWDOWN
}

enum class VideoPokerStage {
    IDLE, HOLD_DRAW, RESULT
}

data class HoldemUiState(
    val stage: HoldemStage = HoldemStage.IDLE,
    val anteBet: Long = 200L,
    val pot: Long = 0L,
    val playerCommitted: Long = 0L,
    val playerCards: List<PlayingCard> = emptyList(),
    val dealerCards: List<PlayingCard> = emptyList(),
    val communityCards: List<PlayingCard> = emptyList(),
    val playerEval: EvaluatedHand? = null,
    val dealerEval: EvaluatedHand? = null,
    val outcomeTitle: String? = null,
    val outcomePayout: Long = 0L,
    val playerWon: Boolean = false
)

data class VideoPokerUiState(
    val stage: VideoPokerStage = VideoPokerStage.IDLE,
    val bet: Long = 100L,
    val hand: List<PlayingCard> = emptyList(),
    val heldIndices: Set<Int> = emptySet(),
    val eval: EvaluatedHand? = null,
    val payout: Long = 0L,
    val message: String? = null
)

data class PokerCombinedState(
    val wallet: PlayerWalletEntity = PlayerWalletEntity(),
    val holdem: HoldemUiState = HoldemUiState(),
    val videoPoker: VideoPokerUiState = VideoPokerUiState(),
    val errorBanner: String? = null
)

class PokerViewModel(private val repository: CasinoRepository) : ViewModel() {

    private var holdemDeck = mutableListOf<PlayingCard>()
    private var fullCommunity = listOf<PlayingCard>()
    private var videoDeck = mutableListOf<PlayingCard>()

    private val holdemFlow = MutableStateFlow(HoldemUiState())
    private val videoPokerFlow = MutableStateFlow(VideoPokerUiState())
    private val errorFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PokerCombinedState> = combine(
        repository.walletFlow,
        holdemFlow,
        videoPokerFlow,
        errorFlow
    ) { wallet, holdem, vp, err ->
        PokerCombinedState(wallet, holdem, vp, err)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PokerCombinedState()
    )

    // --- TEXAS HOLD'EM VS DEALER ---

    fun selectHoldemAnte(ante: Long) {
        if (holdemFlow.value.stage != HoldemStage.IDLE && holdemFlow.value.stage != HoldemStage.SHOWDOWN) return
        holdemFlow.value = holdemFlow.value.copy(anteBet = ante)
    }

    fun startHoldemHand() {
        val state = holdemFlow.value
        val ante = state.anteBet
        viewModelScope.launch {
            if (!repository.deductPokerBet(ante)) {
                errorFlow.value = "পর্যাপ্ত কয়েন নেই! রিফিল বা বোনাস নিন।"
                return@launch
            }
            holdemDeck = PokerEngine.createShuffledDeck()
            val player = listOf(holdemDeck.removeAt(0), holdemDeck.removeAt(0))
            val dealer = listOf(holdemDeck.removeAt(0), holdemDeck.removeAt(0))
            fullCommunity = List(5) { holdemDeck.removeAt(0) }

            holdemFlow.value = HoldemUiState(
                stage = HoldemStage.PRE_FLOP,
                anteBet = ante,
                pot = ante * 2, // Dealer matches ante
                playerCommitted = ante,
                playerCards = player,
                dealerCards = dealer,
                communityCards = emptyList(),
                playerEval = null,
                dealerEval = null,
                outcomeTitle = "প্রি-ফ্লপ: চেক/কল অথবা রেইজ করুন",
                outcomePayout = 0L
            )
        }
    }

    fun holdemCheckOrCall() {
        advanceHoldemStage(extraBet = 0L)
    }

    fun holdemRaise() {
        val ante = holdemFlow.value.anteBet
        viewModelScope.launch {
            if (!repository.deductPokerBet(ante)) {
                errorFlow.value = "রেইজ করার জন্য পর্যাপ্ত কয়েন নেই!"
                return@launch
            }
            advanceHoldemStage(extraBet = ante)
        }
    }

    fun holdemFold() {
        val current = holdemFlow.value
        if (current.stage == HoldemStage.IDLE || current.stage == HoldemStage.SHOWDOWN) return
        viewModelScope.launch {
            repository.settlePokerHand("টেক্সাস হোল্ডেম", 0L, won = false)
            holdemFlow.value = current.copy(
                stage = HoldemStage.SHOWDOWN,
                communityCards = fullCommunity,
                outcomeTitle = "আপনি ফোল্ড করেছেন — ডিলার পট জিতেছে",
                outcomePayout = 0L,
                playerWon = false
            )
        }
    }

    private fun advanceHoldemStage(extraBet: Long) {
        val current = holdemFlow.value
        val newPot = current.pot + (extraBet * 2)
        val newCommitted = current.playerCommitted + extraBet

        when (current.stage) {
            HoldemStage.PRE_FLOP -> {
                val flop = fullCommunity.take(3)
                val playerEval = PokerEngine.evaluateBest7Cards(current.playerCards + flop)
                holdemFlow.value = current.copy(
                    stage = HoldemStage.FLOP,
                    pot = newPot,
                    playerCommitted = newCommitted,
                    communityCards = flop,
                    playerEval = playerEval,
                    outcomeTitle = "ফ্লপ: আপনার বর্তমান হ্যান্ড — ${playerEval.category.bengaliName}"
                )
            }
            HoldemStage.FLOP -> {
                val turn = fullCommunity.take(4)
                val playerEval = PokerEngine.evaluateBest7Cards(current.playerCards + turn)
                holdemFlow.value = current.copy(
                    stage = HoldemStage.TURN,
                    pot = newPot,
                    playerCommitted = newCommitted,
                    communityCards = turn,
                    playerEval = playerEval,
                    outcomeTitle = "টার্ন: আপনার বর্তমান হ্যান্ড — ${playerEval.category.bengaliName}"
                )
            }
            HoldemStage.TURN -> {
                val river = fullCommunity
                val playerEval = PokerEngine.evaluateBest7Cards(current.playerCards + river)
                holdemFlow.value = current.copy(
                    stage = HoldemStage.RIVER,
                    pot = newPot,
                    playerCommitted = newCommitted,
                    communityCards = river,
                    playerEval = playerEval,
                    outcomeTitle = "রিভার: চূড়ান্ত বাজি — ${playerEval.category.bengaliName}"
                )
            }
            HoldemStage.RIVER -> {
                val playerEval = PokerEngine.evaluateBest7Cards(current.playerCards + fullCommunity)
                val dealerEval = PokerEngine.evaluateBest7Cards(current.dealerCards + fullCommunity)
                val cmp = playerEval.compareTo(dealerEval)

                val payout: Long
                val title: String
                val won: Boolean
                when {
                    cmp > 0 -> {
                        payout = newPot
                        title = "আপনি জিতেছেন! (${playerEval.category.bengaliName})"
                        won = true
                    }
                    cmp == 0 -> {
                        payout = newCommitted
                        title = "টাই (স্প্লিট পট)! বাজি ফেরত"
                        won = false
                    }
                    else -> {
                        payout = 0L
                        title = "ডিলার জিতেছে (${dealerEval.category.bengaliName})"
                        won = false
                    }
                }

                viewModelScope.launch {
                    repository.settlePokerHand("টেক্সাস হোল্ডেম", payout, won)
                    holdemFlow.value = current.copy(
                        stage = HoldemStage.SHOWDOWN,
                        pot = newPot,
                        playerCommitted = newCommitted,
                        communityCards = fullCommunity,
                        playerEval = playerEval,
                        dealerEval = dealerEval,
                        outcomeTitle = title,
                        outcomePayout = payout,
                        playerWon = won
                    )
                }
            }
            else -> Unit
        }
    }

    // --- JACKS OR BETTER VIDEO POKER ---

    fun selectVideoPokerBet(bet: Long) {
        if (videoPokerFlow.value.stage == VideoPokerStage.HOLD_DRAW) return
        videoPokerFlow.value = videoPokerFlow.value.copy(bet = bet)
    }

    fun dealVideoPoker() {
        val current = videoPokerFlow.value
        if (current.stage == VideoPokerStage.HOLD_DRAW) return
        val bet = current.bet

        viewModelScope.launch {
            if (!repository.deductPokerBet(bet)) {
                errorFlow.value = "পর্যাপ্ত কয়েন নেই! রিফিল বা বোনাস নিন।"
                return@launch
            }
            videoDeck = PokerEngine.createShuffledDeck()
            val dealt = List(5) { videoDeck.removeAt(0) }
            val eval = PokerEngine.evaluateVideoPoker5Cards(dealt)
            videoPokerFlow.value = VideoPokerUiState(
                stage = VideoPokerStage.HOLD_DRAW,
                bet = bet,
                hand = dealt,
                heldIndices = emptySet(),
                eval = eval,
                payout = 0L,
                message = "রাখার জন্য কার্ডে ট্যাপ করুন, তারপর ড্র করুন"
            )
        }
    }

    fun toggleHoldCard(index: Int) {
        val current = videoPokerFlow.value
        if (current.stage != VideoPokerStage.HOLD_DRAW) return
        val updated = if (index in current.heldIndices) {
            current.heldIndices - index
        } else {
            current.heldIndices + index
        }
        videoPokerFlow.value = current.copy(heldIndices = updated)
    }

    fun drawVideoPoker() {
        val current = videoPokerFlow.value
        if (current.stage != VideoPokerStage.HOLD_DRAW) return

        val finalHand = current.hand.mapIndexed { idx, card ->
            if (idx in current.heldIndices) card else videoDeck.removeAt(0)
        }
        val eval = PokerEngine.evaluateVideoPoker5Cards(finalHand)
        val multiplier = eval.category.videoPokerMultiplier
        val payout = current.bet * multiplier
        val won = payout > 0L

        viewModelScope.launch {
            repository.settlePokerHand("ভিডিও পোকার", payout, won)
            val msg = if (won) {
                "${eval.category.bengaliName}! +$payout কয়েন জিতেছেন!"
            } else {
                "${eval.category.bengaliName} — আবার চেষ্টা করুন!"
            }
            videoPokerFlow.value = current.copy(
                stage = VideoPokerStage.RESULT,
                hand = finalHand,
                eval = eval,
                payout = payout,
                message = msg
            )
        }
    }

    fun clearError() {
        errorFlow.value = null
    }

    class Factory(private val repository: CasinoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PokerViewModel(repository) as T
        }
    }
}
