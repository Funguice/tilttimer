package com.example.viewmodel

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectType
import com.example.audio.TiltSoundPlayer
import com.example.pet.EarnedRewardBreakdown
import com.example.pet.PetWalletManager
import com.example.ui.settings.AppLanguage
import com.example.ui.theme.AppThemeColor
import com.example.sensor.TiltSensorManager
import com.example.stats.LockStatsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

class TiltTimerViewModel(application: Application) : AndroidViewModel(application) {

    private val sensorManager = TiltSensorManager(application)
    private val soundPlayer = TiltSoundPlayer(application)
    private val prefs = application.getSharedPreferences("tilt_settings", Context.MODE_PRIVATE)
    val statsManager = LockStatsManager(application)
    val walletManager = PetWalletManager(application)
    val shopManager = com.example.pet.PetShopManager(application)

    val tokens: StateFlow<Int> = walletManager.tokens

    private val _lastEarnedTokens = MutableStateFlow<Int?>(null)
    val lastEarnedTokens: StateFlow<Int?> = _lastEarnedTokens.asStateFlow()

    private val _lastEarnedBreakdown = MutableStateFlow<EarnedRewardBreakdown?>(null)
    val lastEarnedBreakdown: StateFlow<EarnedRewardBreakdown?> = _lastEarnedBreakdown.asStateFlow()

    private val _selectedMinutes = MutableStateFlow(30)
    val selectedMinutes: StateFlow<Int> = _selectedMinutes.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _totalSessionSeconds = MutableStateFlow(30L * 60)
    val totalSessionSeconds: StateFlow<Long> = _totalSessionSeconds.asStateFlow()

    private val _remainingSeconds = MutableStateFlow(30L * 60)
    val remainingSeconds: StateFlow<Long> = _remainingSeconds.asStateFlow()

    private val _tiltAngle = MutableStateFlow(0f)
    val tiltAngle: StateFlow<Float> = _tiltAngle.asStateFlow()

    private val _isTilted = MutableStateFlow(false)
    val isTilted: StateFlow<Boolean> = _isTilted.asStateFlow()

    // Default to SYSTEM_ALARM as requested
    private val initialSoundId = prefs.getString("selected_sound", SoundEffectType.SYSTEM_ALARM.id)
        ?: SoundEffectType.SYSTEM_ALARM.id
    private val _selectedSound = MutableStateFlow(SoundEffectType.fromId(initialSoundId))
    val selectedSound: StateFlow<SoundEffectType> = _selectedSound.asStateFlow()

    // Theme Color (Defaults to SAGE, or randomizes on each app launch when random mode is enabled)
    private val initialLastTheme = AppThemeColor.fromId(
        prefs.getString(KEY_SELECTED_THEME_COLOR, AppThemeColor.SAGE.id)
    )
    private val _isRandomTheme = MutableStateFlow(prefs.getBoolean(KEY_THEME_IS_RANDOM, false))
    val isRandomTheme: StateFlow<Boolean> = _isRandomTheme.asStateFlow()

    private val _selectedThemeColor = MutableStateFlow(
        if (_isRandomTheme.value) {
            AppThemeColor.randomDifferentFrom(initialLastTheme).also { picked ->
                prefs.edit().putString(KEY_SELECTED_THEME_COLOR, picked.id).apply()
            }
        } else {
            initialLastTheme
        }
    )
    val selectedThemeColor: StateFlow<AppThemeColor> = _selectedThemeColor.asStateFlow()

    fun setSelectedThemeColor(theme: AppThemeColor) {
        _isRandomTheme.value = false
        _selectedThemeColor.value = theme
        prefs.edit()
            .putBoolean(KEY_THEME_IS_RANDOM, false)
            .putString(KEY_SELECTED_THEME_COLOR, theme.id)
            .apply()
    }

