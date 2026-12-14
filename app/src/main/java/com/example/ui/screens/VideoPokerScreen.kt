package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.game.HandCategory
import com.example.ui.components.PlayingCardView
import com.example.ui.components.formatChips
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkGoldContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VelvetSurface
import com.example.viewmodel.VideoPokerStage
import com.example.viewmodel.VideoPokerUiState

@Composable
fun VideoPokerScreen(
    coins: Long,
    vp: VideoPokerUiState,
    onSelectBet: (Long) -> Unit,
    onDeal: () -> Unit,
    onToggleHold: (Int) -> Unit,
    onDraw: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bets = listOf(50L, 100L, 250L, 500L)
    val paytableRows = listOf(
        HandCategory.ROYAL_FLUSH,
        HandCategory.STRAIGHT_FLUSH,
        HandCategory.FOUR_OF_A_KIND,
        HandCategory.FULL_HOUSE,
        HandCategory.FLUSH,
        HandCategory.STRAIGHT,
        HandCategory.THREE_OF_A_KIND,
        HandCategory.TWO_PAIR,
        HandCategory.JACKS_OR_BETTER
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("vp_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরুন", tint = IvoryText)
                }
                Column {
                    Text("ভিডিও পোকার", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                    Text("জ্যাকস অর বেটার", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = CardSurface,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                    Text(formatChips(coins), style = MaterialTheme.typography.labelLarge, color = IvoryText)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Compact Live Paytable
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = VelvetSurface,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                paytableRows.forEach { cat ->
                    val highlighted = vp.eval?.category == cat
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (highlighted) DarkGoldContainer else VelvetSurface,
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = cat.bengaliName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (highlighted) BrightGold else IvoryText
                        )
                        Text(
                            text = "${vp.bet * cat.videoPokerMultiplier} (${cat.videoPokerMultiplier}x)",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (highlighted) BrightGold else MintEmerald
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 5-Card Hand Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 0 until 5) {
                val card = vp.hand.getOrNull(i)
                PlayingCardView(
                    card = card,
                    isFaceUp = card != null,
                    isHeld = i in vp.heldIndices,
                    onClick = if (vp.stage == VideoPokerStage.HOLD_DRAW) {
                        { onToggleHold(i) }
                    } else null,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vp_card_$i")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Status / Outcome Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (vp.payout > 0L) EmeraldContainer else CardSurface,
            border = BorderStroke(1.dp, if (vp.payout > 0L) MintEmerald else SubtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
        ) {
            Text(
                text = vp.message ?: "বাজি নির্বাচন করে 'ডিল করুন' চাপুন",
                style = MaterialTheme.typography.titleMedium,
                color = if (vp.payout > 0L) BrightGold else IvoryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (vp.stage != VideoPokerStage.HOLD_DRAW) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                bets.forEach { bet ->
                    val selected = bet == vp.bet
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) ChampagneGold else CardSurface,
                        border = BorderStroke(1.dp, if (selected) BrightGold else SubtleBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectBet(bet) }
                    ) {
                        Text(
                            text = "$bet",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) ObsidianBg else IvoryText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onDeal,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .height(52.dp)
                    .testTag("vp_deal_button")
            ) {
                Text("ডিল করুন (${vp.bet})", style = MaterialTheme.typography.titleMedium)
            }
        } else {
            Button(
                onClick = onDraw,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MintEmerald,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .height(52.dp)
                    .testTag("vp_draw_button")
            ) {
                Text("ড্র করুন (${vp.heldIndices.size} রাখা হয়েছে)", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
