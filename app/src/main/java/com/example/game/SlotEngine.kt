package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.RubyCrimson
import kotlin.random.Random

enum class SlotThemeId(val routeKey: String) {
    NEON_777("neon_777"),
    PHARAOH_GOLD("pharaoh_gold"),
    ASTRO_GEMS("astro_gems");

    companion object {
        fun fromKey(key: String?): SlotThemeId =
            entries.find { it.routeKey == key } ?: NEON_777
    }
}

data class SlotSymbol(
    val id: String,
    val emoji: String,
    val label: String,
    val payoutMultiplier: Int,
    val weight: Int,
    val accentColor: Color,
    val isWild: Boolean = false,
    val isScatter: Boolean = false
)

data class SlotMachineConfig(
    val themeId: SlotThemeId,
    val title: String,
    val subtitle: String,
    val featureTag: String,
    val bannerRes: Int?,
    val accentColor: Color,
    val secondaryColor: Color,
    val symbols: List<SlotSymbol>,
    val supportsCascadingMultiplier: Boolean = false
)

data class WinningLine(
    val lineIndex: Int,
    val lineName: String,
    val coordinates: List<Pair<Int, Int>>,
    val payout: Long,
    val matchedSymbol: SlotSymbol
)

data class SlotSpinResult(
    val grid: List<List<SlotSymbol>>, // 3 rows x 3 cols
    val winningLines: List<WinningLine>,
    val totalPayout: Long,
    val freeSpinsWon: Int,
    val multiplierApplied: Int,
    val isBigWin: Boolean
)

object SlotEngine {

    val machines: List<SlotMachineConfig> = listOf(
        SlotMachineConfig(
            themeId = SlotThemeId.NEON_777,
            title = "নিয়ন ৭৭৭",
            subtitle = "ক্লাসিক ভেগাস ৫-লাইন স্লট",
            featureTag = "জ্যাকপট ১৫x",
            bannerRes = R.drawable.img_slot_neon,
            accentColor = RubyCrimson,
            secondaryColor = ChampagneGold,
            symbols = listOf(
                SlotSymbol("seven", "7️⃣", "লাকি ৭৭৭", 15, weight = 6, accentColor = RubyCrimson),
                SlotSymbol("diamond", "💎", "হীরা", 10, weight = 10, accentColor = NeonCyan),
                SlotSymbol("bell", "🔔", "গোল্ড বেল", 6, weight = 14, accentColor = ChampagneGold),
                SlotSymbol("star", "⭐", "রয়্যাল স্টার", 4, weight = 18, accentColor = BrightGold),
                SlotSymbol("cherry", "🍒", "চেরি", 3, weight = 24, accentColor = RubyCrimson),
                SlotSymbol("lemon", "🍋", "লেমন", 2, weight = 28, accentColor = MintEmerald)
            )
        ),
        SlotMachineConfig(
            themeId = SlotThemeId.PHARAOH_GOLD,
            title = "ফারাও গোল্ড",
            subtitle = "ওয়াইল্ড ও ফ্রি স্পিন স্ক্যাটার",
            featureTag = "ওয়াইল্ড ২x + ফ্রি স্পিন",
            bannerRes = R.drawable.img_slot_pharaoh,
            accentColor = ChampagneGold,
            secondaryColor = MintEmerald,
            symbols = listOf(
                SlotSymbol("wild", "🏺", "ফারাও ওয়াইল্ড", 25, weight = 6, accentColor = BrightGold, isWild = true),
                SlotSymbol("crown", "👑", "রাজমুকুট", 16, weight = 9, accentColor = ChampagneGold),
                SlotSymbol("eye", "👁️", "হোরাস আই", 9, weight = 14, accentColor = NeonCyan),
                SlotSymbol("scarab", "🪲", "স্কারাব বোনাস", 5, weight = 12, accentColor = MintEmerald, isScatter = true),
                SlotSymbol("cobra", "🐍", "গোল্ড কোবরা", 5, weight = 22, accentColor = RubyCrimson),
                SlotSymbol("coin", "🪙", "প্রাচীন মুদ্রা", 3, weight = 30, accentColor = ChampagneGold)
            )
        ),
        SlotMachineConfig(
            themeId = SlotThemeId.ASTRO_GEMS,
            title = "অ্যাস্ট্রো জেমস",
            subtitle = "টানা জয়ে ৫x পর্যন্ত মাল্টিপ্লায়ার",
            featureTag = "ক্যাসকেডিং ৫x",
            bannerRes = null,
            accentColor = RoyalViolet,
            secondaryColor = NeonCyan,
            supportsCascadingMultiplier = true,
            symbols = listOf(
                SlotSymbol("galaxy", "🌌", "গ্যালাক্সি", 18, weight = 6, accentColor = RoyalViolet),
                SlotSymbol("orb", "🔮", "কসমিক অর্ব", 11, weight = 10, accentColor = NeonCyan),
                SlotSymbol("crystal", "💠", "সায়ান ক্রিস্টাল", 7, weight = 15, accentColor = NeonCyan),
                SlotSymbol("amethyst", "💜", "অ্যামেথিস্ট", 5, weight = 20, accentColor = RoyalViolet),
                SlotSymbol("emerald", "💚", "এমেরাল্ড", 3, weight = 24, accentColor = MintEmerald),
                SlotSymbol("comet", "☄️", "ধূমকেতু", 2, weight = 25, accentColor = ChampagneGold)
            )
        )
    )

