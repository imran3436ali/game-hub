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
        playMetallicTone(frequency = 720.0, overtone = 1440.0, durationMs = 42, volume = 0.22f, decay = 22.0)
    }

    // Crisp metallic ratchet lift sound when picking a nut off a bolt
    fun playTubeSelect() {
        if (!soundEnabled) return
        scope.launch {
            playMetallicToneSync(frequency = 980.0, overtone = 2160.0, durationMs = 48, volume = 0.24f, decay = 26.0)
            delay(22L)
            playMetallicToneSync(frequency = 1320.0, overtone = 2640.0, durationMs = 38, volume = 0.14f, decay = 28.0)
        }
    }

    // Threaded screw spin clicks followed by a satisfying steel nut drop clink
    fun playPourLiquid() {
        if (!soundEnabled) return
        scope.launch {
            val threadClicks = listOf(820.0, 940.0, 1080.0)
            threadClicks.forEach { freq ->
                playMetallicToneSync(
                    frequency = freq,
                    overtone = freq * 2.15,
                    durationMs = 36,
                    volume = 0.14f,
                    decay = 30.0
                )
                delay(42L)
            }
            // Landing steel clink
            playMetallicToneSync(
                frequency = 620.0,
                overtone = 1860.0,
                durationMs = 85,
                volume = 0.26f,
                decay = 16.0
            )
        }
    }

    // Satisfying lock chime when a bolt completes 4 matching nuts
    fun playSuccessMove() {
        if (!soundEnabled) return
        scope.launch {
            playMetallicToneSync(frequency = 659.25, overtone = 1318.5, durationMs = 95, volume = 0.24f, decay = 12.0)
            delay(50L)
            playMetallicToneSync(frequency = 987.77, overtone = 1975.5, durationMs = 140, volume = 0.26f, decay = 10.0)
        }
    }

    fun playInvalidMove() {
        if (!soundEnabled) return
        scope.launch {
            playMetallicToneSync(frequency = 185.0, overtone = 310.0, durationMs = 95, volume = 0.28f, decay = 14.0)
            delay(38L)
            playMetallicToneSync(frequency = 142.0, overtone = 240.0, durationMs = 115, volume = 0.25f, decay = 13.0)
        }
    }

    fun playCoinCollect() {
        if (!soundEnabled) return
        scope.launch {
            playMetallicToneSync(frequency = 1046.5, overtone = 2093.0, durationMs = 75, volume = 0.24f, decay = 15.0)
            delay(48L)
            playMetallicToneSync(frequency = 1396.9, overtone = 2793.8, durationMs = 135, volume = 0.28f, decay = 11.0)
        }
    }

    fun playLevelComplete() {
        if (!soundEnabled) return
        scope.launch {
            val fanfare = listOf(523.25, 659.25, 783.99, 1046.50, 1318.51)
            fanfare.forEachIndexed { idx, freq ->
                playMetallicToneSync(
                    frequency = freq,
                    overtone = freq * 2.0,
                    durationMs = if (idx == fanfare.lastIndex) 260 else 140,
                    volume = 0.27f,
                    decay = if (idx == fanfare.lastIndex) 4.8 else 8.0
                )
                delay(78L)
            }
        }
    }

    fun startMusicIfNeeded() {
        if (!musicEnabled || musicJob?.isActive == true) return
        musicJob = scope.launch {
            // Calm workshop marimba loop (Cmaj7 -> Am7 -> Fmaj7 -> G6)
            val progression = listOf(
                261.63, 329.63, 392.00, 493.88,
                220.00, 261.63, 329.63, 392.00,
                174.61, 220.00, 261.63, 329.63,
                196.00, 246.94, 293.66, 329.63
            )
            var index = 0
            while (isActive && musicEnabled) {
                playMetallicToneSync(
                    frequency = progression[index % progression.size],
                    overtone = progression[index % progression.size] * 2.0,
                    durationMs = 360,
                    volume = 0.065f,
                    decay = 4.6
                )
                index++
                delay(470L)
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun playMetallicTone(
        frequency: Double,
        overtone: Double,
        durationMs: Int,
        volume: Float,
        decay: Double
    ) {
        scope.launch {
            playMetallicToneSync(frequency, overtone, durationMs, volume, decay)
        }
    }

    private fun playMetallicToneSync(
        frequency: Double,
        overtone: Double,
        durationMs: Int,
        volume: Float,
        decay: Double
    ) {
        runCatching {
            val sampleRate = 22050
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val envelope = exp(-decay * t)
                val overtoneEnv = exp(-decay * 1.9 * t)
                val attack = if (i < 80) i / 80.0 else 1.0
                val fundamental = sin(2.0 * PI * frequency * t) * envelope
                val harmonic = sin(2.0 * PI * overtone * t) * overtoneEnv * 0.28
                val sample = (fundamental + harmonic) * attack * volume
                buffer[i] = (sample * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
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
