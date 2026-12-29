package com.iksirrafi.core

import kotlin.random.Random

data class Level(val number: Int, val tubes: List<Tube>, val par: Int)

object Generator {
    /** Rastgele dağıtır; yalnızca çözücünün çözüm bulduğu dizilimi döndürür. */
    fun generate(number: Int, spec: LevelSpec, random: Random, attempts: Int, nodeLimit: Int = 30_000): Level? {
        repeat(attempts) {
            val tubes = deal(spec, random)
            // Baştan kapanmış şişe içeren dizilimler çok kolay olur.
            if (tubes.none { Rules.isComplete(it) } && !Rules.isSolved(tubes)) {
                val result = Solver.solve(tubes, nodeLimit)
                if (result is SolveResult.Solved) return Level(number, tubes, result.moves.size)
            }
        }
        return null
    }

    private fun deal(spec: LevelSpec, random: Random): List<Tube> {
        val units = MutableList(spec.colors * Rules.CAPACITY) { it / Rules.CAPACITY }
        units.shuffle(random)
        return units.chunked(Rules.CAPACITY) + List(spec.empties) { emptyList<Int>() }
    }
}

/** 1-100 arası hazır seviyeler; sonrası seviye numarasından belirlenimli olarak üretilir. */
object LevelRepository {
    fun load(number: Int): Level {
        if (number < 0) return daily(-number.toLong())
        require(number >= 1)
        if (number <= PredefinedLevels.data.size) {
            val (encoded, par) = PredefinedLevels.data[number - 1].split(":")
            return Level(number, Rules.decode(encoded), par.toInt())
        }
        return procedural(number)
    }

    private fun daily(epochDay: Long): Level {
        val random = Random(epochDay * 104_729L + 5)
        var spec = Progression.dailySpec(epochDay)
        while (true) {
            Generator.generate(-epochDay.toInt(), spec, random, attempts = 40)?.let { return it }
            spec = LevelSpec(maxOf(4, spec.colors - 1), 2)
        }
    }

    private fun procedural(number: Int): Level {
        val random = Random(number * 7919L + 17)
        val spec = Progression.spec(number)
        Generator.generate(number, spec, random, attempts = if (spec.empties == 1) 60 else 40)?.let { return it }
        // Dar dizilim bulunamazsa iki boş şişeyle devam edilir.
        var colors = spec.colors.coerceAtMost(9)
        while (true) {
            Generator.generate(number, LevelSpec(colors, 2), random, attempts = 40)?.let { return it }
            if (colors > 3) colors--
        }
    }
}