    fun selectRandomTheme() {
        _isRandomTheme.value = true
        val picked = AppThemeColor.randomDifferentFrom(_selectedThemeColor.value)
        _selectedThemeColor.value = picked
        prefs.edit()
            .putBoolean(KEY_THEME_IS_RANDOM, true)
            .putString(KEY_SELECTED_THEME_COLOR, picked.id)
            .apply()
    }

    fun randomizeThemeOnAppReturnIfEnabled() {
        if (_isRandomTheme.value && !_isRunning.value) {
            val picked = AppThemeColor.randomDifferentFrom(_selectedThemeColor.value)
            _selectedThemeColor.value = picked
            prefs.edit().putString(KEY_SELECTED_THEME_COLOR, picked.id).apply()
        }
    }

    // App Language (System default, Traditional Chinese, or English)
    private val _appLanguage = MutableStateFlow(
        AppLanguage.fromCode(prefs.getString(KEY_APP_LANGUAGE, null))
    )
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    fun setAppLanguage(language: AppLanguage) {
        _appLanguage.value = language
        prefs.edit().putString(KEY_APP_LANGUAGE, language.code).commit()
    }

    // Default Mute setting (saved in preferences, user-configurable in settings)
    private val _defaultMuted = MutableStateFlow(prefs.getBoolean(KEY_DEFAULT_MUTED, true))
    val defaultMuted: StateFlow<Boolean> = _defaultMuted.asStateFlow()

    fun setDefaultMuted(defaultMuted: Boolean) {
        _defaultMuted.value = defaultMuted
        prefs.edit().putBoolean(KEY_DEFAULT_MUTED, defaultMuted).commit()
        if (!_isRunning.value) {
            _isMuted.value = defaultMuted
        }
    }

    // Mute mode in countdown screen (Defaults to defaultMuted setting)
    private val _isMuted = MutableStateFlow(prefs.getBoolean(KEY_DEFAULT_MUTED, true))
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    // Default alarm sound volume percentage (5% - 100%, default 60%)
    private val _alarmVolumePercent = MutableStateFlow(
        TiltSoundPlayer.clampVolumePercent(
            prefs.getInt(KEY_ALARM_VOLUME_PERCENT, TiltSoundPlayer.DEFAULT_VOLUME_PERCENT)
        )
    )
    val alarmVolumePercent: StateFlow<Int> = _alarmVolumePercent.asStateFlow()

    fun setAlarmVolumePercent(percent: Int) {
        val clamped = TiltSoundPlayer.clampVolumePercent(percent)
        _alarmVolumePercent.value = clamped
        prefs.edit().putInt(KEY_ALARM_VOLUME_PERCENT, clamped).apply()
        soundPlayer.setVolumePercent(clamped)
    }

    // Custom user-picked audio file name
    private val _customAudioName = MutableStateFlow(
        if (soundPlayer.hasCustomAudioFile()) prefs.getString(KEY_CUSTOM_AUDIO_NAME, null) else null
    )
    val customAudioName: StateFlow<String?> = _customAudioName.asStateFlow()

    private val _customAudioErrorRes = MutableStateFlow<Int?>(null)
    val customAudioErrorRes: StateFlow<Int?> = _customAudioErrorRes.asStateFlow()

    fun clearCustomAudioError() {
        _customAudioErrorRes.value = null
    }

    fun importCustomAudio(uri: Uri) {
        _customAudioErrorRes.value = null
        viewModelScope.launch(Dispatchers.IO) {
            val result = soundPlayer.importCustomAudioFromUri(uri)
            withContext(Dispatchers.Main) {
                result.onSuccess { displayName ->
                    prefs.edit().putString(KEY_CUSTOM_AUDIO_NAME, displayName).apply()
                    _customAudioName.value = displayName
                    setSelectedSound(SoundEffectType.CUSTOM)
                    previewSound(SoundEffectType.CUSTOM)
                }.onFailure {
                    _customAudioErrorRes.value = com.example.R.string.error_custom_audio_invalid
                }
            }
        }
    }

