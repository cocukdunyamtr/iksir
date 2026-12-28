package com.iksirrafi.game

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.iksirrafi.core.AdPolicy
import com.iksirrafi.core.Booster
import com.iksirrafi.core.LevelRepository
import com.iksirrafi.core.Move
import com.iksirrafi.core.Progress
import com.iksirrafi.core.Reward
import com.iksirrafi.core.Rules
import com.iksirrafi.core.Session
import com.iksirrafi.core.SolveResult
import com.iksirrafi.core.Solver
import com.iksirrafi.core.Tube
import com.iksirrafi.game.ads.AdProvider
import com.iksirrafi.game.ads.NoAds
import com.iksirrafi.game.audio.Feedback
import com.iksirrafi.game.audio.Sfx
import com.iksirrafi.game.data.ProgressStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Screen { MENU, GAME, LEVELS, SETTINGS, STATS }

data class Pour(val id: Int, val before: List<Tube>, val move: Move)

data class Shake(val id: Int, val index: Int)

enum class Notice { DEAD_END, NO_HINT, NOT_ENOUGH_COINS, BOTTLE_ALREADY_ADDED, NOTHING_TO_UNDO }

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val store = ProgressStore(application)
    private val saves = Channel<Progress>(Channel.CONFLATED)
    private val ads: AdProvider = NoAds
    val feedback = Feedback(application)

    var progress by mutableStateOf<Progress?>(null)
        private set
    var screen by mutableStateOf(Screen.MENU)
        private set
    var session by mutableStateOf<Session?>(null)
        private set
    var selected by mutableStateOf<Int?>(null)
        private set
    var pour by mutableStateOf<Pour?>(null)
        private set
    var shake by mutableStateOf<Shake?>(null)
        private set
    var hint by mutableStateOf<Move?>(null)
        private set
    var reward by mutableStateOf<Reward?>(null)
        private set
    var paused by mutableStateOf(false)
        private set
    var thinking by mutableStateOf(false)
        private set
    var notice by mutableStateOf<Notice?>(null)
        private set

    private var settingsReturn = Screen.MENU
    private var animationId = 0
    private var pendingReward: Reward? = null
    private var completedSinceAd = 0

    init {
        viewModelScope.launch { for (value in saves) store.save(value) }
        viewModelScope.launch {
            val loaded = store.load()
            progress = loaded
            applySettings(loaded)
        }
    }

    private fun update(value: Progress) {
        progress = value
        applySettings(value)
        saves.trySend(value)
    }

    private fun applySettings(value: Progress) {
        feedback.soundEnabled = value.sound
        feedback.vibrationEnabled = value.vibration
        feedback.musicEnabled = value.music
    }

    fun click() = feedback.play(Sfx.CLICK)

    // Gezinme

    fun show(target: Screen) {
        click()
        if (target == Screen.SETTINGS) settingsReturn = screen
        if (target == Screen.MENU) leaveBoard()
        screen = target
    }

    fun back() {
        when {
            screen == Screen.GAME && reward != null -> show(Screen.MENU)
            screen == Screen.GAME -> setPause(!paused)
            screen == Screen.SETTINGS -> show(settingsReturn)
            else -> show(Screen.MENU)
        }
    }

    fun setPause(value: Boolean) {
        click()
        paused = value
    }

    private fun leaveBoard() {
        clearTransient()
        reward = null
        pendingReward = null
        paused = false
    }

    private fun clearTransient() {
        selected = null
        pour = null
        shake = null
        hint = null
        notice = null
    }

    // Seviyeler

    private fun savedSession(): Session? = progress?.session?.let { Session.decode(it) }

    val savedLevel: Int? get() = savedSession()?.level?.number

    fun continueGame() {
        savedSession()?.let { enter(it) }
    }

    fun play(level: Int) {
        val current = progress ?: return
        if (level > current.unlocked) return
        val saved = savedSession()
        if (saved?.level?.number == level) {
            enter(saved)
            return
        }
        if (thinking) return
        thinking = true
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.Default) { LevelRepository.load(level) }
            thinking = false
            // Başka seviyeye geçilirken kullanılmamış sayılan ek şişe iade edilir.
            if (saved?.extraBottle == true) refundBottle()
            enter(Session(loaded))
        }
    }

    private fun enter(next: Session) {
        click()
        leaveBoard()
        session = next
        screen = Screen.GAME
        persist(next)
    }

    private fun persist(value: Session) {
        val current = progress ?: return
        update(current.copy(session = value.encode()))
    }

    private fun refundBottle() {
        progress?.let { update(it.addStock(Booster.EXTRA_BOTTLE, 1)) }
    }

    // Hamleler

    private val inputLocked: Boolean get() = pour != null || reward != null || pendingReward != null || paused || thinking

    fun tap(index: Int) {
        val current = session ?: return
        if (inputLocked || index !in current.tubes.indices) return
        notice = null
        val from = selected
        when {
            from == null -> if (current.tubes[index].isNotEmpty() && !Rules.isComplete(current.tubes[index])) {
                selected = index
                feedback.play(Sfx.SELECT)
            }
            from == index -> {
                selected = null
                feedback.play(Sfx.SELECT)
            }
            else -> {
                val next = current.pour(from, index)
                if (next == null) invalid(index) else commitPour(current, next)
            }
        }
    }

    private fun invalid(index: Int) {
        shake = Shake(++animationId, index)
        selected = null
        feedback.play(Sfx.INVALID)
        feedback.vibrate(40)
    }

    private fun commitPour(before: Session, next: Session) {
        val move = next.history.last()
        selected = null
        hint = null
        session = next
        pour = Pour(++animationId, before.tubes, move)
        feedback.play(Sfx.POUR)
        // Sonuç animasyondan önce kaydedilir; uygulama kapansa da kaybolmaz.
        if (next.isSolved) {
            val current = progress ?: return
            val (updated, earned) = current.complete(next.level.number, next.moves, next.level.par)
            pendingReward = earned
            completedSinceAd++
            update(updated)
        } else {
            persist(next)
        }
    }

    fun pourFinished(id: Int) {
        val finished = pour?.takeIf { it.id == id } ?: return
        val current = session ?: return
        pour = null
        val target = finished.move.to
        if (Rules.isComplete(current.tubes[target])) {
            feedback.play(Sfx.SUCCESS)
            feedback.vibrate()
        }
        if (pendingReward != null) {
            viewModelScope.launch {
                delay(550)
                val earned = pendingReward ?: return@launch
                pendingReward = null
                reward = earned
                feedback.play(Sfx.WIN)
                feedback.vibrate(120)
            }
        } else if (Rules.legalMoves(current.tubes).isEmpty()) {
            notice = Notice.DEAD_END
        }
    }

    // Güçlendiriciler

    fun undo() {
        val current = session ?: return
        if (inputLocked) return
        val previous = current.undo() ?: run { notice = Notice.NOTHING_TO_UNDO; return }
        if (!spend(Booster.UNDO)) return
        clearTransient()
        session = previous
        persist(previous)
    }

    fun addBottle() {
        val current = session ?: return
        if (inputLocked) return
        val next = current.addBottle() ?: run { notice = Notice.BOTTLE_ALREADY_ADDED; return }
        if (!spend(Booster.EXTRA_BOTTLE)) return
        clearTransient()
        session = next
        persist(next)
    }

    /** Ücret yalnızca ipucu gerçekten bulunursa alınır. */
    fun requestHint() {
        val current = session ?: return
        if (inputLocked || hint != null) return
        if (progress?.canAfford(Booster.HINT) != true) {
            notice = Notice.NOT_ENOUGH_COINS
            return
        }
        click()
        selected = null
        notice = null
        thinking = true
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) { Solver.solve(current.tubes, 150_000) }
            thinking = false
            if (session != current || screen != Screen.GAME) return@launch
            when {
                result is SolveResult.Solved && result.moves.isNotEmpty() ->
                    if (spend(Booster.HINT)) hint = result.moves.first()
                result == SolveResult.Unsolvable -> notice = Notice.DEAD_END
                else -> notice = Notice.NO_HINT
            }
        }
    }

    private fun spend(booster: Booster): Boolean {
        val next = progress?.spend(booster)
        if (next == null) {
            notice = Notice.NOT_ENOUGH_COINS
            feedback.play(Sfx.INVALID)
            return false
        }
        update(next)
        click()
        return true
    }

    fun restart() {
        val current = session ?: return
        if (thinking) return
        click()
        if (current.extraBottle && !current.isSolved) refundBottle()
        leaveBoard()
        val fresh = current.restart()
        session = fresh
        persist(fresh)
    }

    fun replay() = restart()

    fun nextLevel() {
        val number = session?.level?.number ?: return
        if (AdPolicy.shouldShowInterstitial(number, completedSinceAd)) {
            completedSinceAd = 0
            ads.showInterstitial { play(number + 1) }
        } else {
            play(number + 1)
        }
    }

    // Ayarlar

    fun settings(change: (Progress) -> Progress) {
        val current = progress ?: return
        update(change(current))
        click()
    }

    fun resetProgress() {
        val current = progress ?: return
        session = null
        leaveBoard()
        update(current.reset())
        click()
    }

    override fun onCleared() = feedback.release()
}
