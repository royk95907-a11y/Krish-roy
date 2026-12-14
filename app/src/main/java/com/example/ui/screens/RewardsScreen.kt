package com.example.ui.screens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CasinoRepository
import com.example.data.MissionEntity
import com.example.data.RewardHistoryEntity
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
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.SubtleBorder
import com.example.viewmodel.CasinoUiState
import com.example.viewmodel.CasinoViewModel

@Composable
fun RewardsScreen(
    uiState: CasinoUiState,
    onClaimDailyBonus: () -> Unit,
    onSpinWheel: () -> Unit,
    onClaimMission: (String) -> Unit,
    onRefillCoins: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column {
                Text(
                    text = stringResource(R.string.rewards_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold
                )
                Text(
                    text = stringResource(R.string.daily_login_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
            }
        }

        // 24-Hour Daily Login Bonus Calendar Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardSurface,
                border = BorderStroke(
                    1.2.dp,
                    if (uiState.isDailyBonusReady) ChampagneGold else SubtleBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = ChampagneGold)
                            Text(
                                text = stringResource(R.string.daily_login_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (uiState.isDailyBonusReady) {
                            "দিন ${uiState.upcomingStreakDay}-এর ফ্রি কয়েন ও বোনাস স্পিন এখনই সংগ্রহ করুন!"
                        } else {
                            "পরবর্তী বোনাস আনলক: ${formatCountdown(uiState.dailyBonusRemainingMs)}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (uiState.isDailyBonusReady) BrightGold else MintEmerald
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CasinoRepository.DAILY_REWARD_TIERS) { tier ->
                            val isClaimed = if (uiState.isDailyBonusReady) {
                                tier.day < uiState.upcomingStreakDay
                            } else {
                                tier.day <= uiState.wallet.loginStreak
                            }
                            val isCurrent = uiState.isDailyBonusReady && tier.day == uiState.upcomingStreakDay

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    isCurrent -> DarkGoldContainer
                                    isClaimed -> EmeraldContainer.copy(alpha = 0.7f)
                                    else -> CardElevated
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isCurrent -> ChampagneGold
                                        isClaimed -> MintEmerald
                                        else -> SubtleBorder
                                    }
                                ),
                                modifier = Modifier.width(92.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(tier.label, style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = formatChips(tier.coins),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isCurrent) BrightGold else IvoryText
                                    )
                                    Text(
                                        text = "+${tier.bonusSpins} স্পিন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintEmerald
                                    )
                                    if (isClaimed) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "সংগৃহীত",
                                            tint = MintEmerald,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onClaimDailyBonus,
                        enabled = uiState.isDailyBonusReady,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianBg,
                            disabledContainerColor = CardElevated,
                            disabledContentColor = MutedSlate
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rewards_claim_daily_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.isDailyBonusReady) Icons.Filled.CardGiftcard else Icons.Filled.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.isDailyBonusReady) {
                                "আজকের বোনাস সংগ্রহ করুন"
                            } else {
                                "অপেক্ষা করুন (${formatCountdown(uiState.dailyBonusRemainingMs)})"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // 24-Hour Lucky Bonus Wheel
        item {
            LuckyWheelCard(
                isWheelReady = uiState.isWheelReady,
                isSpinning = uiState.isWheelSpinning,
                remainingMs = uiState.wheelRemainingMs,
                targetIndex = uiState.wheelTargetSegmentIndex,
                lastRewardLabel = uiState.lastWheelReward?.label,
                onSpinWheel = onSpinWheel
            )
        }

        // Emergency Refill Banner (when low on coins)
        if (uiState.wallet.coins < 500L) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldContainer,
                    border = BorderStroke(1.dp, MintEmerald),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("কয়েন ফুরিয়ে গেছে?", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                            Text("সাথে সাথে ৫০০ ফ্রি ভার্চুয়াল কয়েন নিন", style = MaterialTheme.typography.bodyMedium, color = MintEmerald)
                        }
                        OutlinedButton(
                            onClick = onRefillCoins,
                            border = BorderStroke(1.dp, MintEmerald)
                        ) {
                            Icon(Icons.Filled.AddCircle, contentDescription = null, tint = MintEmerald, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("রিফিল", color = MintEmerald)
                        }
                    }
                }
            }
        }

        // Missions Section
        item {
            Text(
                text = stringResource(R.string.missions_title),
                style = MaterialTheme.typography.titleLarge,
                color = IvoryText
            )
        }

        items(uiState.missions, key = { it.id }) { mission ->
            MissionCard(
                mission = mission,
                onClaim = { onClaimMission(mission.id) }
            )
        }

        // Recent History
        if (uiState.history.isNotEmpty()) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = ChampagneGold)
                    Text(
                        text = stringResource(R.string.history_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryText
                    )
                }
            }
            items(uiState.history.take(10), key = { it.id }) { item ->
                HistoryRow(item)
            }
        }
    }
}