    // Grace periods and disturbance tracking
    private var startupGraceUntil = 0L
    private var chargingGraceUntil = 0L
    private var disturbanceConfirmJob: Job? = null

    private val _isStartupGrace = MutableStateFlow(false)
    val isStartupGrace: StateFlow<Boolean> = _isStartupGrace.asStateFlow()

    private val _isPerfectFocus = MutableStateFlow(true)
    val isPerfectFocus: StateFlow<Boolean> = _isPerfectFocus.asStateFlow()

    private val powerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_POWER_CONNECTED,
                Intent.ACTION_POWER_DISCONNECTED -> {
                    chargingGraceUntil = System.currentTimeMillis() + CHARGING_GRACE_PERIOD_MS
                    disturbanceConfirmJob?.cancel()
                    disturbanceConfirmJob = null
                }
            }
        }
    }

    private var timerJob: Job? = null

    init {
        // Register power connect/disconnect receiver
        val powerFilter = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        application.registerReceiver(powerReceiver, powerFilter)

        soundPlayer.setVolumePercent(_alarmVolumePercent.value)

        sensorManager.onAngleChanged = { angle ->
            val tilted = angle > TILT_THRESHOLD_DEGREES
            if (tilted && _isRunning.value) {
                checkDisturbanceConditions()
            }
            if (_isTilted.value != tilted) {
                _isTilted.value = tilted
                if (_isRunning.value) {
                    if (tilted) {
                        checkDisturbanceConditions()
                        if (!_isMuted.value && System.currentTimeMillis() >= startupGraceUntil) {
                            soundPlayer.startAlert(_selectedSound.value, _alarmVolumePercent.value)
                        }
                    } else {
                        soundPlayer.stopAlert()
                        checkDisturbanceConditions()
                    }
                }
            }

            if (kotlin.math.abs(_tiltAngle.value - angle) >= 0.5f) {
                _tiltAngle.value = angle
                if (_isRunning.value) {
                    checkDisturbanceConditions()
                }
            }
        }

        // Restore active session if app was killed or cleared from recents
        restoreSessionIfActive()
    }

    private fun restoreSessionIfActive() {
        val wasActive = prefs.getBoolean(KEY_SESSION_ACTIVE, false)
        if (!wasActive) return

        val now = System.currentTimeMillis()
        if (wasSessionInterruptedByReboot(getApplication(), prefs, now)) {
            clearSessionPrefs(prefs, commit = true)
            val defaultMutedPref = prefs.getBoolean(KEY_DEFAULT_MUTED, _defaultMuted.value)
            _defaultMuted.value = defaultMutedPref
            _isMuted.value = defaultMutedPref
            return
        }

        val endTime = prefs.getLong(KEY_SESSION_END_TIME, 0L)
        val totalSecs = prefs.getLong(KEY_SESSION_TOTAL_SECONDS, 30L * 60)
        val wasDisturbed = prefs.getBoolean(KEY_SESSION_DISTURBED, false)

        val defaultMutedPref = prefs.getBoolean(KEY_DEFAULT_MUTED, _defaultMuted.value)
        _defaultMuted.value = defaultMutedPref

        if (now < endTime) {
            isSessionDisturbed = wasDisturbed
            _isPerfectFocus.value = !wasDisturbed

            _totalSessionSeconds.value = totalSecs
            val remaining = ((endTime - now + 999L) / 1000L).coerceAtLeast(1L)
            _remainingSeconds.value = remaining
            val wasMuted = prefs.getBoolean(KEY_SESSION_MUTED, defaultMutedPref)
            _isMuted.value = wasMuted
            _isRunning.value = true
            sensorManager.startListening()
            startCountdownTimer(endTime)
        } else {
            // Finished while app was closed (without a device reboot): run completion settlement
            val wasMuted = prefs.getBoolean(KEY_SESSION_MUTED, defaultMutedPref)
            clearSessionPrefs(prefs, commit = true)
            completeFocusSession(
                totalSecs = totalSecs,
                isDisturbed = wasDisturbed,
                playSound = !wasMuted
            )
            _isMuted.value = defaultMutedPref
        }
    }

    fun toggleMute() {
        val next = !_isMuted.value
        _isMuted.value = next
        if (_isRunning.value) {
            prefs.edit().putBoolean(KEY_SESSION_MUTED, next).commit()
        }
        if (next) {
            // Muted: immediately stop alert
            soundPlayer.stopAlert()
        } else if (_isRunning.value) {
            // Unmuted: resume alert if phone is tilted
            val isTiltedAlert = _isTilted.value && (System.currentTimeMillis() >= startupGraceUntil)
            if (isTiltedAlert) {
                soundPlayer.startAlert(_selectedSound.value, _alarmVolumePercent.value)
            }
        }
    }

    fun clearEarnedCelebration() {
        _lastEarnedTokens.value = null
        _lastEarnedBreakdown.value = null
    }

    fun setSelectedMinutes(minutes: Int) {
        if (!_isRunning.value) {
            val stepped = ((minutes / 5.0).roundToInt() * 5).coerceIn(5, 300)
            if (_selectedMinutes.value != stepped) {
                _selectedMinutes.value = stepped
                _totalSessionSeconds.value = stepped * 60L
                _remainingSeconds.value = stepped * 60L
            }
        }
    }

    fun setSelectedSound(sound: SoundEffectType) {
        _selectedSound.value = sound
        prefs.edit().putString("selected_sound", sound.id).apply()
        val isTiltedAlert = _isTilted.value && (System.currentTimeMillis() >= startupGraceUntil)
        if (_isRunning.value && !_isMuted.value && isTiltedAlert) {
            soundPlayer.stopAlert()
            soundPlayer.startAlert(sound, _alarmVolumePercent.value)
        }
    }

    fun previewSound(sound: SoundEffectType) {
        soundPlayer.previewSound(sound, _alarmVolumePercent.value)
    }

    fun stopPreview() {
        soundPlayer.stopPreview()
    }

    private var isSessionDisturbed = false

    fun setAppForegroundState(inForeground: Boolean) {
        if (inForeground && _isRunning.value) {
            checkDisturbanceConditions()
        }
    }

    fun notifyUserActivity() {
        if (_isRunning.value) {
            checkDisturbanceConditions()
        }
    }

    fun notifySessionDisturbed() {
        if (_isRunning.value) {
            checkDisturbanceConditions()
        }
    }

    fun isGracePeriodActive(): Boolean {
        val now = System.currentTimeMillis()
        if (now < startupGraceUntil) return true
        if (now < chargingGraceUntil) return true
        return false
    }

    /**
     * 完美專注失敗條件：必須【同時】滿足「拿起手機」且「使用手機」並持續 4 秒以上
     * 1. 拿起手機：角度 >= 15° (手持使用角度，排除平放、充電線或桌面微斜)
     * 2. 使用手機：螢幕開啟並處於互動中 (PowerManager.isInteractive == true)
     * 3. 排除條件：
     *    - 開始倒數前 15 秒準備緩衝期（使用者放下手機的時間）
     *    - 充電線插拔前後 20 秒緩衝期（防止充電喚醒螢幕判定失敗）
     *    - 必須持續滿足「手持拿起 + 螢幕亮起」達 4 秒，短暫晃動或短暫點亮螢幕不判定失敗
     */
    fun isCandidateDisturbance(): Boolean {
        if (!_isRunning.value) return false
        if (isGracePeriodActive()) return false

        val pm = getApplication<Application>().getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isScreenInteractive = pm?.isInteractive == true
        val isPickedUp = _tiltAngle.value >= PICKED_UP_THRESHOLD_DEGREES

        return isPickedUp && isScreenInteractive
    }

    fun checkDisturbanceConditions() {
        if (!_isRunning.value || isSessionDisturbed) return

        if (isCandidateDisturbance()) {
            if (disturbanceConfirmJob == null) {
                disturbanceConfirmJob = viewModelScope.launch {
                    delay(SUSTAINED_DISTURBANCE_MS)
                    if (_isRunning.value && isCandidateDisturbance()) {
                        isSessionDisturbed = true
                        _isPerfectFocus.value = false
                        prefs.edit().putBoolean(KEY_SESSION_DISTURBED, true).apply()
                    }
                    disturbanceConfirmJob = null
                }
            }
        } else {
            disturbanceConfirmJob?.cancel()
            disturbanceConfirmJob = null
        }
    }

    fun startSession() {
        if (_isRunning.value) return
        stopPreview()

        isSessionDisturbed = false
        _isPerfectFocus.value = true
        startupGraceUntil = System.currentTimeMillis() + STARTUP_GRACE_PERIOD_MS
        _isStartupGrace.value = true
        disturbanceConfirmJob?.cancel()
        disturbanceConfirmJob = null

        val now = System.currentTimeMillis()
        val totalSecs = _selectedMinutes.value * 60L
        val endTime = now + totalSecs * 1000L
        val bootCount = getCurrentBootCount(getApplication())

        val initialMuted = prefs.getBoolean(KEY_DEFAULT_MUTED, _defaultMuted.value)
        _defaultMuted.value = initialMuted
        // Persist session state so task kill (without reboot) cannot drop/reset it
        prefs.edit()
            .putBoolean(KEY_SESSION_ACTIVE, true)
            .putLong(KEY_SESSION_START_TIME, now)
            .putInt(KEY_SESSION_BOOT_COUNT, bootCount)
            .putLong(KEY_SESSION_END_TIME, endTime)
            .putLong(KEY_SESSION_TOTAL_SECONDS, totalSecs)
            .putBoolean(KEY_SESSION_MUTED, initialMuted)
            .putBoolean(KEY_SESSION_DISTURBED, false)
            .commit()

        _totalSessionSeconds.value = totalSecs
        _remainingSeconds.value = totalSecs
        _isMuted.value = initialMuted
        _isRunning.value = true

        sensorManager.startListening()

        if (_isTilted.value && !_isMuted.value && System.currentTimeMillis() >= startupGraceUntil) {
            soundPlayer.startAlert(_selectedSound.value, _alarmVolumePercent.value)
        }

        startCountdownTimer(endTime)
    }

    private fun startCountdownTimer(endTime: Long) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val now = System.currentTimeMillis()
                _isStartupGrace.value = (now < startupGraceUntil)
                checkDisturbanceConditions()
                val remaining = (endTime - now + 999L) / 1000L
                if (remaining <= 0) {
                    _remainingSeconds.value = 0
                    stopSession(finishedNormally = true)
                    break
                } else {
                    _remainingSeconds.value = remaining
                }
            }
        }
    }

    fun stopSession(finishedNormally: Boolean = false) {
        timerJob?.cancel()
        timerJob = null
        disturbanceConfirmJob?.cancel()
        disturbanceConfirmJob = null
        _isStartupGrace.value = false
        _isRunning.value = false
        soundPlayer.stopAlert()
        sensorManager.stopListening()

        val wasMutedThisSession = _isMuted.value

        // Clear persistence synchronously so stale per-session flags (including KEY_SESSION_MUTED) never leak
        clearSessionPrefs(prefs, commit = true)

        if (finishedNormally) {
            completeFocusSession(
                totalSecs = _totalSessionSeconds.value,
                isDisturbed = isSessionDisturbed,
                playSound = !wasMutedThisSession
            )
        }

        val defaultMutedPref = prefs.getBoolean(KEY_DEFAULT_MUTED, _defaultMuted.value)
        _defaultMuted.value = defaultMutedPref
        _isMuted.value = defaultMutedPref
        _remainingSeconds.value = _selectedMinutes.value * 60L
    }

    private fun completeFocusSession(
        totalSecs: Long,
        isDisturbed: Boolean,
        playSound: Boolean
    ) {
        // Record lock statistics
        statsManager.recordLockSession(totalSecs)

        // Reward tokens using saturation curve + perfect focus (+15% for >=15m)
        val totalMinutes = (totalSecs / 60).toInt()
        val breakdown = PetWalletManager.calculateRewardBreakdown(
            durationMinutes = totalMinutes,
            isPerfectFocus = !isDisturbed
        )

        walletManager.addTokens(breakdown.totalTokens)
        _lastEarnedTokens.value = breakdown.totalTokens
        _lastEarnedBreakdown.value = breakdown

        if (playSound) {
            soundPlayer.playCheckmarkSound(_alarmVolumePercent.value)
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            val app = getApplication<Application>()
            app.unregisterReceiver(powerReceiver)
        } catch (_: Exception) {}
        disturbanceConfirmJob?.cancel()
        disturbanceConfirmJob = null
        soundPlayer.releaseAll()
        sensorManager.stopListening()
    }

    companion object {
        const val TILT_THRESHOLD_DEGREES = 8.0f
        const val PICKED_UP_THRESHOLD_DEGREES = 15.0f
        const val STARTUP_GRACE_PERIOD_MS = 15_000L
        const val CHARGING_GRACE_PERIOD_MS = 20_000L
        const val SUSTAINED_DISTURBANCE_MS = 4_000L
        const val KEY_SESSION_ACTIVE = "session_active"
        const val KEY_SESSION_START_TIME = "session_start_time"
        const val KEY_SESSION_BOOT_COUNT = "session_boot_count"
        const val KEY_SESSION_END_TIME = "session_end_time"
        const val KEY_SESSION_TOTAL_SECONDS = "session_total_seconds"
        const val KEY_SESSION_MUTED = "session_muted"
        const val KEY_SESSION_DISTURBED = "session_disturbed"
        const val KEY_DEFAULT_MUTED = "setting_default_muted"
        const val KEY_APP_LANGUAGE = "setting_app_language"
        const val KEY_ALARM_VOLUME_PERCENT = "setting_alarm_volume_percent"
        const val KEY_CUSTOM_AUDIO_NAME = "setting_custom_audio_name"
        const val KEY_SELECTED_THEME_COLOR = "selected_theme_color"
        const val KEY_THEME_IS_RANDOM = "selected_theme_is_random"

        fun getCurrentBootCount(context: Context): Int {
            return try {
                Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)
            } catch (_: Exception) {
                -1
            }
        }

        fun clearSessionPrefs(
            prefs: android.content.SharedPreferences,
            commit: Boolean = false
        ) {
            val editor = prefs.edit()
                .putBoolean(KEY_SESSION_ACTIVE, false)
                .putBoolean(KEY_SESSION_DISTURBED, false)
                .remove(KEY_SESSION_START_TIME)
                .remove(KEY_SESSION_END_TIME)
                .remove(KEY_SESSION_TOTAL_SECONDS)
                .remove(KEY_SESSION_BOOT_COUNT)
                .remove(KEY_SESSION_MUTED)
            if (commit) {
                editor.commit()
            } else {
                editor.apply()
            }
        }

        fun wasSessionInterruptedByReboot(
            context: Context,
            prefs: android.content.SharedPreferences,
            now: Long = System.currentTimeMillis()
        ): Boolean {
            val savedBootCount = prefs.getInt(KEY_SESSION_BOOT_COUNT, -1)
            val currentBootCount = getCurrentBootCount(context)
            if (savedBootCount > 0 && currentBootCount > 0 && savedBootCount != currentBootCount) {
                return true
            }

            val savedStartTime = prefs.getLong(KEY_SESSION_START_TIME, 0L)
            if (savedStartTime > 0L) {
                val currentBootStartMs = now - SystemClock.elapsedRealtime()
                if (currentBootStartMs > savedStartTime + 5_000L) {
                    return true
                }
            }
            return false
        }
    }
}
