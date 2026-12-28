package com.iksirrafi.core

/** Bir şişe: alttan üste renk kimlikleri. */
typealias Tube = List<Int>

data class Move(val from: Int, val to: Int, val count: Int)

object Rules {
    const val CAPACITY = 4
    const val MAX_COLORS = 10

    /** true yapılırsa, sığdığı kadarı dökülür (kısmi dökme). Varsayılan: grubun tamamı sığmalı. */
    const val ALLOW_PARTIAL_POUR = false

    /** true yapılırsa, seviye bitmesi için her rengin tek şişede toplanması da gerekir. */
    const val REQUIRE_MERGED_COLORS = false

    fun topGroup(tube: Tube): Int {
        if (tube.isEmpty()) return 0
        val top = tube.last()
        var n = 0
        while (n < tube.size && tube[tube.size - 1 - n] == top) n++
        return n
    }

    /** Aktarılacak birim sayısı; hamle geçersizse 0. */
    fun pourCount(tubes: List<Tube>, from: Int, to: Int): Int {
        if (from == to || from !in tubes.indices || to !in tubes.indices) return 0
        val src = tubes[from]
        val dst = tubes[to]
        if (src.isEmpty() || dst.size >= CAPACITY) return 0
        if (dst.isNotEmpty() && dst.last() != src.last()) return 0
        val group = topGroup(src)
        val space = CAPACITY - dst.size
        return when {
            group <= space -> group
            ALLOW_PARTIAL_POUR -> space
            else -> 0
        }
    }

    fun apply(tubes: List<Tube>, move: Move): List<Tube> {
        val result = tubes.toMutableList()
        val src = tubes[move.from]
        result[move.from] = src.subList(0, src.size - move.count).toList()
        result[move.to] = tubes[move.to] + src.subList(src.size - move.count, src.size)
        return result
    }

    fun revert(tubes: List<Tube>, move: Move): List<Tube> =
        apply(tubes, Move(move.to, move.from, move.count))

    fun isUniform(tube: Tube): Boolean = tube.all { it == tube.firstOrNull() }

    /** Dolu ve tek renk: kapağı takılan şişe. */
    fun isComplete(tube: Tube): Boolean = tube.size == CAPACITY && isUniform(tube)

    fun isSolved(tubes: List<Tube>): Boolean {
        if (!tubes.all { isUniform(it) }) return false
        if (!REQUIRE_MERGED_COLORS) return true
        val colors = tubes.filter { it.isNotEmpty() }.map { it.first() }
        return colors.size == colors.toSet().size
    }

    fun legalMoves(tubes: List<Tube>): List<Move> = buildList {
        for (from in tubes.indices) for (to in tubes.indices) {
            val n = pourCount(tubes, from, to)
            if (n > 0) add(Move(from, to, n))
        }
    }

    /** "0011,11,00,-" biçimi: her karakter bir renk (0-9), "-" boş şişe. */
    fun encode(tubes: List<Tube>): String =
        tubes.joinToString(",") { t -> if (t.isEmpty()) "-" else t.joinToString("") }

    fun decode(text: String): List<Tube> =
        text.split(",").map { part -> if (part == "-") emptyList() else part.map { it.digitToInt() } }
}
