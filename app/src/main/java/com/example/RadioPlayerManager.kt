package com.example

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log

class RadioPlayerManager(private val onStateChanged: (PlayerState) -> Unit) {
    private var mediaPlayer: MediaPlayer? = null
    private var currentUrl: String? = null
    private var isMuted = false
    private var currentVolume = 0.8f

    fun play(url: String) {
        currentUrl = url
        try {
            stop()
            onStateChanged(PlayerState.Buffering)
            
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { mp ->
                    Log.d("RadioPlayer", "Stream is prepared and starting play")
                    mp.start()
                    // Set correct volume on start
                    val finalVol = if (isMuted) 0f else currentVolume
                    mp.setVolume(finalVol, finalVol)
                    onStateChanged(PlayerState.Playing)
                }
                setOnErrorListener { _, what, extra ->
                    Log.e("RadioPlayer", "MediaPlayer Error: what=$what, extra=$extra")
                    onStateChanged(PlayerState.Error("Falha na conexão (Código: $what)"))
                    false
                }
                setOnCompletionListener {
                    Log.d("RadioPlayer", "Stream completed")
                    onStateChanged(PlayerState.Stopped)
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            Log.e("RadioPlayer", "Failed to setup MediaPlayer", e)
            onStateChanged(PlayerState.Error(e.localizedMessage ?: "Erro desconhecido"))
        }
    }

    fun pause() {
        mediaPlayer?.let {
            try {
                if (it.isPlaying) {
                    it.pause()
                    onStateChanged(PlayerState.Paused)
                }
            } catch (e: Exception) {
                Log.e("RadioPlayer", "Failed to pause MediaPlayer", e)
            }
        }
    }

    fun resume() {
        // If we have a stream, it's usually better to reconnect to stay live
        // rather than resuming from standard pause buffer. Let's re-connect!
        currentUrl?.let {
            play(it)
        } ?: run {
            mediaPlayer?.let {
                try {
                    it.start()
                    onStateChanged(PlayerState.Playing)
                } catch (e: Exception) {
                    Log.e("RadioPlayer", "Failed to resume MediaPlayer", e)
                }
            }
        }
    }

    fun setVolume(volume: Float) {
        currentVolume = volume.coerceIn(0f, 1f)
        if (!isMuted) {
            applyVolume(currentVolume)
        }
    }

    fun setMute(mute: Boolean) {
        isMuted = mute
        val finalVol = if (isMuted) 0f else currentVolume
        applyVolume(finalVol)
    }

    private fun applyVolume(vol: Float) {
        try {
            mediaPlayer?.setVolume(vol, vol)
        } catch (e: Exception) {
            Log.e("RadioPlayer", "Failed to set volume", e)
        }
    }

    fun stop() {
        mediaPlayer?.let {
            try {
                if (it.isPlaying) {
                    it.stop()
                }
                it.reset()
                it.release()
            } catch (e: Exception) {
                Log.e("RadioPlayer", "Error releasing MediaPlayer", e)
            }
        }
        mediaPlayer = null
        onStateChanged(PlayerState.Stopped)
    }
}
