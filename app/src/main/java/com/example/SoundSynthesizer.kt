package com.example

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.sin

object SoundSynthesizer {

    suspend fun playLaser() = withContext(Dispatchers.Default) {
        val sampleRate = 44100
        val duration = 0.35f
        val numSamples = (duration * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toFloat() / sampleRate
            // Frequency sweeps down rapidly from 1500Hz to 200Hz
            val freq = 1500.0 - (1300.0 * (t.toDouble() / duration.toDouble()))
            val angle = 2.0 * Math.PI * freq * t.toDouble()
            buffer[i] = (sin(angle) * Short.MAX_VALUE * 0.4).toInt().toShort()
        }
        playBuffer(buffer, sampleRate)
    }

    suspend fun playCoin() = withContext(Dispatchers.Default) {
        val sampleRate = 44100
        val duration = 0.3f
        val numSamples = (duration * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toFloat() / sampleRate
            // Retro double-beep coin sound
            val freq = if (t < duration / 2.5f) 987.77 else 1318.51
            val angle = 2.0 * Math.PI * freq * t.toDouble()
            buffer[i] = (sin(angle) * Short.MAX_VALUE * 0.3).toInt().toShort()
        }
        playBuffer(buffer, sampleRate)
    }

    suspend fun playAirhorn() = withContext(Dispatchers.Default) {
        val sampleRate = 44100
        val duration = 0.5f
        val numSamples = (duration * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toFloat() / sampleRate
            // Oscillating pitch base frequency around 140Hz layered with rich brassy harmonics
            val freq1 = 140.0 + sin(2.0 * Math.PI * 25.0 * t.toDouble()) * 6.0
            val freq2 = freq1 * 2.0
            val freq3 = freq1 * 3.0
            val angle1 = 2.0 * Math.PI * freq1 * t.toDouble()
            val angle2 = 2.0 * Math.PI * freq2 * t.toDouble()
            val angle3 = 2.0 * Math.PI * freq3 * t.toDouble()
            
            val sample = (sin(angle1) * 0.45 + sin(angle2) * 0.3 + sin(angle3) * 0.15) * Short.MAX_VALUE
            buffer[i] = sample.coerceIn(-Short.MAX_VALUE.toDouble(), Short.MAX_VALUE.toDouble()).toInt().toShort()
        }
        playBuffer(buffer, sampleRate)
    }

    suspend fun playAlarm() = withContext(Dispatchers.Default) {
        val sampleRate = 44100
        val duration = 0.6f
        val numSamples = (duration * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toFloat() / sampleRate
            // Alternating siren wave: pitch oscillates from 400Hz to 800Hz
            val freq = 600.0 + sin(2.0 * Math.PI * 5.0 * t.toDouble()) * 200.0
            val angle = 2.0 * Math.PI * freq * t.toDouble()
            buffer[i] = (sin(angle) * Short.MAX_VALUE * 0.35).toInt().toShort()
        }
        playBuffer(buffer, sampleRate)
    }

    fun playScratch() {
        val sampleRate = 44100
        val duration = 0.15f // short scratch
        val numSamples = (duration * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i.toFloat() / sampleRate
            // Pitch sweeps up and down quickly
            val freq = 120.0 + sin(Math.PI * (t / duration).toDouble()) * 600.0
            val angle = 2.0 * Math.PI * freq * t.toDouble()
            buffer[i] = (sin(angle) * Short.MAX_VALUE * 0.4).toInt().toShort()
        }
        playBuffer(buffer, sampleRate)
    }

    private fun playBuffer(buffer: ShortArray, sampleRate: Int) {
        try {
            val audioTrack = AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                buffer.size * 2,
                AudioTrack.MODE_STATIC
            )
            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
            
            // Auto-cleanup track
            Thread {
                Thread.sleep((buffer.size.toFloat() / sampleRate * 1000).toLong() + 50)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (e: Exception) {
                    // ignore
                }
            }.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
