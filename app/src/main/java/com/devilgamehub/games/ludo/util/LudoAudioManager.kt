package com.devilgamehub.games.ludo.util

import android.content.Context
import android.media.ToneGenerator
import android.media.AudioManager
import android.util.Log

class LudoAudioManager private constructor(context: Context) {

    private var isMuted: Boolean = false
    private var toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 80)
    } catch (e: Exception) {
        null
    }

    fun toggleMute(): Boolean {
        isMuted = !isMuted
        return isMuted
    }

    fun playDiceRollSound() {
        if (isMuted) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
        } catch (e: Exception) {
            Log.w("LudoAudioManager", "Error playing dice roll sound: ${e.message}")
        }
    }

    fun playPawnMoveSound() {
        if (isMuted) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 80)
        } catch (e: Exception) {
            Log.w("LudoAudioManager", "Error playing pawn move sound: ${e.message}")
        }
    }

    fun playPawnCaptureSound() {
        if (isMuted) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 200)
        } catch (e: Exception) {
            Log.w("LudoAudioManager", "Error playing capture sound: ${e.message}")
        }
    }

    fun playWinSound() {
        if (isMuted) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_SUP_CONFIRM, 400)
        } catch (e: Exception) {
            Log.w("LudoAudioManager", "Error playing win sound: ${e.message}")
        }
    }

    fun release() {
        toneGenerator?.release()
        toneGenerator = null
    }

    companion object {
        @Volatile
        private var INSTANCE: LudoAudioManager? = null

        fun getInstance(context: Context): LudoAudioManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LudoAudioManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
