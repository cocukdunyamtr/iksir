package com.iksirrafi.core

/** Oynanan bulmacanın değişmez durumu. */
data class Session(
    val level: Level,
    val history: List<Move> = emptyList(),
    val extraBottle: Boolean = false,
) {
    val tubes: List<Tube> = history.fold(
        if (extraBottle) level.tubes + listOf(emptyList<Int>()) else level.tubes,
    ) { board, move -> Rules.apply(board, move) }

    val isDaily: Boolean get() = level.number < 0

    val isMystery: Boolean
        get() = if (isDaily) Progression.isDailyMystery(-level.number.toLong()) else Progression.isMystery(level.number)

    /**
     * Her şişenin altında hâlâ gizli kalan birim sayısı. Üste çıkan renk grubu
     * açılır. Geçmişten hesaplandığı için ayrıca kaydedilmez.
     */
    val hidden: List<Int> by lazy {
        if (!isMystery) return@lazy List(tubes.size) { 0 }
        var board = if (extraBottle) level.tubes + listOf(emptyList<Int>()) else level.tubes
        val result = board.map { it.size - Rules.topGroup(it) }.toMutableList()
        for (move in history) {
            board = Rules.apply(board, move)
            val source = board[move.from]
            result[move.from] = minOf(result[move.from], source.size - Rules.topGroup(source))
        }
        result
    }

    val moves: Int get() = history.size
    val isSolved: Boolean get() = Rules.isSolved(tubes)
    val canUndo: Boolean get() = history.isNotEmpty()

    /** Geçersiz hamlede null döner. */
    fun pour(from: Int, to: Int): Session? {
        val n = Rules.pourCount(tubes, from, to)
        return if (n == 0) null else copy(history = history + Move(from, to, n))
    }

    fun undo(): Session? = if (canUndo) copy(history = history.dropLast(1)) else null

    fun addBottle(): Session? = if (extraBottle) null else copy(extraBottle = true)

    fun restart(): Session = Session(level)

    /** Tahtayı ve geçmişi metne çevirir: seviye|par|dizilim|ek|hamleler */
    fun encode(): String = listOf(
        level.number.toString(),
        level.par.toString(),
        Rules.encode(level.tubes),
        if (extraBottle) "1" else "0",
        history.joinToString(";") { "${it.from}.${it.to}.${it.count}" },
    ).joinToString("|")

    companion object {
        /** Bozuk ya da geçersiz kayıtta null döner. */
        fun decode(text: String): Session? = runCatching {
            val p = text.split("|")
            var session = Session(
                Level(p[0].toInt(), Rules.decode(p[2]), p[1].toInt()),
                extraBottle = p[3] == "1",
            )
            if (p[4].isNotEmpty()) {
                for (raw in p[4].split(";")) {
                    val (from, to, count) = raw.split(".").map { it.toInt() }
                    val next = session.pour(from, to) ?: return null
                    if (next.history.last().count != count) return null
                    session = next
                }
            }
            session
        }.getOrNull()
    }
}