    fun getMachine(themeId: SlotThemeId): SlotMachineConfig =
        machines.find { it.themeId == themeId } ?: machines.first()

    private val paylines = listOf(
        "টপ লাইন" to listOf(0 to 0, 0 to 1, 0 to 2),
        "সেন্টার লাইন" to listOf(1 to 0, 1 to 1, 1 to 2),
        "বটম লাইন" to listOf(2 to 0, 2 to 1, 2 to 2),
        "ডায়াগোনাল ↘" to listOf(0 to 0, 1 to 1, 2 to 2),
        "ডায়াগোনাল ↗" to listOf(2 to 0, 1 to 1, 0 to 2)
    )

    fun initialGrid(config: SlotMachineConfig): List<List<SlotSymbol>> {
        val s = config.symbols
        return listOf(
            listOf(s[0], s[1], s[2]),
            listOf(s[0], s[0], s[0]),
            listOf(s[3], s[4], s[5])
        )
    }

    fun spin(
        config: SlotMachineConfig,
        bet: Long,
        cascadeMultiplier: Int = 1,
        random: Random = Random.Default
    ): SlotSpinResult {
        val grid = List(3) {
            List(3) { pickWeightedSymbol(config.symbols, random) }
        }

        val winningLines = mutableListOf<WinningLine>()
        var totalLinePayout = 0L

        paylines.forEachIndexed { index, (lineName, coords) ->
            val lineSymbols = coords.map { (r, c) -> grid[r][c] }
            val nonWilds = lineSymbols.filter { !it.isWild && !it.isScatter }
            val wildCount = lineSymbols.count { it.isWild }

            if (wildCount == 3) {
                val wildSym = lineSymbols.first()
                val payout = bet * wildSym.payoutMultiplier * cascadeMultiplier
                winningLines.add(WinningLine(index, lineName, coords, payout, wildSym))
                totalLinePayout += payout
            } else if (nonWilds.isNotEmpty() && nonWilds.all { it.id == nonWilds.first().id } &&
                (nonWilds.size + wildCount == 3)
            ) {
                val target = nonWilds.first()
                val wildBoost = if (wildCount > 0) 2 else 1
                val payout = bet * target.payoutMultiplier * wildBoost * cascadeMultiplier
                winningLines.add(WinningLine(index, lineName, coords, payout, target))
                totalLinePayout += payout
            } else if (lineSymbols[0].id == lineSymbols[1].id && !lineSymbols[0].isScatter) {
                // Friendly 2-of-a-kind match from left gives small 1x refund/bonus on classic/gem slots
                if (lineSymbols[0].payoutMultiplier >= 6) {
                    val payout = (bet / 2).coerceAtLeast(10L) * cascadeMultiplier
                    winningLines.add(WinningLine(index, lineName, coords.take(2), payout, lineSymbols[0]))
                    totalLinePayout += payout
                }
            }
        }

        // Scatter check (Pharaoh's Gold Scarab)
        val scatterCount = grid.flatten().count { it.isScatter }
        var freeSpinsWon = 0
        var scatterPayout = 0L
        if (scatterCount >= 2) {
            freeSpinsWon = if (scatterCount >= 3) 3 else 1
            scatterPayout = bet * scatterCount * 2L
        }

        val totalPayout = totalLinePayout + scatterPayout
        return SlotSpinResult(
            grid = grid,
            winningLines = winningLines,
            totalPayout = totalPayout,
            freeSpinsWon = freeSpinsWon,
            multiplierApplied = cascadeMultiplier,
            isBigWin = totalPayout >= bet * 5
        )
    }

    private fun pickWeightedSymbol(symbols: List<SlotSymbol>, random: Random): SlotSymbol {
        val totalWeight = symbols.sumOf { it.weight }
        var roll = random.nextInt(totalWeight)
        for (symbol in symbols) {
            roll -= symbol.weight
            if (roll < 0) return symbol
        }
        return symbols.last()
    }
}
