package dev.voicelock

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class VolumeLockService : Service() {

    // #region State
    private lateinit var audioManager: AudioManager
    private val handler = Handler(Looper.getMainLooper())
    private val retryDelaysMs = longArrayOf(0, 300, 800, 1500, 3000, 6000)

    private val modeListener = AudioManager.OnModeChangedListener { mode ->
        if (mode == AudioManager.MODE_IN_COMMUNICATION) {
            applyWithRetries()
        } else {
            handler.removeCallbacksAndMessages(null)
        }
    }
    // #endregion

    // #region Lifecycle
    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(AudioManager::class.java)
        audioManager.addOnModeChangedListener(mainExecutor, modeListener)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(
            NOTIFICATION_ID,
            buildNotification(),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )
        if (audioManager.mode == AudioManager.MODE_IN_COMMUNICATION) {
            applyWithRetries()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        audioManager.removeOnModeChangedListener(modeListener)
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
    // #endregion

    // #region Volume
    private fun applyWithRetries() {
        handler.removeCallbacksAndMessages(null)
        retryDelaysMs.forEach { delay ->
            handler.postDelayed({ applyVolume() }, delay)
        }
    }

    private fun applyVolume() {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL)
        val target = Prefs.level(this).coerceIn(0, max)
        if (audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL) != target) {
            audioManager.setStreamVolume(AudioManager.STREAM_VOICE_CALL, target, 0)
        }
    }
    // #endregion

    // #region Notification
    private fun buildNotification(): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "VoiceLock", NotificationManager.IMPORTANCE_MIN)
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentTitle("VoiceLock active")
            .setContentText("Call volume is locked on voice calls")
            .setOngoing(true)
            .build()
    }
    // #endregion

    companion object {
        private const val CHANNEL_ID = "voicelock"
        private const val NOTIFICATION_ID = 1

        fun start(context: Context) {
            context.startForegroundService(Intent(context, VolumeLockService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, VolumeLockService::class.java))
        }
    }
}
