package com.blackzamal.preamp.playback

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class PlaybackService : MediaSessionService() {
    private var session: MediaSession? = null
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null

    private val effectsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val command = intent?.action ?: return
            try {
                when (command) {
                    ACTION_EQ_ENABLED -> equalizer?.enabled = intent.getBooleanExtra(EXTRA_ENABLED, true)
                    ACTION_EQ_BAND -> {
                        val uiBand = intent.getIntExtra(EXTRA_BAND, -1)
                        val level = intent.getIntExtra(EXTRA_LEVEL, 0)
                        val eq = equalizer ?: return
                        val count = eq.numberOfBands.toInt()
                        if (uiBand in 0..4 && count > 0) {
                            val actualBand = (uiBand * (count - 1) / 4).toShort()
                            val range = eq.bandLevelRange
                            eq.setBandLevel(actualBand, level.coerceIn(range[0].toInt(), range[1].toInt()).toShort())
                        }
                    }
                    ACTION_BASS -> bassBoost?.setStrength(intent.getIntExtra(EXTRA_STRENGTH, 0).coerceIn(0, 1000).toShort())
                }
            } catch (_: RuntimeException) {
                // Some devices expose limited or vendor-restricted audio effects.
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this).build()
        session = MediaSession.Builder(this, player).build()
        try {
            val audioSessionId = player.audioSessionId
            if (audioSessionId != 0) {
                equalizer = Equalizer(0, audioSessionId)
                bassBoost = BassBoost(0, audioSessionId)
                equalizer?.enabled = true
                bassBoost?.enabled = true
            }
        } catch (_: RuntimeException) {
            equalizer?.release()
            bassBoost?.release()
            equalizer = null
            bassBoost = null
        }

        val filter = IntentFilter().apply {
            addAction(ACTION_EQ_ENABLED)
            addAction(ACTION_EQ_BAND)
            addAction(ACTION_BASS)
        }
        ContextCompat.registerReceiver(this, effectsReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo) = session

    override fun onDestroy() {
        try { unregisterReceiver(effectsReceiver) } catch (_: IllegalArgumentException) { }
        equalizer?.release()
        bassBoost?.release()
        equalizer = null
        bassBoost = null
        session?.run { player.release(); release() }
        session = null
        super.onDestroy()
    }

    companion object {
        const val ACTION_EQ_ENABLED = "com.blackzamal.preamp.action.EQ_ENABLED"
        const val ACTION_EQ_BAND = "com.blackzamal.preamp.action.EQ_BAND"
        const val ACTION_BASS = "com.blackzamal.preamp.action.BASS"
        const val EXTRA_ENABLED = "enabled"
        const val EXTRA_BAND = "band"
        const val EXTRA_LEVEL = "level"
        const val EXTRA_STRENGTH = "strength"
    }
}
