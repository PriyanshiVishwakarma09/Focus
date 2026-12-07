package com.example.focus

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** Tiny synthesizer – no sound files needed. f = 0.0 means a "party popper" noise burst. */
object Sfx {
    private const val RATE = 22050
    private class N(val f: Double, val ms: Int, val gain: Double = 1.0)

    private const val C5 = 523.25; private const val E5 = 659.25; private const val G5 = 783.99
    private const val C6 = 1046.5; private const val E6 = 1318.5; private const val G6 = 1568.0

    fun levelUp() = play(listOf(N(0.0, 90, 0.8), N(C5, 110), N(E5, 110), N(G5, 110), N(C6, 420)))

    fun crown() = play(
        listOf(
            N(0.0, 90, 0.8), N(0.0, 90, 0.8),
            N(C5, 110), N(E5, 110), N(G5, 110), N(C6, 130), N(G5, 110), N(C6, 130), N(E6, 130), N(G6, 750)
        )
    )

    private fun render(notes: List<N>): ShortArray {
        val total = notes.sumOf { it.ms } * RATE / 1000
        val out = ShortArray(total)
        val rnd = java.util.Random(7)
        var pos = 0
        for (n in notes) {
            val len = n.ms * RATE / 1000
            for (i in 0 until len) {
                val t = i.toDouble() / RATE
                val v = if (n.f == 0.0) {
                    (rnd.nextDouble() * 2 - 1) * exp(-9.0 * i / len)
                } else {
                    val env = minOf(1.0, t / 0.005) * exp(-3.0 * i / len)
                    (sin(2 * PI * n.f * t) + 0.35 * sin(4 * PI * n.f * t) + 0.15 * sin(6 * PI * n.f * t)) / 1.5 * env
                }
                out[pos + i] = (v * n.gain * 0.55 * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767).toShort()
            }
            pos += len
        }
        return out
    }

    private fun play(notes: List<N>) {
        Thread {
            var track: AudioTrack? = null
            try {
                val pcm = render(notes)
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep(pcm.size * 1000L / RATE + 250)
            } catch (e: Throwable) {
                // sound is a bonus – never crash the app because of it
            } finally {
                try { track?.release() } catch (e: Throwable) { }
            }
        }.start()
    }
}