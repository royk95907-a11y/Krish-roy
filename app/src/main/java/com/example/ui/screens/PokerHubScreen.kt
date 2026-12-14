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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.HandCategory
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldFelt
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VioletContainer

@Composable
fun PokerHubScreen(
    onOpenHoldem: () -> Unit,
    onOpenVideoPoker: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = stringResource(R.string.poker_hub_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold
                )
                Text(
                    text = stringResource(R.string.poker_hub_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
            }
        }

        // Texas Hold'em Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.2.dp, MintEmerald.copy(alpha = 0.7f)),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("poker_hub_holdem")
                    .clickable { onOpenHoldem() }
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_poker_table),
                            contentDescription = "টেক্সাস হোল্ডেম",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.85f))
                                    )
                                )
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldFelt,
                            border = BorderStroke(1.dp, MintEmerald),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "হেডস-আপ বনাম ডিলার",
                                style = MaterialTheme.typography.labelMedium,
                                color = IvoryText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.holdem_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryText
                            )
                            Text(
                                text = "প্রি-ফ্লপ, ফ্লপ, টার্ন, রিভার — ডিলারকে পরাজিত করুন",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
                        }
                        Button(
                            onClick = onOpenHoldem,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MintEmerald,
                                contentColor = ObsidianBg
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("খেলুন", style = MaterialTheme.typography.labelLarge)
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Video Poker Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.2.dp, RoyalViolet.copy(alpha = 0.7f)),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("poker_hub_video_poker")
                    .clickable { onOpenVideoPoker() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(VioletContainer.copy(alpha = 0.6f), CardSurface))
                        )
                        .padding(16.dp),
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
                                .size(52.dp)
                                .background(EmeraldFeltDark, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Style,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.video_poker_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText
                            )
                            Text(
                                text = "৫টি কার্ড থেকে সেরা কার্ড হোল্ড করুন এবং ২৫০x পর্যন্ত জিতুন",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
                        }
                    }
                    Button(
                        onClick = onOpenVideoPoker,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("খেলুন", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Poker Hand Rankings Reference Guide
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = ChampagneGold
                        )
                        Text(
                            text = stringResource(R.string.hand_rankings_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val ranksToShow = listOf(
                        HandCategory.ROYAL_FLUSH to "A-K-Q-J-10 একই স্যুট",
                        HandCategory.STRAIGHT_FLUSH to "পরপর ৫টি কার্ড একই স্যুট",
                        HandCategory.FOUR_OF_A_KIND to "একই র‍্যাঙ্কের ৪টি কার্ড",
                        HandCategory.FULL_HOUSE to "৩টি এক রকম + ২টি এক রকম",
                        HandCategory.FLUSH to "যেকোনো ৫টি কার্ড একই স্যুট",
                        HandCategory.STRAIGHT to "পরপর ৫টি কার্ড (ভিন্ন স্যুট)",
                        HandCategory.THREE_OF_A_KIND to "একই র‍্যাঙ্কের ৩টি কার্ড",
                        HandCategory.TWO_PAIR to "২টি আলাদা জোড়া",
                        HandCategory.JACKS_OR_BETTER to "J, Q, K বা A-এর এক জোড়া"
                    )
                    ranksToShow.forEach { (cat, desc) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cat.bengaliName, style = MaterialTheme.typography.labelLarge, color = IvoryText)
                                Text(desc, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            }
                            Text(
                                text = "${cat.videoPokerMultiplier}x",
                                style = MaterialTheme.typography.labelLarge,
                                color = MintEmerald
                            )
                        }
                    }
                }
            }
        }
    }
}
