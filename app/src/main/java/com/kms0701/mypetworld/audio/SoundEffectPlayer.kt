package com.kms0701.mypetworld.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin

enum class SoundEffect {
    TAP,
    EGG_CRACK,
    HATCH,
    EAT,
    BATH,
    SLEEP,
    PET_HEART,
    COIN,
    LEVEL_UP,
    JUMP,
    GAME_WIN,
    GAME_FAIL
}

class SoundEffectPlayer {
    @Volatile
    var enabled: Boolean = true

    private val executor = Executors.newSingleThreadExecutor()

    fun play(effect: SoundEffect) {
        if (!enabled) return
        executor.execute {
            runCatching {
                when (effect) {
                    SoundEffect.TAP -> playNotes(listOf(660.0 to 45))
                    SoundEffect.EGG_CRACK -> playNotes(listOf(320.0 to 45, 520.0 to 55))
                    SoundEffect.HATCH -> playNotes(listOf(523.25 to 80, 659.25 to 80, 783.99 to 80, 1046.5 to 180))
                    SoundEffect.EAT -> playNotes(listOf(440.0 to 55, 587.33 to 55, 659.25 to 80))
                    SoundEffect.BATH -> playNotes(listOf(740.0 to 50, 880.0 to 50, 987.77 to 90))
                    SoundEffect.SLEEP -> playNotes(listOf(523.25 to 110, 440.0 to 130, 392.0 to 170))
                    SoundEffect.PET_HEART -> playNotes(listOf(783.99 to 60, 987.77 to 80, 1174.66 to 110))
                    SoundEffect.COIN -> playNotes(listOf(987.77 to 50, 1318.51 to 110))
                    SoundEffect.LEVEL_UP -> playNotes(
                        listOf(523.25 to 75, 659.25 to 75, 783.99 to 75, 1046.5 to 100, 1318.51 to 180)
                    )
                    SoundEffect.JUMP -> playNotes(listOf(420.0 to 45, 640.0 to 65))
                    SoundEffect.GAME_WIN -> playNotes(
                        listOf(587.33 to 80, 739.99 to 80, 880.0 to 90, 1174.66 to 190)
                    )
                    SoundEffect.GAME_FAIL -> playNotes(listOf(360.0 to 90, 280.0 to 120, 210.0 to 160))
                }
            }
        }
    }

    private fun playNotes(notes: List<Pair<Double, Int>>) {
        val sampleRate = 22050
        val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
        if (totalSamples <= 0) return

        val pcm = ShortArray(totalSamples)
        var offset = 0
        for ((freq, durationMs) in notes) {
            val count = (sampleRate * durationMs) / 1000
            for (i in 0 until count) {
                val env = when {
                    i < 120 -> i / 120.0
                    i > count - 200 -> ((count - i).coerceAtLeast(0)) / 200.0
                    else -> 1.0
                }
                val sample = sin(2.0 * PI * freq * i / sampleRate) * env * 0.28
                pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }
            offset += count
        }

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferBytes = maxOf(minBuf, pcm.size * 2)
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
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        val sleepMs = (totalSamples * 1000L) / sampleRate + 35L
        Thread.sleep(sleepMs)
        track.stop()
        track.release()
    }
}
