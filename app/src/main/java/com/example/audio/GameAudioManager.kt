package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class GameAudioManager(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    private var musicJob: Job? = null
    @Volatile var soundEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true
    @Volatile var vibrationEnabled: Boolean = true

    private val pentatonicHz = doubleArrayOf(
        523.25, // C5
        587.33, // D5
        659.25, // E5
        783.99, // G5
        880.00, // A5
        1046.50, // C6
        1174.66, // D6
        1318.51, // E6
    )

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun updateSettings(sound: Boolean, music: Boolean, vibration: Boolean) {
        soundEnabled = sound
        vibrationEnabled = vibration
        val wasMusic = musicEnabled
        musicEnabled = music
        if (music && !wasMusic) {
            startMusic()
        } else if (!music) {
            stopMusic()
        }
    }

    fun startMusic() {
        if (!musicEnabled || musicJob?.isActive == true) return
        musicJob = scope.launch {
            // Soft cheerful candy kingdom music-box loop
            val melody = doubleArrayOf(
                523.25, 659.25, 783.99, 659.25,
                587.33, 698.46, 880.00, 698.46,
                523.25, 659.25, 1046.50, 783.99,
                698.46, 587.33, 659.25, 523.25,
            )
            var idx = 0
            while (isActive && musicEnabled) {
                val freq = melody[idx % melody.size]
                val samples = synthesizeTone(
                    freqStart = freq,
                    freqEnd = freq,
                    durationMs = 420,
                    volume = 0.08f,
                    decay = 5.0,
                    harmonic = 0.25,
                )
                playPcm(samples)
                idx++
                delay(460L)
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playButtonClick() {
        if (!soundEnabled) return
        scope.launch {
            playPcm(synthesizeTone(680.0, 920.0, 55, 0.22f, decay = 18.0))
        }
    }

    fun playSwap() {
        if (!soundEnabled) return
        scope.launch {
            playPcm(synthesizeTone(340.0, 560.0, 80, 0.2f, decay = 10.0))
        }
    }

    fun playInvalidSwap() {
        if (!soundEnabled) return
        scope.launch {
            playPcm(synthesizeTone(240.0, 150.0, 130, 0.24f, decay = 8.0))
        }
        vibrate(25L)
    }

    fun playMatchPop(comboStep: Int) {
        if (!soundEnabled) return
        val idx = (comboStep - 1).coerceIn(0, pentatonicHz.lastIndex)
        val freq = pentatonicHz[idx]
        scope.launch {
            playPcm(synthesizeTone(freq * 0.9, freq * 1.15, 150, 0.34f, decay = 8.5, harmonic = 0.4))
        }
        if (comboStep >= 2) vibrate((20L + comboStep * 8L).coerceAtMost(60L))
    }

    fun playSpecialBlast() {
        if (!soundEnabled) return
        scope.launch {
            playPcm(synthesizeExplosion())
        }
        vibrate(65L)
    }

    fun playVictoryFanfare() {
        if (!soundEnabled) return
        scope.launch {
            val chord = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
            chord.forEach { freq ->
                playPcm(synthesizeTone(freq, freq * 1.01, 180, 0.28f, decay = 4.5, harmonic = 0.35))
                delay(110L)
            }
        }
        vibrate(80L)
    }

    fun playDefeatTone() {
        if (!soundEnabled) return
        scope.launch {
            val notes = doubleArrayOf(440.0, 392.0, 349.23, 293.66)
            notes.forEach { freq ->
                playPcm(synthesizeTone(freq, freq * 0.97, 210, 0.22f, decay = 4.0))
                delay(150L)
            }
        }
    }

    fun playWheelTick() {
        if (!soundEnabled) return
        scope.launch {
            playPcm(synthesizeTone(1100.0, 750.0, 30, 0.16f, decay = 25.0))
        }
    }

    fun vibrate(durationMs: Long) {
        if (!vibrationEnabled) return
        try {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        } catch (_: Throwable) {
            // Safe no-op on emulators without vibrator
        }
    }

    private fun synthesizeTone(
        freqStart: Double,
        freqEnd: Double,
        durationMs: Int,
        volume: Float,
        decay: Double,
        harmonic: Double = 0.15,
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = freqStart + (freqEnd - freqStart) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-decay * t) * (1.0 - exp(-60.0 * t))
            val wave = sin(phase) + harmonic * sin(phase * 2.0)
            val s = (wave * env * volume * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = s.toShort()
        }
        return out
    }

    private fun synthesizeExplosion(): ShortArray {
        val durationMs = 260
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var seed = 1337
        for (i in 0 until count) {
            val t = i.toDouble() / count
            seed = (seed * 16807) % 2147483647
            val noise = ((seed / 2147483647.0) * 2.0 - 1.0)
            val bass = sin(2.0 * PI * (120.0 - 70.0 * t) * i / sampleRate)
            val env = exp(-6.0 * t)
            val mixed = (0.65 * bass + 0.35 * noise) * env * 0.42
            out[i] = (mixed * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun playPcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            val sleepMs = (samples.size * 1000L) / sampleRate + 60L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Audio unavailable on headless environment
        }
    }

    fun release() {
        stopMusic()
    }
}
