package com.iksirrafi.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.iksirrafi.game.R

enum class Sfx(val res: Int) {
    SELECT(R.raw.select), CLICK(R.raw.click), POUR(R.raw.pour),
    SUCCESS(R.raw.success), INVALID(R.raw.invalid), WIN(R.raw.win),
    REVEAL(R.raw.reveal), CHEST(R.raw.chest), FIREWORK(R.raw.firework),
}

/** Ses efektleri, müzik ve titreşim. */
class Feedback(private val context: Context) {
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    private val pool = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(attributes).build()
    private val ids = Sfx.entries.associateWith { pool.load(context, it.res, 1) }
    private var music: MediaPlayer? = null
    private var foreground = false

    var soundEnabled = true
    var vibrationEnabled = true
    var musicEnabled = false
        set(value) {
            field = value
            updateMusic()
        }

    fun play(sfx: Sfx, rate: Float = 1f) {
        if (soundEnabled) ids[sfx]?.let { pool.play(it, 1f, 1f, 1, 0, rate) }
    }

    fun vibrate(milliseconds: Long = 30) {
        if (!vibrationEnabled) return
        val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        vibrator.vibrate(VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    fun onForeground(active: Boolean) {
        foreground = active
        updateMusic()
    }

    private fun updateMusic() {
        if (musicEnabled && foreground) {
            val player = music ?: MediaPlayer.create(context, R.raw.music)?.also {
                it.isLooping = true
                it.setVolume(0.35f, 0.35f)
                music = it
            }
            if (player?.isPlaying == false) player.start()
        } else {
            music?.takeIf { it.isPlaying }?.pause()
        }
    }

    fun release() {
        pool.release()
        music?.release()
        music = null
    }
}
