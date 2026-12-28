package com.iksirrafi.core

enum class Difficulty { TUTORIAL, EASY, MEDIUM, HARD, ADVANCED, EXPERT }

data class LevelSpec(val colors: Int, val empties: Int)

object Progression {
    fun difficulty(level: Int): Difficulty = when {
        level <= 5 -> Difficulty.TUTORIAL
        level <= 20 -> Difficulty.EASY
        level <= 50 -> Difficulty.MEDIUM
        level <= 100 -> Difficulty.HARD
        level <= 250 -> Difficulty.ADVANCED
        else -> Difficulty.EXPERT
    }

    /** 60. seviyeden itibaren her 10. seviye tek boş şişeli "dar" bulmacadır. */
    fun spec(level: Int): LevelSpec {
        if (level >= 60 && level % 10 == 0) {
            return LevelSpec(colors = if (level <= 250) 6 else 7, empties = 1)
        }
        val colors = when {
            level <= 3 -> 2
            level <= 5 -> 3
            level <= 10 -> 4
            level <= 20 -> 5
            level <= 35 -> 6
            level <= 50 -> 7
            level <= 75 -> 8
            level <= 140 -> 9
            level <= 250 -> if (level % 3 == 0) 9 else 10
            else -> 10
        }
        return LevelSpec(colors, 2)
    }
}