@Composable
private fun LuckyWheelCard(
    isWheelReady: Boolean,
    isSpinning: Boolean,
    remainingMs: Long,
    targetIndex: Int?,
    lastRewardLabel: String?,
    onSpinWheel: () -> Unit
) {
    val sliceColors = remember {
        listOf(
            RubyCrimson,
            EmeraldFelt,
            RoyalViolet,
            BurnishedGold,
            Color(0xFF1D4ED8),
            RubyCrimson,
            EmeraldFelt,
            RoyalViolet
        )
    }
    var rotationTarget by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isSpinning, targetIndex) {
        if (isSpinning && targetIndex != null) {
            val sliceAngle = 360f / CasinoViewModel.WHEEL_SEGMENTS.size
            val centerOfTarget = targetIndex * sliceAngle + sliceAngle / 2f
            val baseTurn = ((rotationTarget / 360f).toInt() + 5) * 360f
            rotationTarget = baseTurn + (270f - centerOfTarget)
        }
    }

    val animatedRotation by animateFloatAsState(
        targetValue = rotationTarget,
        animationSpec = tween(
            durationMillis = 3_100,
            easing = CubicBezierEasing(0.15f, 0.85f, 0.2f, 1f)
        ),
        label = "wheel_rotation"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ChampagneGold)
                Text(
                    text = stringResource(R.string.lucky_wheel_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampagneGold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "প্রতি ২৪ ঘণ্টায় একবার ফ্রি স্পিন করে ১০,০০০ কয়েন পর্যন্ত জিতুন!",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSlate,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val diameter = size.minDimension - 16f
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val sliceCount = CasinoViewModel.WHEEL_SEGMENTS.size
                    val sweep = 360f / sliceCount

                    // Outer Gold Ring
                    drawCircle(
                        color = ChampagneGold,
                        radius = diameter / 2f + 7f
                    )

                    rotate(degrees = animatedRotation) {
                        for (i in 0 until sliceCount) {
                            drawArc(
                                color = sliceColors[i % sliceColors.size],
                                startAngle = i * sweep,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = topLeft,
                                size = Size(diameter, diameter)
                            )
                        }
                    }

                    // Pointer Triangle at top
                    val ptr = Path().apply {
                        moveTo(size.width / 2f, 22f)
                        lineTo(size.width / 2f - 14f, 0f)
                        lineTo(size.width / 2f + 14f, 0f)
                        close()
                    }
                    drawPath(ptr, color = BrightGold)
                }

                // Center Gold Hub
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ACE",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = ChampagneGold
                    )
                }
            }

            if (lastRewardLabel != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldContainer,
                    border = BorderStroke(1.dp, MintEmerald)
                ) {
                    Text(
                        text = "অভিনন্দন! জিতেছেন: $lastRewardLabel",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrightGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onSpinWheel,
                enabled = isWheelReady && !isSpinning,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MintEmerald,
                    contentColor = ObsidianBg,
                    disabledContainerColor = CardElevated,
                    disabledContentColor = MutedSlate
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("spin_lucky_wheel_button")
            ) {
                Text(
                    text = when {
                        isSpinning -> "হুইল ঘুরছে..."
                        isWheelReady -> stringResource(R.string.spin_wheel_btn)
                        else -> "পরবর্তী স্পিন: ${formatCountdown(remainingMs)}"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun MissionCard(
    mission: MissionEntity,
    onClaim: () -> Unit
) {
    val completed = mission.currentCount >= mission.targetCount
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(
            1.dp,
            if (completed && !mission.claimed) ChampagneGold else SubtleBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(mission.title, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    Text(mission.description, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                }
                Spacer(modifier = Modifier.width(8.dp))
                when {
                    mission.claimed -> {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldContainer
                        ) {
                            Text(
                                text = "সংগৃহীত",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintEmerald,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    completed -> {
                        Button(
                            onClick = onClaim,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianBg
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("claim_mission_${mission.id}")
                        ) {
                            Text("সংগ্রহ", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    else -> {
                        Text(
                            text = "${mission.currentCount}/${mission.targetCount}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampagneGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (mission.currentCount.toFloat() / mission.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                color = if (completed) MintEmerald else ChampagneGold,
                trackColor = CardElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "পুরস্কার: +${formatChips(mission.coinReward)} কয়েন ও +${mission.spinReward} বোনাস স্পিন",
                style = MaterialTheme.typography.labelSmall,
                color = NeonCyan
            )
        }
    }
}

@Composable
private fun HistoryRow(entry: RewardHistoryEntity) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.bodyLarge,
                color = IvoryText,
                modifier = Modifier.weight(1f)
            )
            Column(horizontalAlignment = Alignment.End) {
                if (entry.coinsDelta > 0L) {
                    Text(
                        text = "+${formatChips(entry.coinsDelta)} কয়েন",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrightGold
                    )
                }
                if (entry.spinsDelta > 0) {
                    Text(
                        text = "+${entry.spinsDelta} স্পিন",
                        style = MaterialTheme.typography.labelSmall,
                        color = MintEmerald
                    )
                }
            }
        }
    }
}
