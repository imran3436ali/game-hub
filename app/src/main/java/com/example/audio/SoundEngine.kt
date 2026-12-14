package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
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

class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            if (value) startMusicIfNeeded() else stopMusic()
        }

    fun playButtonClick() {
        if (!soundEnabled) return
        playTone(frequency = 680.0, durationMs = 45, volume = 0.22f, decay = 18.0)
    }

    fun playTubeSelect() {
        if (!soundEnabled) return
        playTone(frequency = 880.0, durationMs = 70, volume = 0.25f, decay = 16.0)
    }

    fun playPourLiquid() {
        if (!soundEnabled) return
        scope.launch {
            val baseFreqs = listOf(420.0, 490.0, 560.0, 640.0)
            baseFreqs.forEachIndexed { idx, freq ->
                playToneSync(
                    frequency = freq + (idx * 25.0),
                    durationMs = 85,
                    volume = 0.20f,
                    decay = 8.0
                )
                delay(45L)
            }
        }
    }

    fun playSuccessMove() {
        if (!soundEnabled) return
        scope.launch {
            playToneSync(frequency = 587.33, durationMs = 90, volume = 0.22f, decay = 12.0)
            delay(50L)
            playToneSync(frequency = 783.99, durationMs = 120, volume = 0.24f, decay = 10.0)
        }
    }

    fun playInvalidMove() {
        if (!soundEnabled) return
        scope.launch {
            playToneSync(frequency = 190.0, durationMs = 95, volume = 0.28f, decay = 12.0)
            delay(40L)
            playToneSync(frequency = 155.0, durationMs = 120, volume = 0.26f, decay = 12.0)
        }
    }

    fun playCoinCollect() {
        if (!soundEnabled) return
        scope.launch {
            playToneSync(frequency = 987.77, durationMs = 80, volume = 0.25f, decay = 14.0)
            delay(55L)
            playToneSync(frequency = 1318.51, durationMs = 140, volume = 0.28f, decay = 10.0)
        }
    }

    fun playLevelComplete() {
        if (!soundEnabled) return
        scope.launch {
            val fanfare = listOf(523.25, 659.25, 783.99, 1046.50)
            fanfare.forEach { freq ->
                playToneSync(frequency = freq, durationMs = 160, volume = 0.28f, decay = 6.5)
                delay(85L)
            }
        }
    }

    fun startMusicIfNeeded() {
        if (!musicEnabled || musicJob?.isActive == true) return
        musicJob = scope.launch {
            // Soft calm ambient marimba progression (Cmaj7 -> Am7 -> Fmaj7 -> G6)
            val progression = listOf(
                261.63, 329.63, 392.00, 493.88,
                220.00, 261.63, 329.63, 392.00,
                174.61, 220.00, 261.63, 329.63,
                196.00, 246.94, 293.66, 329.63
            )
            var index = 0
            while (isActive && musicEnabled) {
                playToneSync(
                    frequency = progression[index % progression.size],
                    durationMs = 380,
                    volume = 0.08f,
                    decay = 4.2
                )
                index++
                delay(460L)
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun playTone(frequency: Double, durationMs: Int, volume: Float, decay: Double) {
        scope.launch {
            playToneSync(frequency, durationMs, volume, decay)
        }
    }

    private fun playToneSync(frequency: Double, durationMs: Int, volume: Float, decay: Double) {
        runCatching {
            val sampleRate = 22050
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val envelope = exp(-decay * t)
                val attack = if (i < 120) i / 120.0 else 1.0
                val sample = sin(2.0 * PI * frequency * t) * envelope * attack * volume
                buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 20L)
            track.stop()
            track.release()
        }
    }
}
