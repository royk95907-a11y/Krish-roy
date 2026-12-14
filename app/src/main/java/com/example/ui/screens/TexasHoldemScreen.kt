package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.PlayingCardView
import com.example.ui.components.formatChips
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.DarkGoldContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldFelt
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.SubtleBorder
import com.example.viewmodel.HoldemStage
import com.example.viewmodel.HoldemUiState

@Composable
fun TexasHoldemScreen(
    coins: Long,
    holdem: HoldemUiState,
    onSelectAnte: (Long) -> Unit,
    onStartHand: () -> Unit,
    onCheckOrCall: () -> Unit,
    onRaise: () -> Unit,
    onFold: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val antes = listOf(100L, 200L, 500L, 1_000L)
    val inHand = holdem.stage != HoldemStage.IDLE && holdem.stage != HoldemStage.SHOWDOWN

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
                    modifier = Modifier.testTag("holdem_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরুন", tint = IvoryText)
                }
                Column {
                    Text("টেক্সাস হোল্ডেম", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                    Text("ডিলার বনাম খেলোয়াড়", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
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

        // Emerald Felt Poker Table
        Surface(
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(2.5.dp, ChampagneGold.copy(alpha = 0.75f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.radialGradient(listOf(EmeraldFelt, EmeraldFeltDark))
                    )
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Dealer Section
                Text(
                    text = "ডিলারের কার্ড",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSlate
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (i in 0 until 2) {
                        val card = holdem.dealerCards.getOrNull(i)
                        PlayingCardView(
                            card = card,
                            isFaceUp = holdem.stage == HoldemStage.SHOWDOWN && card != null,
                            modifier = Modifier.width(64.dp)
                        )
                    }
                }
                if (holdem.stage == HoldemStage.SHOWDOWN && holdem.dealerEval != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = holdem.dealerEval.category.bengaliName,
                        style = MaterialTheme.typography.labelMedium,
                        color = BrightGold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Pot Badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ObsidianBg.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, ChampagneGold)
                ) {
                    Text(
                        text = "মোট পট: ${formatChips(holdem.pot)} কয়েন",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrightGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 5 Community Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                ) {
                    for (i in 0 until 5) {
                        val card = holdem.communityCards.getOrNull(i)
                        if (card != null) {
                            PlayingCardView(
                                card = card,
                                isFaceUp = true,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianBg.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(78.dp)
                            ) {}
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Player Hole Cards
                Text(
                    text = "আপনার কার্ড",
                    style = MaterialTheme.typography.labelMedium,
                    color = IvoryText
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (i in 0 until 2) {
                        val card = holdem.playerCards.getOrNull(i)
                        PlayingCardView(
                            card = card,
                            isFaceUp = card != null,
                            modifier = Modifier.width(68.dp)
                        )
                    }
                }
                if (holdem.playerEval != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = DarkGoldContainer,
                        border = BorderStroke(1.dp, ChampagneGold)
                    ) {
                        Text(
                            text = holdem.playerEval.category.bengaliName,
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Outcome / Stage Prompt
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = when {
                holdem.stage == HoldemStage.SHOWDOWN && holdem.playerWon -> EmeraldContainer
                holdem.stage == HoldemStage.SHOWDOWN && holdem.outcomePayout == 0L -> CrimsonContainer
                else -> CardSurface
            },
            border = BorderStroke(
                1.dp,
                when {
                    holdem.stage == HoldemStage.SHOWDOWN && holdem.playerWon -> MintEmerald
                    holdem.stage == HoldemStage.SHOWDOWN && holdem.outcomePayout == 0L -> RubyCrimson
                    else -> SubtleBorder
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = holdem.outcomeTitle ?: "অ্যান্টি বাজি বেছে নিয়ে 'ডিল করুন' চাপুন",
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                    textAlign = TextAlign.Center
                )
                if (holdem.stage == HoldemStage.SHOWDOWN && holdem.outcomePayout > 0L) {
                    Text(
                        text = "+${formatChips(holdem.outcomePayout)} কয়েন জয়!",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrightGold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!inHand) {
            Text("অ্যান্টি বাজি", style = MaterialTheme.typography.labelMedium, color = MutedSlate)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                antes.forEach { ante ->
                    val selected = ante == holdem.anteBet
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) ChampagneGold else CardSurface,
                        border = BorderStroke(1.dp, if (selected) BrightGold else SubtleBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectAnte(ante) }
                    ) {
                        Text(
                            text = "$ante",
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
                onClick = onStartHand,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .height(52.dp)
                    .testTag("holdem_deal_button")
            ) {
                Text(
                    text = if (holdem.stage == HoldemStage.SHOWDOWN) "নতুন হ্যান্ড ডিল করুন (${holdem.anteBet})" else "ডিল করুন (${holdem.anteBet})",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onFold,
                    border = BorderStroke(1.dp, RubyCrimson),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("holdem_fold_button")
                ) {
                    Text("ফোল্ড", color = RubyCrimson)
                }

                Button(
                    onClick = onCheckOrCall,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MintEmerald,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(50.dp)
                        .testTag("holdem_check_button")
                ) {
                    Text(
                        text = if (holdem.stage == HoldemStage.RIVER) "শোডাউন" else "চেক / পরবর্তী",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = onRaise,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(50.dp)
                        .testTag("holdem_raise_button")
                ) {
                    Text(
                        text = "রেইজ +${holdem.anteBet}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
