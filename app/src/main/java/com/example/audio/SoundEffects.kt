package com.example.audio

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log

class SoundEffects {
    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
        } catch (e: Exception) {
            Log.e("SoundEffects", "ToneGenerator initialization failed", e)
        }
    }

    fun playCorrect() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 150)
        } catch (e: Exception) {
            Log.e("SoundEffects", "Error playing tone", e)
        }
    }

    fun playWrong() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_SUP_ERROR, 200)
        } catch (e: Exception) {
            Log.e("SoundEffects", "Error playing tone", e)
        }
    }

    fun playStreak() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 250)
        } catch (e: Exception) {
            Log.e("SoundEffects", "Error playing tone", e)
        }
    }

    fun playVictory() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_CONFIRM, 400)
        } catch (e: Exception) {
            Log.e("SoundEffects", "Error playing tone", e)
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
            toneGenerator = null
        } catch (e: Exception) {
            Log.e("SoundEffects", "Error releasing ToneGenerator", e)
        }
    }
}
