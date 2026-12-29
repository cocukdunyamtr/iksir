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

    @Test fun partialPourFillsFreeSpace() = assertEquals(1, Rules.pourCount(board("0111,221"), 0, 1))

    @Test fun emptySourceAndSameBottleRejected() {
        assertEquals(0, Rules.pourCount(board("-,11"), 0, 1))
        assertEquals(0, Rules.pourCount(board("11,-"), 0, 0))
        assertEquals(0, Rules.pourCount(board("11,-"), 0, 5))
    }

    @Test fun solvedDetection() {
        assertTrue(Rules.isSolved(board("0000,111,-")))
        assertFalse(Rules.isSolved(board("00,00,-")))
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
            assertTrue("seviye $n birim sayısı", units.values.all { it == Rules.CAPACITY })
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

class FeatureTest {
    @Test fun mysteryRevealsTopGroups() {
        val start = Session(Level(8, Rules.decode("0122,1001,-"), 5))
        assertEquals(listOf(2, 3, 0), start.hidden)
        val moved = start.pour(0, 2)!!
        assertEquals(listOf(1, 3, 0), moved.hidden)
        assertEquals(listOf(0, 0, 0), Session(Level(9, start.level.tubes, 5)).hidden)
    }

    @Test fun dailyIsDeterministicSolvableAndTracksStreak() {
        for (day in 20_800L..20_860L) {
            val level = LevelRepository.load(-day.toInt())
            assertEquals(level, LevelRepository.load(-day.toInt()))
            assertTrue(replay(level).isSolved)
        }
        val (one, first) = Progress().complete(-100, 10, 10)
        assertEquals(60, first.coins)
        val (two, _) = one.complete(-101, 10, 10)
        assertEquals(2, two.dailyStreak)
        assertEquals(0, two.complete(-101, 10, 10).second.coins)
        assertEquals(0, two.currentStreak(103))
        assertEquals(1, two.unlocked)
    }

    @Test fun giftCycleAndSingleClaimPerDay() {
        val (day1, gift) = Progress().claimGift(500)!!
        assertEquals(Progress.DAILY_GIFTS[0], gift)
        assertNull(day1.claimGift(500))
        assertNull(day1.claimGift(499))
        assertEquals(2, day1.nextGiftIndex(501))
        assertEquals(1, day1.nextGiftIndex(503))
    }

    @Test fun chestAfterFiveNewLevels() {
        var progress = Progress()
        var last = false
        for (n in 1..5) progress = progress.complete(n, 5, 5).also { last = it.second.chestEarned }.first
        assertTrue(last)
        val (opened, gift) = progress.openChest(kotlin.random.Random(1))!!
        assertEquals(progress.coins + gift.coins, opened.coins)
        assertNull(opened.openChest(kotlin.random.Random(1)))
    }

    @Test fun shopAndAchievements() {
        assertNull(Progress(coins = 10).choose(Theme.SPACE))
        val bought = Progress(coins = 1000).choose(BottleStyle.FLASK)!!
        assertEquals(500, bought.coins)
        assertEquals(500, bought.choose(BottleStyle.CLASSIC)!!.choose(BottleStyle.FLASK)!!.coins)
        val solved = Progress().complete(1, 1, 1).first
        val claimed = solved.claim(Achievement.FIRST_SOLVE)!!
        assertNull(claimed.claim(Achievement.FIRST_SOLVE))
        val full = claimed.copy(themes = setOf(Theme.NIGHT, Theme.OCEAN), theme = Theme.OCEAN, giftDay = 5)
        assertEquals(full, Progress.decode(full.encode()))
    }
}
