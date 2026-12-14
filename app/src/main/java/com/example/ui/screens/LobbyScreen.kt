package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.SlotEngine
import com.example.game.SlotMachineConfig
import com.example.game.SlotThemeId
import com.example.ui.components.formatChips
import com.example.ui.components.formatCountdown
import com.example.ui.theme.BrightGold
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkGoldContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldFelt
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.VioletContainer
import com.example.viewmodel.CasinoUiState

@Composable
fun LobbyScreen(
    uiState: CasinoUiState,
    onOpenSlot: (SlotThemeId) -> Unit,
    onOpenHoldem: () -> Unit,
    onOpenVideoPoker: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenDailyModal: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Lounge Banner
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_lounge),
                        contentDescription = stringResource(R.string.lobby_hero_title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianBg.copy(alpha = 0.20f),
                                        ObsidianBg.copy(alpha = 0.90f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = DarkGoldContainer.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, ChampagneGold)
                        ) {
                            Text(
                                text = stringResource(R.string.lobby_welcome_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.lobby_hero_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = IvoryText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.lobby_hero_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                    }
                }
            }
        }

        // 24-Hour Daily Bonus & Lucky Wheel Quick Banner
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (uiState.isDailyBonusReady) DarkGoldContainer else CardSurface,
                border = BorderStroke(
                    1.2.dp,
                    if (uiState.isDailyBonusReady) ChampagneGold else SubtleBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lobby_daily_bonus_card")
                    .clickable {
                        if (uiState.isDailyBonusReady) onOpenDailyModal() else onOpenRewards()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (uiState.isDailyBonusReady) {
                                        Brush.linearGradient(listOf(ChampagneGold, BurnishedGold))
                                    } else {
                                        Brush.linearGradient(listOf(EmeraldFelt, CardElevated))
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.isDailyBonusReady) Icons.Filled.CardGiftcard else Icons.Filled.Schedule,
                                contentDescription = "ডেইলি বোনাস",
                                tint = if (uiState.isDailyBonusReady) ObsidianBg else ChampagneGold
                            )
                        }
                        Column {
                            Text(
                                text = if (uiState.isDailyBonusReady) {
                                    "২৪-ঘণ্টার ডেইলি বোনাস প্রস্তুত!"
                                } else {
                                    "স্ট্রিক দিন ${uiState.wallet.loginStreak} • বোনাস সংগৃহীত"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (uiState.isDailyBonusReady) BrightGold else IvoryText
                            )
                            Text(
                                text = if (uiState.isDailyBonusReady) {
                                    "ফ্রি কয়েন ও বোনাস স্পিন সংগ্রহ করতে ট্যাপ করুন"
                                } else {
                                    "পরবর্তী বোনাস: ${formatCountdown(uiState.dailyBonusRemainingMs)}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (uiState.isDailyBonusReady) IvoryText else MintEmerald
                            )
                        }
                    }

                    Button(
                        onClick = { if (uiState.isDailyBonusReady) onOpenDailyModal() else onOpenRewards() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.isDailyBonusReady) ChampagneGold else CardElevated,
                            contentColor = if (uiState.isDailyBonusReady) ObsidianBg else ChampagneGold
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (uiState.isDailyBonusReady) "সংগ্রহ" else "হুইল",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Featured Slot Games Section
        item {
            SectionHeader(
                title = stringResource(R.string.section_featured_slots),
                badgeText = "${uiState.wallet.bonusSpins} বোনাস স্পিন"
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(SlotEngine.machines) { machine ->
                    LobbySlotCard(
                        machine = machine,
                        onClick = { onOpenSlot(machine.themeId) }
                    )
                }
            }
        }

        // Poker Club Section
        item {
            SectionHeader(
                title = stringResource(R.string.section_poker_tables),
                badgeText = "২টি মোড"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Texas Hold'em Card with artwork
                Card(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MintEmerald.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lobby_holdem_card")
                        .clickable { onOpenHoldem() }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_poker_table),
                            contentDescription = "টেক্সাস হোল্ডেম",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(126.dp)
                                .height(108.dp)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "টেক্সাস হোল্ডেম পোকার",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "ডিলারের বিরুদ্ধে রিয়েল ফ্লপ, টার্ন ও রিভার বাজি",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "টেবিলে বসুন",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MintEmerald
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = MintEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Video Poker Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, RoyalViolet.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lobby_video_poker_card")
                        .clickable { onOpenVideoPoker() }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(VioletContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Style,
                                    contentDescription = "ভিডিও পোকার",
                                    tint = NeonCyan
                                )
                            }
                            Column {
                                Text(
                                    text = "জ্যাকস অর বেটার ভিডিও পোকার",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryText
                                )
                                Text(
                                    text = "কার্ড হোল্ড ও ড্র করে ২৫০x রয়্যাল ফ্লাশ জিতুন",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "খেলুন",
                            tint = ChampagneGold
                        )
                    }
                }
            }
        }

        // Player Stats Summary
        item {
            SectionHeader(
                title = stringResource(R.string.section_player_stats),
                badgeText = "VIP ${uiState.wallet.vipLevel}"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChipCard(
                    label = "মোট জয়",
                    value = formatChips(uiState.wallet.totalWon),
                    accent = ChampagneGold,
                    modifier = Modifier.weight(1f)
                )
                StatChipCard(
                    label = "সেরা জয়",
                    value = formatChips(uiState.wallet.biggestWin),
                    accent = MintEmerald,
                    modifier = Modifier.weight(1f)
                )
                StatChipCard(
                    label = "পোকার জয়",
                    value = "${uiState.wallet.pokerHandsWon}/${uiState.wallet.pokerHandsPlayed}",
                    accent = NeonCyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Virtual Chips Disclaimer Footer
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VelvetSurface,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = MutedSlate,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.virtual_chips_disclaimer),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, badgeText: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = IvoryText
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = CardElevated,
            border = BorderStroke(1.dp, SubtleBorder)
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun LobbySlotCard(
    machine: SlotMachineConfig,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, machine.accentColor.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        modifier = Modifier
            .width(196.dp)
            .testTag("lobby_slot_${machine.themeId.routeKey}")
            .clickable { onClick() }
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                if (machine.bannerRes != null) {
                    Image(
                        painter = painterResource(id = machine.bannerRes),
                        contentDescription = machine.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(VioletContainer, Color(0xFF0E2942))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("🌌", style = MaterialTheme.typography.displaySmall)
                            Text("🔮", style = MaterialTheme.typography.displaySmall)
                            Text("💠", style = MaterialTheme.typography.displaySmall)
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ObsidianBg.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, machine.accentColor),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = machine.featureTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = IvoryText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = machine.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = machine.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Casino,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "স্পিন করুন",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold
                    )
                }
            }
        }
    }
}

@Composable
private fun StatChipCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
