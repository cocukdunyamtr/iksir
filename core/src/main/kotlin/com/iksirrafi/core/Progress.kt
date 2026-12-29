package com.iksirrafi.core

import kotlin.random.Random

enum class Booster(val price: Int) { UNDO(10), HINT(25), EXTRA_BOTTLE(60) }

enum class Language { TR, EN }

data class Reward(val stars: Int, val coins: Int, val moves: Int, val chestEarned: Boolean = false)

object Scoring {
    fun stars(moves: Int, par: Int): Int = when {
        moves <= par + maxOf(2, par / 8) -> 3
        moves <= par + maxOf(5, par / 2) -> 2
        else -> 1
    }
}

enum class BottleStyle(val price: Int) { CLASSIC(0), TUBE(250), FLASK(500), CRYSTAL(800) }

enum class Theme(val price: Int) { NIGHT(0), OCEAN(300), SUNSET(450), FOREST(600), SPACE(900) }

enum class Achievement(val target: Int, val coins: Int) {
    FIRST_SOLVE(1, 20), SOLVE_25(25, 80), SOLVE_100(100, 250),
    PERFECT_10(10, 60), PERFECT_50(50, 200), STARS_150(150, 150),
    DAILY_1(1, 30), STREAK_7(7, 200), CHEST_5(5, 100), MYSTERY_5(5, 120),
}

/** Sandık ya da günlük hediye içeriği. */
data class Gift(val coins: Int = 0, val undos: Int = 0, val hints: Int = 0, val extraBottles: Int = 0)

