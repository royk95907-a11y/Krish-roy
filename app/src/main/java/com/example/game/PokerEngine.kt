package com.example.game

enum class Suit(val symbol: String, val isRed: Boolean, val bengaliName: String) {
    SPADES("♠", false, "ইস্কাপন"),
    HEARTS("♥", true, "হরতন"),
    DIAMONDS("♦", true, "রুইতন"),
    CLUBS("♣", false, "চিড়িতন")
}

enum class Rank(val value: Int, val label: String) {
    TWO(2, "2"),
    THREE(3, "3"),
    FOUR(4, "4"),
    FIVE(5, "5"),
    SIX(6, "6"),
    SEVEN(7, "7"),
    EIGHT(8, "8"),
    NINE(9, "9"),
    TEN(10, "10"),
    JACK(11, "J"),
    QUEEN(12, "Q"),
    KING(13, "K"),
    ACE(14, "A")
}

data class PlayingCard(
    val rank: Rank,
    val suit: Suit
) {
    val shortLabel: String get() = "${rank.label}${suit.symbol}"
}

enum class HandCategory(
    val power: Int,
    val bengaliName: String,
    val englishName: String,
    val videoPokerMultiplier: Int
) {
    HIGH_CARD(1, "হাই কার্ড", "High Card", 0),
    ONE_PAIR(2, "এক জোড়া", "One Pair", 0),
    JACKS_OR_BETTER(3, "জ্যাকস অর বেটার", "Jacks or Better", 1),
    TWO_PAIR(4, "দুই জোড়া", "Two Pair", 2),
    THREE_OF_A_KIND(5, "থ্রি অফ আ কাইন্ড", "Three of a Kind", 3),
    STRAIGHT(6, "স্ট্রেইট", "Straight", 4),
    FLUSH(7, "ফ্লাশ", "Flush", 6),
    FULL_HOUSE(8, "ফুল হাউস", "Full House", 9),
    FOUR_OF_A_KIND(9, "ফোর অফ আ কাইন্ড", "Four of a Kind", 25),
    STRAIGHT_FLUSH(10, "স্ট্রেইট ফ্লাশ", "Straight Flush", 50),
    ROYAL_FLUSH(11, "রয়্যাল ফ্লাশ", "Royal Flush", 250)
}

data class EvaluatedHand(
    val category: HandCategory,
    val tieBreakers: List<Int>,
    val bestFiveCards: List<PlayingCard>
) : Comparable<EvaluatedHand> {
    override fun compareTo(other: EvaluatedHand): Int {
        if (category.power != other.category.power) {
            return category.power.compareTo(other.category.power)
        }
        val size = minOf(tieBreakers.size, other.tieBreakers.size)
        for (i in 0 until size) {
            if (tieBreakers[i] != other.tieBreakers[i]) {
                return tieBreakers[i].compareTo(other.tieBreakers[i])
            }
        }
        return 0
    }
}

object PokerEngine {

    fun createShuffledDeck(): MutableList<PlayingCard> {
        val deck = mutableListOf<PlayingCard>()
        for (suit in Suit.entries) {
            for (rank in Rank.entries) {
                deck.add(PlayingCard(rank, suit))
            }
        }
        deck.shuffle()
        return deck
    }

    fun evaluateVideoPoker5Cards(cards: List<PlayingCard>): EvaluatedHand {
        val base = evaluate5Cards(cards)
        // Distinguish Jacks or Better from low One Pair for Video Poker payouts
        if (base.category == HandCategory.ONE_PAIR) {
            val pairRank = base.tieBreakers.firstOrNull() ?: 0
            if (pairRank >= Rank.JACK.value) {
                return base.copy(category = HandCategory.JACKS_OR_BETTER)
            }
        }
        return base
    }

    fun evaluateBest7Cards(cards: List<PlayingCard>): EvaluatedHand {
        if (cards.size <= 5) return evaluate5Cards(cards)
        var best: EvaluatedHand? = null
        val n = cards.size
        for (i in 0 until n - 4) {
            for (j in i + 1 until n - 3) {
                for (k in j + 1 until n - 2) {
                    for (l in k + 1 until n - 1) {
                        for (m in l + 1 until n) {
                            val candidate = evaluate5Cards(
                                listOf(cards[i], cards[j], cards[k], cards[l], cards[m])
                            )
                            if (best == null || candidate > best) {
                                best = candidate
                            }
                        }
                    }
                }
            }
        }
        return best ?: evaluate5Cards(cards.take(5))
    }

    fun evaluate5Cards(cards: List<PlayingCard>): EvaluatedHand {
        val sorted = cards.sortedByDescending { it.rank.value }
        val values = sorted.map { it.rank.value }
        val isFlush = sorted.map { it.suit }.distinct().size == 1

        val distinctValues = values.distinct()
        var straightHigh = 0
        var isStraight = false
        if (distinctValues.size == 5) {
            if (distinctValues.first() - distinctValues.last() == 4) {
                isStraight = true
                straightHigh = distinctValues.first()
            } else if (distinctValues == listOf(14, 5, 4, 3, 2)) {
                // Wheel straight (A-2-3-4-5)
                isStraight = true
                straightHigh = 5
            }
        }

        val counts = values.groupingBy { it }.eachCount()
            .entries
            .sortedWith(compareByDescending<Map.Entry<Int, Int>> { it.value }.thenByDescending { it.key })

        return when {
            isFlush && isStraight && straightHigh == 14 ->
                EvaluatedHand(HandCategory.ROYAL_FLUSH, listOf(14), sorted)

            isFlush && isStraight ->
                EvaluatedHand(HandCategory.STRAIGHT_FLUSH, listOf(straightHigh), sorted)

            counts[0].value == 4 ->
                EvaluatedHand(HandCategory.FOUR_OF_A_KIND, listOf(counts[0].key, counts[1].key), sorted)

            counts[0].value == 3 && counts[1].value == 2 ->
                EvaluatedHand(HandCategory.FULL_HOUSE, listOf(counts[0].key, counts[1].key), sorted)

            isFlush ->
                EvaluatedHand(HandCategory.FLUSH, values, sorted)

            isStraight ->
                EvaluatedHand(HandCategory.STRAIGHT, listOf(straightHigh), sorted)

            counts[0].value == 3 ->
                EvaluatedHand(
                    HandCategory.THREE_OF_A_KIND,
                    listOf(counts[0].key) + counts.drop(1).map { it.key },
                    sorted
                )

            counts[0].value == 2 && counts[1].value == 2 ->
                EvaluatedHand(
                    HandCategory.TWO_PAIR,
                    listOf(counts[0].key, counts[1].key, counts[2].key),
                    sorted
                )

            counts[0].value == 2 ->
                EvaluatedHand(
                    HandCategory.ONE_PAIR,
                    listOf(counts[0].key) + counts.drop(1).map { it.key },
                    sorted
                )

            else ->
                EvaluatedHand(HandCategory.HIGH_CARD, values, sorted)
        }
    }
}
