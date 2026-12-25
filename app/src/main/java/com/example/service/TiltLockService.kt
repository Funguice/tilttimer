package com.example.service

import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TiltLockService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())
    private var guardJob: Job? = null
    private var lastBringToFrontTime = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopGuard()
            return START_NOT_STICKY
        }

        try {
            val notification = buildNotification()
            val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            } else {
                0
            }
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, fgsType)
        } catch (_: Exception) {}

        startGuardLoop()
        return START_STICKY
    }

    private fun startGuardLoop() {
        guardJob?.cancel()
        guardJob = serviceScope.launch {
            val am = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
            val prefs = getSharedPreferences("tilt_settings", Context.MODE_PRIVATE)

            while (isActive) {
                delay(1000L)
                val isSessionActive = prefs.getBoolean("session_active", false)
                val endTime = prefs.getLong("session_end_time", 0L)
                val now = System.currentTimeMillis()

                if (isSessionActive && com.example.viewmodel.TiltTimerViewModel.wasSessionInterruptedByReboot(applicationContext, prefs, now)) {
                    com.example.viewmodel.TiltTimerViewModel.clearSessionPrefs(prefs, commit = true)
                    stopGuard()
                    break
                }

                if (isSessionActive && now < endTime) {
                    val isScreenInteractive = pm?.isInteractive ?: true
                    if (!isScreenInteractive) {
                        continue
                    }

                    val isOurAppForeground = try {
                        val processes = am?.runningAppProcesses
                        processes?.any {
                            it.processName == packageName &&
                                (it.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND ||
                                 it.importance == 325 /* IMPORTANCE_TOP_SLEEPING */)
                        } == true
                    } catch (_: Exception) {
                        true
                    }

                    // If user navigated away while screen is actively on, bounce back with 1s cooldown
                    if (!isOurAppForeground && (now - lastBringToFrontTime > 1000L)) {
                        lastBringToFrontTime = now
                        bringMainActivityToFront()
                    }
                } else if (!isSessionActive || now >= endTime) {
                    stopGuard()
                    break
                }
            }
        }
    }

    private fun bringMainActivityToFront() {
        try {
            val restartIntent = Intent(applicationContext, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(restartIntent)
        } catch (_: Exception) {}
    }

    private fun stopGuard() {
        guardJob?.cancel()
        guardJob = null
        try {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        } catch (_: Exception) {}
        stopSelf()
    }

    private fun localizedContext(): Context {
        val prefs = getSharedPreferences("tilt_settings", Context.MODE_PRIVATE)
        val lang = com.example.ui.settings.AppLanguage.fromCode(
            prefs.getString(com.example.viewmodel.TiltTimerViewModel.KEY_APP_LANGUAGE, null)
        )
        return lang.createLocalizedContext(this)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val res = localizedContext()
            val channel = NotificationChannel(
                CHANNEL_ID,
                res.getString(R.string.notif_channel_lock_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = res.getString(R.string.notif_channel_lock_desc)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setSound(null, null)
                enableVibration(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val res = localizedContext()
        val launchIntent = Intent(applicationContext, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(res.getString(R.string.notif_lock_title))
            .setContentText(res.getString(R.string.notif_lock_text))
            .setSmallIcon(R.drawable.ic_stat_lock)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(pendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        guardJob?.cancel()
    }

    companion object {
        const val CHANNEL_ID = "tilt_lock_guard_channel"
        const val NOTIFICATION_ID = 2001
        const val ACTION_STOP = "com.example.action.STOP_GUARD"
    }
}
