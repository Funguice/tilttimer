package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.os.UserManagerCompat
import com.example.viewmodel.TiltTimerViewModel

/**
 * Aborts any unfinished focus countdown after device reboot (no reward),
 * and resumes an active guard after in-session app updates.
 */
class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action !in SUPPORTED_ACTIONS) return

        // Credential-encrypted SharedPreferences cannot be accessed until the user unlocks once.
        if (!UserManagerCompat.isUserUnlocked(context)) return

        val appCtx = context.applicationContext

        val tiltPrefs = appCtx.getSharedPreferences("tilt_settings", Context.MODE_PRIVATE)
        if (action in REBOOT_ACTIONS) {
            if (tiltPrefs.getBoolean(TiltTimerViewModel.KEY_SESSION_ACTIVE, false)) {
                TiltTimerViewModel.clearSessionPrefs(tiltPrefs, commit = true)
            }
            return
        }

        // Only for in-session app updates (MY_PACKAGE_REPLACED) without reboot: resume active guard
        val isSessionActive = tiltPrefs.getBoolean(TiltTimerViewModel.KEY_SESSION_ACTIVE, false)
        val endTime = tiltPrefs.getLong(TiltTimerViewModel.KEY_SESSION_END_TIME, 0L)
        if (isSessionActive && System.currentTimeMillis() < endTime &&
            !TiltTimerViewModel.wasSessionInterruptedByReboot(appCtx, tiltPrefs)
        ) {
            try {
                val lockIntent = Intent(appCtx, TiltLockService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appCtx.startForegroundService(lockIntent)
                } else {
                    appCtx.startService(lockIntent)
                }
            } catch (_: Exception) {}
        }
    }

    companion object {
        private val REBOOT_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON",
            "com.htc.intent.action.QUICKBOOT_POWERON"
        )

        private val SUPPORTED_ACTIONS = REBOOT_ACTIONS + Intent.ACTION_MY_PACKAGE_REPLACED
    }
}
