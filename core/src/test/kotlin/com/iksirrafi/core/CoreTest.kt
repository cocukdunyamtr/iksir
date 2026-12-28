package com.iksirrafi.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private fun board(text: String) = Rules.decode(text)

/** Çözümü oyun kurallarıyla tek tek oynatır. */
private fun replay(level: Level): Session {
    var session = Session(level)
    val result = Solver.solve(level.tubes) as SolveResult.Solved
    for (move in result.moves) session = session.pour(move.from, move.to) ?: error("geçersiz hamle")
    return session
}

class RulesTest {
    @Test fun pourIntoEmptyMovesWholeTopGroup() {
        assertEquals(2, Rules.pourCount(board("0011,-"), 0, 1))
        assertEquals(board("00,11"), Rules.apply(board("0011,-"), Move(0, 1, 2)))
    }

    @Test fun differentColorsNeverMix() = assertEquals(0, Rules.pourCount(board("01,02"), 0, 1))

    @Test fun fullBottleRejects() = assertEquals(0, Rules.pourCount(board("1,0001"), 0, 1))

    @Test fun groupMustFit() = assertEquals(0, Rules.pourCount(board("0111,221"), 0, 1))

    @Test fun emptySourceAndSameBottleRejected() {
        assertEquals(0, Rules.pourCount(board("-,11"), 0, 1))
        assertEquals(0, Rules.pourCount(board("11,-"), 0, 0))
        assertEquals(0, Rules.pourCount(board("11,-"), 0, 5))
    }

    @Test fun solvedDetection() {
        assertTrue(Rules.isSolved(board("0000,111,-")))
        assertFalse(Rules.isSolved(board("0001,111,-")))
    }

    @Test fun solverReportsDeadEnd() =
        assertEquals(SolveResult.Unsolvable, Solver.solve(board("0101,1010")))
}

class SessionTest {
    private val level = Level(7, board("0011,1100,-"), 3)

    @Test fun undoRestoresBoard() {
        val moved = Session(level).pour(0, 2)!!
        assertEquals(level.tubes, moved.undo()!!.tubes)
        assertNull(Session(level).undo())
    }

    @Test fun extraBottleOnlyOnceAndSurvivesUndo() {
        val extra = Session(level).pour(0, 2)!!.addBottle()!!
        assertEquals(4, extra.tubes.size)
        assertNull(extra.addBottle())
        assertEquals(4, extra.undo()!!.tubes.size)
    }

    @Test fun restartReturnsOriginal() =
        assertEquals(level.tubes, Session(level).pour(0, 2)!!.addBottle()!!.restart().tubes)

    @Test fun encodeDecodeRoundTrip() {
        val session = Session(level).addBottle()!!.pour(0, 2)!!.pour(1, 3)!!
        assertEquals(session, Session.decode(session.encode()))
        assertNull(Session.decode("bozuk"))
    }
}

class ProgressTest {
    @Test fun roundTrip() {
        val progress = Progress(
            unlocked = 9, stars = mapOf(1 to 3, 2 to 1), coins = 77, undos = 0, sound = false,
            music = false, language = Language.EN, session = Session(LevelRepository.load(9)).encode(),
        )
        assertEquals(progress, Progress.decode(progress.encode()))
        assertEquals(Progress(), Progress.decode(null))
    }

    @Test fun completionUnlocksAndPaysOnce() {
        val (first, reward) = Progress().complete(1, 1, 1)
        assertEquals(2, first.unlocked)
        assertEquals(3, reward.stars)
        assertEquals(230, first.coins)
        val (again, repeat) = first.complete(1, 1, 1)
        assertEquals(0, repeat.coins)
        assertEquals(first.coins, again.coins)
        assertEquals(2, again.totalCompleted)
    }

    @Test fun boosterUsesStockThenCoins() {
        val one = Progress(hints = 1, coins = 30)
        val used = one.spend(Booster.HINT)!!
        assertEquals(0, used.hints)
        assertEquals(30, used.coins)
        val bought = used.spend(Booster.HINT)!!
        assertEquals(5, bought.coins)
        assertNull(bought.spend(Booster.HINT))
    }

    @Test fun resetKeepsSettings() {
        val reset = Progress(unlocked = 40, coins = 9, sound = false).reset()
        assertEquals(1, reset.unlocked)
        assertEquals(200, reset.coins)
        assertFalse(reset.sound)
    }
}

class LevelTest {
    @Test fun allPredefinedLevelsAreSolvableByTheRealRules() {
        assertEquals(100, PredefinedLevels.data.size)
        for (n in 1..100) {
            val level = LevelRepository.load(n)
            assertFalse("seviye $n baştan çözülmüş", Rules.isSolved(level.tubes))
            val units = level.tubes.flatten().groupingBy { it }.eachCount()
            assertTrue("seviye $n birim sayısı", units.values.all { it % Rules.CAPACITY == 0 || n == 1 })
            assertTrue("seviye $n çözülemedi", replay(level).isSolved)
        }
    }

    @Test fun proceduralLevelsAreSolvableAndDeterministic() {
        var slowest = 0L
        for (n in 101..700) {
            val start = System.nanoTime()
            val level = LevelRepository.load(n)
            slowest = maxOf(slowest, (System.nanoTime() - start) / 1_000_000)
            assertNotNull(level)
            assertEquals(level, LevelRepository.load(n))
            assertTrue("seviye $n", replay(level).isSolved)
        }
        println("en yavaş üretim: $slowest ms")
    }
}

class GeometryTest {
    private val square = listOf(Point(0f, 0f), Point(10f, 0f), Point(10f, 10f), Point(0f, 10f))

    @Test fun levelMatchesArea() {
        assertEquals(7.5f, BottleGeometry.levelFor(square, 25f), 0.01f)
        val tilted = BottleGeometry.rotate(square, 40f, Point(5f, 5f))
        val y = BottleGeometry.levelFor(tilted, 30f)
        assertEquals(30f, BottleGeometry.areaBelow(tilted, y), 0.1f)
    }
}
