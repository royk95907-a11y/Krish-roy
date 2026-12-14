package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CasinoRepository
import com.example.data.DailyClaimResult
import com.example.data.PlayerWalletEntity
import com.example.game.PlayingCard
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
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VelvetSurface
import java.text.NumberFormat
import java.util.Locale

fun formatChips(amount: Long): String {
    return NumberFormat.getNumberInstance(Locale.US).format(amount)
}

fun formatCountdown(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

@Composable
fun WalletTopBar(
    wallet: PlayerWalletEntity,
    isDailyBonusReady: Boolean,
    onDailyBonusClick: () -> Unit,
    onRefillClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedCoins by animateIntAsState(
        targetValue = wallet.coins.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = spring(),
        label = "wallet_coins"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = VelvetSurface.copy(alpha = 0.96f),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // App crest + VIP badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(ChampagneGold, BurnishedGold))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Casino,
                        contentDescription = "Royal Ace",
                        tint = ObsidianBg,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "ROYAL ACE",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "VIP ${wallet.vipLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MintEmerald
                    )
                }
            }

            // Wallet pills
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Coins pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CardSurface,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .testTag("wallet_coins_pill")
                        .clickable {
                            if (wallet.coins < 500L) onRefillClick() else onDailyBonusClick()
                        }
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
                            text = formatChips(animatedCoins.toLong()),
                            style = MaterialTheme.typography.labelLarge,
                            color = IvoryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (wallet.coins < 500L) {
                            Icon(
                                imageVector = Icons.Filled.AddCircle,
                                contentDescription = "রিফিল",
                                tint = MintEmerald,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // Bonus Spins + Daily Bonus Gift Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isDailyBonusReady) DarkGoldContainer else EmeraldContainer,
                    border = BorderStroke(
                        1.dp,
                        if (isDailyBonusReady) ChampagneGold else MintEmerald.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .testTag("wallet_bonus_pill")
                        .clickable { onDailyBonusClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isDailyBonusReady) Icons.Filled.CardGiftcard else Icons.Filled.AutoAwesome,
                            contentDescription = "বোনাস স্পিন",
                            tint = if (isDailyBonusReady) BrightGold else MintEmerald,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${wallet.bonusSpins}",
                            style = MaterialTheme.typography.labelLarge,
                            color = IvoryText
                        )
                        if (isDailyBonusReady) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(RubyCrimson)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayingCardView(
    card: PlayingCard?,
    isFaceUp: Boolean,
    isHeld: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(10.dp)
    val borderColor = when {
        isHeld -> ChampagneGold
        isFaceUp -> Color(0xFFD8D0C0)
        else -> BurnishedGold.copy(alpha = 0.7f)
    }

    Card(
        modifier = modifier
            .aspectRatio(0.70f)
            .then(
                if (onClick != null) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onClick() }
                } else Modifier
            ),
        shape = shape,
        border = BorderStroke(if (isHeld) 2.5.dp else 1.2.dp, borderColor),
        colors = CardDefaults.cardColors(
            containerColor = if (isFaceUp && card != null) Color(0xFFFAF7F0) else CardElevated
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isHeld) 8.dp else 3.dp)
    ) {
        if (isFaceUp && card != null) {
            val inkColor = if (card.suit.isRed) Color(0xFFC81E2B) else Color(0xFF141824)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.TopStart),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = card.rank.label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = inkColor,
                        lineHeight = 14.sp
                    )
                    Text(
                        text = card.suit.symbol,
                        fontSize = 11.sp,
                        color = inkColor,
                        lineHeight = 12.sp
                    )
                }

                Text(
                    text = card.suit.symbol,
                    fontSize = 24.sp,
                    color = inkColor,
                    modifier = Modifier.align(Alignment.Center)
                )

                if (isHeld) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(4.dp),
                        color = ChampagneGold
                    ) {
                        Text(
                            text = "HOLD",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = ObsidianBg,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 1.dp)
                        )
                    }
                }
            }
        } else {
            // Luxury Royal Card Back
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF1A2338), EmeraldFelt))
                    )
                    .padding(4.dp)
                    .border(1.dp, ChampagneGold.copy(alpha = 0.5f), RoundedCornerShape(7.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Hidden card",
                    tint = ChampagneGold.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun DailyBonusModal(
    wallet: PlayerWalletEntity,
    isDailyReady: Boolean,
    upcomingDay: Int,
    remainingMs: Long,
    lastClaim: DailyClaimResult?,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = VelvetSurface,
            border = BorderStroke(1.5.dp, ChampagneGold.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_bonus_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(ChampagneGold, BurnishedGold))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (lastClaim != null) Icons.Filled.CheckCircle else Icons.Filled.CardGiftcard,
                        contentDescription = "Daily Bonus",
                        tint = ObsidianBg,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (lastClaim != null) "বোনাস সংগৃহীত!" else "২৪-ঘণ্টার ডেইলি বোনাস",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ChampagneGold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (lastClaim != null) {
                        "+${formatChips(lastClaim.coinsEarned)} কয়েন ও +${lastClaim.spinsEarned} বোনাস স্পিন যোগ হয়েছে!"
                    } else if (isDailyReady) {
                        "আজকের স্ট্রিক পুরস্কার সংগ্রহ করুন — দিন $upcomingDay"
                    } else {
                        "পরবর্তী ডেইলি বোনাস আনলক হতে বাকি: ${formatCountdown(remainingMs)}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = IvoryText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.height(152.dp)
                ) {
                    items(CasinoRepository.DAILY_REWARD_TIERS) { tier ->
                        val claimedAlready = if (isDailyReady) {
                            tier.day < upcomingDay
                        } else {
                            tier.day <= wallet.loginStreak
                        }
                        val isToday = isDailyReady && tier.day == upcomingDay

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isToday -> DarkGoldContainer
                                claimedAlready -> EmeraldContainer.copy(alpha = 0.7f)
                                else -> CardSurface
                            },
                            border = BorderStroke(
                                width = if (isToday) 1.5.dp else 1.dp,
                                color = when {
                                    isToday -> ChampagneGold
                                    claimedAlready -> MintEmerald
                                    else -> SubtleBorder
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = tier.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isToday) BrightGold else MutedSlate,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${tier.coins / 1000.0}".removeSuffix(".0") + "K",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IvoryText
                                )
                                Text(
                                    text = "+${tier.bonusSpins} স্পিন",
                                    fontSize = 10.sp,
                                    color = MintEmerald,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                AnimatedVisibility(visible = isDailyReady && lastClaim == null) {
                    Button(
                        onClick = onClaim,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("claim_daily_bonus_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "ফ্রি কয়েন ও স্পিন সংগ্রহ করুন",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                if (!isDailyReady || lastClaim != null) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("close_daily_bonus_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintEmerald,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "খেলা শুরু করুন",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    TextButton(onClick = onDismiss) {
                        Text("পরে নেব", color = MutedSlate)
                    }
                }
            }
        }
    }
}
