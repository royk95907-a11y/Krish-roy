package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.game.SlotMachineConfig
import com.example.ui.components.formatChips
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkGoldContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.VioletContainer
import com.example.viewmodel.SlotUiState

@Composable
fun SlotMachineScreen(
    uiState: SlotUiState,
    hapticsEnabled: Boolean,
    onSelectBet: (Long) -> Unit,
    onSpin: (Boolean) -> Unit,
    onToggleAutoSpin: () -> Unit,
    onDismissBigWin: () -> Unit,
    onRefillCoins: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var showPaytable by remember { mutableStateOf(false) }

    val winningCoords = remember(uiState.winningLines) {
        uiState.winningLines.flatMap { it.coordinates }.toSet()
    }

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
        // Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("slot_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "ফিরুন",
                        tint = IvoryText
                    )
                }
                Column {
                    Text(
                        text = uiState.machine.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampagneGold
                    )
                    Text(
                        text = uiState.machine.featureTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CardSurface,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MonetizationOn,
                            contentDescription = "কয়েন",
                            tint = ChampagneGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = formatChips(uiState.wallet.coins),
                            style = MaterialTheme.typography.labelLarge,
                            color = IvoryText
                        )
                    }
                }
                IconButton(
                    onClick = { showPaytable = true },
                    modifier = Modifier.testTag("slot_paytable_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "পে-টেবিল",
                        tint = ChampagneGold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Feature Banner (Multiplier / Free Spins / Bonus Spins)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (uiState.machine.supportsCascadingMultiplier) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VioletContainer,
                    border = BorderStroke(1.dp, uiState.machine.accentColor),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "মাল্টিপ্লায়ার: ${uiState.cascadeMultiplier}x",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrightGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
            if (uiState.machineFreeSpins > 0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldContainer,
                    border = BorderStroke(1.dp, MintEmerald),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "ফ্রি স্পিন: ${uiState.machineFreeSpins}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MintEmerald,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkGoldContainer,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "বোনাস স্পিন: ${uiState.wallet.bonusSpins}",
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampagneGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3x3 Slot Reel Cabinet
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = VelvetSurface,
            border = BorderStroke(
                2.dp,
                Brush.linearGradient(listOf(ChampagneGold, uiState.machine.accentColor, ChampagneGold))
            ),
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (col in 0 until 3) {
                            val symbol = uiState.grid[row][col]
                            val isWinningCell = !uiState.isSpinning && (row to col) in winningCoords
                            val scale by animateFloatAsState(
                                targetValue = if (isWinningCell) 1.07f else 1.0f,
                                animationSpec = spring(),
                                label = "cell_scale_${row}_$col"
                            )
                            val isColSpinning = uiState.isSpinning && !uiState.lockedColumns[col]

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = when {
                                    isWinningCell -> DarkGoldContainer
                                    isColSpinning -> CardElevated
                                    else -> CardSurface
                                },
                                border = BorderStroke(
                                    width = if (isWinningCell) 2.dp else 1.dp,
                                    color = if (isWinningCell) ChampagneGold else SubtleBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(86.dp)
                                    .scale(scale)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = symbol.emoji,
                                        fontSize = 38.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Status / Win Banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (uiState.lastPayout > 0L) EmeraldContainer else CardSurface,
            border = BorderStroke(
                1.dp,
                if (uiState.lastPayout > 0L) MintEmerald else SubtleBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = uiState.statusMessage ?: "বাজি নির্বাচন করে স্পিন বাটনে ট্যাপ করুন",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (uiState.lastPayout > 0L) BrightGold else IvoryText,
                    textAlign = TextAlign.Center
                )
                if (uiState.winningLines.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.winningLines.joinToString(" • ") {
                            "${it.lineName} (+${formatChips(it.payout)})"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MintEmerald,
                        textAlign = TextAlign.Center
                    )
                }
                if (uiState.wallet.coins < 50L && uiState.wallet.bonusSpins == 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(onClick = onRefillCoins) {
                        Text("৫০০ ফ্রি কয়েন রিফিল নিন", color = MintEmerald)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bet Tier Selector
        Text(
            text = "প্রতি স্পিন বাজি",
            style = MaterialTheme.typography.labelMedium,
            color = MutedSlate
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            uiState.betOptions.forEach { bet ->
                val selected = bet == uiState.selectedBet
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) ChampagneGold else CardSurface,
                    border = BorderStroke(1.dp, if (selected) BrightGold else SubtleBorder),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("slot_bet_$bet")
                        .clickable(enabled = !uiState.isSpinning) { onSelectBet(bet) }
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

        Spacer(modifier = Modifier.height(16.dp))

        // Bonus Spin Button (if bonus spins available)
        AnimatedVisibility(visible = uiState.wallet.bonusSpins > 0 && uiState.machineFreeSpins == 0) {
            Button(
                onClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSpin(true)
                },
                enabled = !uiState.isSpinning,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MintEmerald,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .height(50.dp)
                    .padding(bottom = 8.dp)
                    .testTag("slot_use_bonus_spin_button")
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ফ্রি বোনাস স্পিন ব্যবহার করুন (${uiState.wallet.bonusSpins} বাকি)",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Main Spin + Auto Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onToggleAutoSpin,
                border = BorderStroke(
                    1.5.dp,
                    if (uiState.autoSpinActive) RubyCrimson else ChampagneGold
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("slot_auto_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Autorenew,
                    contentDescription = "অটো স্পিন",
                    tint = if (uiState.autoSpinActive) RubyCrimson else ChampagneGold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (uiState.autoSpinActive) "থামান" else "অটো",
                    color = if (uiState.autoSpinActive) RubyCrimson else ChampagneGold
                )
            }

            Button(
                onClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSpin(false)
                },
                enabled = !uiState.isSpinning,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("slot_spin_button")
            ) {
                Text(
                    text = when {
                        uiState.isSpinning -> "ঘুরছে..."
                        uiState.machineFreeSpins > 0 -> "ফ্রি স্পিন (${uiState.machineFreeSpins})"
                        else -> "স্পিন (${uiState.selectedBet})"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }

    if (showPaytable) {
        SlotPaytableDialog(
            machine = uiState.machine,
            onDismiss = { showPaytable = false }
        )
    }

    if (uiState.isBigWin) {
        Dialog(onDismissRequest = onDismissBigWin) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = VelvetSurface,
                border = BorderStroke(2.dp, ChampagneGold)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(DarkGoldContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Big Win",
                            tint = BrightGold,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "মেগা উইন!",
                        style = MaterialTheme.typography.displaySmall,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "+${formatChips(uiState.lastPayout)} কয়েন",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MintEmerald
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onDismissBigWin,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("দারুণ!", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotPaytableDialog(
    machine: SlotMachineConfig,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = VelvetSurface,
            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "${machine.title} — পে-টেবিল",
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "৫টি পে-লাইন: ৩টি হরাইজন্টাল ও ২টি ডায়াগোনাল। একই লাইনে ৩টি মিললে মাল্টিপ্লায়ার অনুযায়ী কয়েন পাবেন।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
                Spacer(modifier = Modifier.height(12.dp))
                machine.symbols.forEach { sym ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(sym.emoji, fontSize = 22.sp)
                            Text(sym.label, style = MaterialTheme.typography.bodyLarge, color = IvoryText)
                        }
                        Text(
                            text = when {
                                sym.isWild -> "WILD (২x) • ৩x = ${sym.payoutMultiplier}x"
                                sym.isScatter -> "২+ কোথাও = ফ্রি স্পিন"
                                else -> "৩x = ${sym.payoutMultiplier}x"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = BrightGold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("বুঝেছি")
                }
            }
        }
    }
}
