package com.iksirrafi.core

import java.util.PriorityQueue

sealed interface SolveResult {
    data class Solved(val moves: List<Move>) : SolveResult
    /** Tüm durumlar tarandı, çözüm yok. */
    data object Unsolvable : SolveResult
    /** Arama sınırı aşıldı; sonuç bilinmiyor. */
    data object Unknown : SolveResult
}

/** Ağırlıklı en-iyi-öncelikli arama. Kısa (en kısa olması garanti olmayan) çözümler bulur. */
object Solver {
    private class Node(
        val tubes: List<Tube>,
        val parent: Node?,
        val move: Move?,
        val depth: Int,
        val score: Int,
        val order: Int,
    )

    fun solve(start: List<Tube>, nodeLimit: Int = 60_000): SolveResult {
        if (Rules.isSolved(start)) return SolveResult.Solved(emptyList())
        val open = PriorityQueue<Node> { a, b ->
            if (a.score != b.score) a.score - b.score else b.order - a.order
        }
        val seen = HashSet<String>()
        var order = 0
        val colors = start.flatten().toSet().size
        open.add(Node(start, null, null, 0, 0, order))
        seen.add(key(start))
        var expanded = 0
        while (open.isNotEmpty()) {
            if (++expanded > nodeLimit) return SolveResult.Unknown
            val node = open.poll() ?: break
            for (move in Rules.legalMoves(node.tubes)) {
                // Tek renkli şişeyi boş şişeye taşımak ilerleme sağlamaz.
                if (node.tubes[move.to].isEmpty() && move.count == node.tubes[move.from].size) continue
                val next = Rules.apply(node.tubes, move)
                if (!seen.add(key(next))) continue
                val child = Node(next, node, move, node.depth + 1, node.depth + 1 + 3 * heuristic(next, colors), ++order)
                if (Rules.isSolved(next)) return SolveResult.Solved(path(child))
                open.add(child)
            }
        }
        return SolveResult.Unsolvable
    }

    private fun path(end: Node): List<Move> =
        generateSequence(end) { it.parent }.mapNotNull { it.move }.toList().asReversed()

    /** Fazladan renk parçası sayısı; çözülmüş dizilimde sıfırdır. */
    private fun heuristic(tubes: List<Tube>, colors: Int): Int {
        var segments = 0
        for (t in tubes) for (i in t.indices) if (i == 0 || t[i] != t[i - 1]) segments++
        return segments - colors
    }

    /** Şişelerin sırası önemsiz olduğundan durum anahtarı sıralanır. */
    private fun key(tubes: List<Tube>): String {
        val codes = CharArray(tubes.size) { i ->
            var code = 0
            for (c in tubes[i]) code = code * 16 + c + 1
            code.toChar()
        }
        codes.sort()
        return String(codes)
    }
}
