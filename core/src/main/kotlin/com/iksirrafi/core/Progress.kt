package com.iksirrafi.core

enum class Booster(val price: Int) { UNDO(10), HINT(25), EXTRA_BOTTLE(60) }

enum class Language { TR, EN }

data class Reward(val stars: Int, val coins: Int, val moves: Int)

object Scoring {
    fun stars(moves: Int, par: Int): Int = when {
        moves <= par + maxOf(2, par / 8) -> 3
        moves <= par + maxOf(5, par / 2) -> 2
        else -> 1
    }
}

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

    /** Altın yalnızca ilk bitirişte ve yıldız iyileştirmesinde verilir. */
    fun complete(level: Int, moves: Int, par: Int): Pair<Progress, Reward> {
        val earned = Scoring.stars(moves, par)
        val previous = stars[level]
        val coinsWon = if (previous == null) 15 + 5 * earned else 5 * maxOf(0, earned - previous)
        val next = copy(
            unlocked = maxOf(unlocked, level + 1),
            stars = stars + (level to maxOf(earned, previous ?: 0)),
            coins = coins + coinsWon,
            totalCompleted = totalCompleted + 1,
            totalMoves = totalMoves + moves,
            session = null,
        )
        return next to Reward(earned, coinsWon, moves)
    }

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
    ).joinToString("\n")

    companion object {
        /** Eksik ya da bozuk alanlar varsayılan değerini alır. */
        fun decode(text: String?): Progress {
            if (text == null) return Progress()
            val map = text.lines().filter { "=" in it }
                .associate { it.substringBefore("=") to it.substringAfter("=") }
            val d = Progress()
            fun int(key: String, default: Int) = map[key]?.toIntOrNull() ?: default
            fun bool(key: String, default: Boolean) = map[key]?.toBooleanStrictOrNull() ?: default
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
                totalCompleted = int("completed", 0),
                totalMoves = int("moves", 0),
                boostersUsed = int("boosters", 0),
                sound = bool("sound", true),
                music = bool("music", true),
                vibration = bool("vibration", true),
                symbols = bool("symbols", false),
                language = Language.entries.firstOrNull { it.name == map["language"] } ?: Language.TR,
                session = map["session"]?.takeIf { it.isNotEmpty() },
            )
        }
    }
}