/** Kalıcı oyuncu verisi ve ekonomi kuralları. */
data class Progress(
    val unlocked: Int = 1,
    val stars: Map<Int, Int> = emptyMap(),
    val coins: Int = 200,
    val undos: Int = 5,
    val hints: Int = 3,
    val extraBottles: Int = 2,
    val totalCompleted: Int = 0,
    val totalMoves: Int = 0,
    val boostersUsed: Int = 0,
    val sound: Boolean = true,
    val music: Boolean = true,
    val vibration: Boolean = true,
    val symbols: Boolean = false,
    val language: Language = Language.TR,
    val session: String? = null,
    val chestSteps: Int = 0,
    val chestsReady: Int = 0,
    val chestsOpened: Int = 0,
    val giftDay: Long = 0,
    val giftStreak: Int = 0,
    val dailyDay: Long = 0,
    val dailyStreak: Int = 0,
    val bestStreak: Int = 0,
    val dailySolved: Int = 0,
    val styles: Set<BottleStyle> = setOf(BottleStyle.CLASSIC),
    val style: BottleStyle = BottleStyle.CLASSIC,
    val themes: Set<Theme> = setOf(Theme.NIGHT),
    val theme: Theme = Theme.NIGHT,
    val claimed: Set<Achievement> = emptySet(),
) {
    val totalStars: Int get() = stars.values.sum()

    fun stock(booster: Booster): Int = when (booster) {
        Booster.UNDO -> undos
        Booster.HINT -> hints
        Booster.EXTRA_BOTTLE -> extraBottles
    }

    fun canAfford(booster: Booster): Boolean = stock(booster) > 0 || coins >= booster.price

    /** Önce stoktan, stok yoksa altınla harcar. Yetersizse null. */
    fun spend(booster: Booster): Progress? {
        val used = copy(boostersUsed = boostersUsed + 1)
        return when {
            stock(booster) > 0 -> used.addStock(booster, -1)
            coins >= booster.price -> used.copy(coins = coins - booster.price)
            else -> null
        }
    }

    fun addStock(booster: Booster, amount: Int): Progress = when (booster) {
        Booster.UNDO -> copy(undos = undos + amount)
        Booster.HINT -> copy(hints = hints + amount)
        Booster.EXTRA_BOTTLE -> copy(extraBottles = extraBottles + amount)
    }

    fun buyBooster(booster: Booster): Progress? =
        if (coins < booster.price) null else copy(coins = coins - booster.price).addStock(booster, 1)

    private fun receive(gift: Gift): Progress = copy(
        coins = coins + gift.coins,
        undos = undos + gift.undos,
        hints = hints + gift.hints,
        extraBottles = extraBottles + gift.extraBottles,
    )

    /** Altın yalnızca ilk bitirişte ve yıldız iyileştirmesinde verilir. */
    fun complete(level: Int, moves: Int, par: Int): Pair<Progress, Reward> {
        if (level < 0) return completeDaily(-level.toLong(), moves, par)
        val fair = if (Progression.isMystery(level)) par + par / 3 else par
        val earned = Scoring.stars(moves, fair)
        val previous = stars[level]
        val coinsWon = if (previous == null) 15 + 5 * earned else 5 * maxOf(0, earned - previous)
        val steps = if (previous == null) chestSteps + 1 else chestSteps
        val chest = steps >= CHEST_EVERY
        val next = copy(
            unlocked = maxOf(unlocked, level + 1),
            stars = stars + (level to maxOf(earned, previous ?: 0)),
            coins = coins + coinsWon,
            totalCompleted = totalCompleted + 1,
            totalMoves = totalMoves + moves,
            chestSteps = if (chest) 0 else steps,
            chestsReady = chestsReady + if (chest) 1 else 0,
            session = null,
        )
        return next to Reward(earned, coinsWon, moves, chest)
    }

    private fun completeDaily(day: Long, moves: Int, par: Int): Pair<Progress, Reward> {
        val fair = if (Progression.isDailyMystery(day)) par + par / 3 else par
        val earned = Scoring.stars(moves, fair)
        val first = day > dailyDay
        val streak = when {
            !first -> dailyStreak
            day == dailyDay + 1 -> dailyStreak + 1
            else -> 1
        }
        val coinsWon = if (first) 50 + 10 * minOf(streak, 7) else 0
        val next = copy(
            coins = coins + coinsWon,
            totalCompleted = totalCompleted + 1,
            totalMoves = totalMoves + moves,
            dailyDay = maxOf(day, dailyDay),
            dailyStreak = streak,
            bestStreak = maxOf(bestStreak, streak),
            dailySolved = dailySolved + if (first) 1 else 0,
            session = null,
        )
        return next to Reward(earned, coinsWon, moves)
    }

    /** Ekranda gösterilecek seri: bir gün atlanmışsa sıfırlanmış sayılır. */
    fun currentStreak(today: Long): Int = if (dailyDay >= today - 1) dailyStreak else 0

    fun canClaimGift(today: Long): Boolean = today > giftDay

    /** Alınacak hediyenin 7 günlük döngüdeki sırası (1-7). */
    fun nextGiftIndex(today: Long): Int = if (today == giftDay + 1) giftStreak % 7 + 1 else 1

    fun claimGift(today: Long): Pair<Progress, Gift>? {
        if (!canClaimGift(today)) return null
        val index = nextGiftIndex(today)
        val gift = DAILY_GIFTS[index - 1]
        return receive(gift).copy(giftDay = today, giftStreak = index) to gift
    }

    fun openChest(random: Random): Pair<Progress, Gift>? {
        if (chestsReady <= 0) return null
        val coinsWon = 40 + random.nextInt(9) * 5
        val gift = when (random.nextInt(3)) {
            0 -> Gift(coins = coinsWon, undos = 2)
            1 -> Gift(coins = coinsWon, hints = 1)
            else -> Gift(coins = coinsWon, extraBottles = 1)
        }
        return receive(gift).copy(chestsReady = chestsReady - 1, chestsOpened = chestsOpened + 1) to gift
    }

    /** Sahipse seçer, değilse satın alıp seçer. Altın yetmezse null. */
    fun choose(value: BottleStyle): Progress? = when {
        value in styles -> copy(style = value)
        coins >= value.price -> copy(coins = coins - value.price, styles = styles + value, style = value)
        else -> null
    }

    fun choose(value: Theme): Progress? = when {
        value in themes -> copy(theme = value)
        coins >= value.price -> copy(coins = coins - value.price, themes = themes + value, theme = value)
        else -> null
    }

    fun achievementValue(achievement: Achievement): Int = when (achievement) {
        Achievement.FIRST_SOLVE, Achievement.SOLVE_25, Achievement.SOLVE_100 -> stars.size
        Achievement.PERFECT_10, Achievement.PERFECT_50 -> stars.values.count { it == 3 }
        Achievement.STARS_150 -> totalStars
        Achievement.DAILY_1 -> dailySolved
        Achievement.STREAK_7 -> bestStreak
        Achievement.CHEST_5 -> chestsOpened
        Achievement.MYSTERY_5 -> stars.keys.count { Progression.isMystery(it) }
    }

    fun canClaim(achievement: Achievement): Boolean =
        achievement !in claimed && achievementValue(achievement) >= achievement.target

    fun claim(achievement: Achievement): Progress? =
        if (!canClaim(achievement)) null
        else copy(coins = coins + achievement.coins, claimed = claimed + achievement)

    /** İlerlemeyi sıfırlar; ayarlar korunur. */
    fun reset(): Progress = Progress(
        sound = sound, music = music, vibration = vibration, symbols = symbols, language = language,
    )

    fun encode(): String = listOf(
        "unlocked=$unlocked",
        "stars=" + stars.entries.joinToString(",") { "${it.key}:${it.value}" },
        "coins=$coins",
        "undos=$undos",
        "hints=$hints",
        "extra=$extraBottles",
        "completed=$totalCompleted",
        "moves=$totalMoves",
        "boosters=$boostersUsed",
        "sound=$sound",
        "music=$music",
        "vibration=$vibration",
        "symbols=$symbols",
        "language=${language.name}",
        "session=${session.orEmpty()}",
        "chestSteps=$chestSteps",
        "chestsReady=$chestsReady",
        "chestsOpened=$chestsOpened",
        "giftDay=$giftDay",
        "giftStreak=$giftStreak",
        "dailyDay=$dailyDay",
        "dailyStreak=$dailyStreak",
        "bestStreak=$bestStreak",
        "dailySolved=$dailySolved",
        "styles=" + styles.joinToString(",") { it.name },
        "style=${style.name}",
        "themes=" + themes.joinToString(",") { it.name },
        "theme=${theme.name}",
        "claimed=" + claimed.joinToString(",") { it.name },
    ).joinToString("\n")

    companion object {
        const val CHEST_EVERY = 5

        val DAILY_GIFTS = listOf(
            Gift(coins = 30), Gift(undos = 3), Gift(coins = 50), Gift(hints = 2),
            Gift(coins = 70), Gift(extraBottles = 1), Gift(coins = 150, hints = 1, extraBottles = 1),
        )

        /** Eksik ya da bozuk alanlar varsayılan değerini alır. */
        fun decode(text: String?): Progress {
            if (text == null) return Progress()
            val map = text.lines().filter { "=" in it }
                .associate { it.substringBefore("=") to it.substringAfter("=") }
            val d = Progress()
            fun int(key: String, default: Int = 0) = map[key]?.toIntOrNull() ?: default
            fun long(key: String) = map[key]?.toLongOrNull() ?: 0L
            fun bool(key: String, default: Boolean) = map[key]?.toBooleanStrictOrNull() ?: default
            fun <T : Enum<T>> one(key: String, all: List<T>, default: T): T =
                all.firstOrNull { it.name == map[key] } ?: default
            fun <T : Enum<T>> many(key: String, all: List<T>): Set<T> {
                val names = map[key].orEmpty().split(",").toSet()
                return all.filter { it.name in names }.toSet()
            }
            val stars = map["stars"].orEmpty().split(",").mapNotNull { entry ->
                val level = entry.substringBefore(":").toIntOrNull()
                val value = entry.substringAfter(":", "").toIntOrNull()
                if (level != null && value != null) level to value else null
            }.toMap()
            return Progress(
                unlocked = int("unlocked", d.unlocked),
                stars = stars,
                coins = int("coins", d.coins),
                undos = int("undos", d.undos),
                hints = int("hints", d.hints),
                extraBottles = int("extra", d.extraBottles),
                totalCompleted = int("completed"),
                totalMoves = int("moves"),
                boostersUsed = int("boosters"),
                sound = bool("sound", true),
                music = bool("music", true),
                vibration = bool("vibration", true),
                symbols = bool("symbols", false),
                language = one("language", Language.entries, Language.TR),
                session = map["session"]?.takeIf { it.isNotEmpty() },
                chestSteps = int("chestSteps"),
                chestsReady = int("chestsReady"),
                chestsOpened = int("chestsOpened"),
                giftDay = long("giftDay"),
                giftStreak = int("giftStreak"),
                dailyDay = long("dailyDay"),
                dailyStreak = int("dailyStreak"),
                bestStreak = int("bestStreak"),
                dailySolved = int("dailySolved"),
                styles = many("styles", BottleStyle.entries) + BottleStyle.CLASSIC,
                style = one("style", BottleStyle.entries, BottleStyle.CLASSIC),
                themes = many("themes", Theme.entries) + Theme.NIGHT,
                theme = one("theme", Theme.entries, Theme.NIGHT),
                claimed = many("claimed", Achievement.entries),
            )
        }
    }
}
