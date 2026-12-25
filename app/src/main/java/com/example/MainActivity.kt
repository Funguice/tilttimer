package com.example

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.TiltLockService
import com.example.ui.common.FastModalDialog
import com.example.ui.pet.BottomWalkingFox
import com.example.ui.pet.PetShopDialog
import com.example.ui.settings.AppSettingsDialog
import com.example.ui.stats.LockStatsDialog
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.timer.CurrentTimeDisplay
import com.example.ui.timer.RunningScreenContent
import com.example.ui.timer.StartScreenContent
import com.example.viewmodel.TiltTimerViewModel
import java.util.Calendar

class MainActivity : ComponentActivity() {

    private val viewModel: TiltTimerViewModel by viewModels()
    private var lastRelaunchTime = 0L
    private var hasStoppedSinceLaunch = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.shopManager.syncWidget()
        setContent {
            val selectedTheme by viewModel.selectedThemeColor.collectAsStateWithLifecycle()
            val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
            val baseContext = LocalContext.current
            val localizedContext = remember(appLanguage, baseContext) {
                appLanguage.createLocalizedContext(baseContext)
            }
            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedContext.resources.configuration,
                LocalActivityResultRegistryOwner provides this@MainActivity,
                LocalOnBackPressedDispatcherOwner provides this@MainActivity
            ) {
                MyApplicationTheme(selectedTheme = selectedTheme) {
                    TiltTimerApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.setAppForegroundState(true)
        viewModel.shopManager.syncWidget()
        if (viewModel.isRunning.value) {
            viewModel.notifySessionDisturbed()
            checkAndRelock(this)
        }
    }

    override fun onStart() {
        super.onStart()
        if (hasStoppedSinceLaunch) {
            hasStoppedSinceLaunch = false
            viewModel.randomizeThemeOnAppReturnIfEnabled()
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.shopManager.syncWidget()
        viewModel.setAppForegroundState(false)
        if (viewModel.isRunning.value) {
            viewModel.notifySessionDisturbed()
        }
    }

    override fun onStop() {
        super.onStop()
        hasStoppedSinceLaunch = true
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        if (viewModel.isRunning.value) {
            viewModel.notifyUserActivity()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (viewModel.isRunning.value && hasFocus) {
            checkAndRelock(this)
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (viewModel.isRunning.value) {
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
            if (pm?.isInteractive == true) {
                relaunchMainActivity()
            }
        }
    }

    private fun relaunchMainActivity() {
        val now = System.currentTimeMillis()
        if (now - lastRelaunchTime < 1000L) return
        lastRelaunchTime = now
        try {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
        } catch (_: Exception) {}
    }

    companion object {
        private var lastRelockAttemptTime = 0L

        fun checkAndRelock(activity: Activity) {
            val now = System.currentTimeMillis()
            // Throttle relock attempts to 1 second apart
            if (now - lastRelockAttemptTime < 1000L) return
            lastRelockAttemptTime = now
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val am = activity.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                    if (am?.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_NONE) {
                        activity.startLockTask()
                    }
                } else {
                    activity.startLockTask()
                }
            } catch (_: Exception) {}
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiltTimerApp(viewModel: TiltTimerViewModel) {
    val isRunning by viewModel.isRunning.collectAsStateWithLifecycle()
    val selectedMinutes by viewModel.selectedMinutes.collectAsStateWithLifecycle()
    val totalSessionSeconds by viewModel.totalSessionSeconds.collectAsStateWithLifecycle()
    val remainingSeconds by viewModel.remainingSeconds.collectAsStateWithLifecycle()
    val isTilted by viewModel.isTilted.collectAsStateWithLifecycle()
    val selectedSound by viewModel.selectedSound.collectAsStateWithLifecycle()
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()
    val defaultMuted by viewModel.defaultMuted.collectAsStateWithLifecycle()
    val alarmVolumePercent by viewModel.alarmVolumePercent.collectAsStateWithLifecycle()
    val customAudioName by viewModel.customAudioName.collectAsStateWithLifecycle()
    val customAudioErrorRes by viewModel.customAudioErrorRes.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val tokens by viewModel.tokens.collectAsStateWithLifecycle()
    val lastEarnedTokens by viewModel.lastEarnedTokens.collectAsStateWithLifecycle()
    val lastEarnedBreakdown by viewModel.lastEarnedBreakdown.collectAsStateWithLifecycle()

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showStatsDialog by remember { mutableStateOf(false) }
    var showShopDialog by remember { mutableStateOf(false) }
    var showOverlayPermissionDialog by remember { mutableStateOf(false) }
    val currentTheme by viewModel.selectedThemeColor.collectAsStateWithLifecycle()
    val isRandomTheme by viewModel.isRandomTheme.collectAsStateWithLifecycle()
    val equippedAccessory by viewModel.shopManager.equippedAccessory.collectAsStateWithLifecycle()
    val equippedHeadwear by viewModel.shopManager.equippedHeadwear.collectAsStateWithLifecycle()
    val equippedPose by viewModel.shopManager.equippedPose.collectAsStateWithLifecycle()
    val equippedFur by viewModel.shopManager.equippedFur.collectAsStateWithLifecycle()
    val equippedLegendary by viewModel.shopManager.equippedLegendary.collectAsStateWithLifecycle()
    val equippedPet by viewModel.shopManager.equippedPet.collectAsStateWithLifecycle()
    val equippedPets by viewModel.shopManager.equippedPets.collectAsStateWithLifecycle()
    val equippedClickEffect by viewModel.shopManager.equippedClickEffect.collectAsStateWithLifecycle()
    val isStartupGrace by viewModel.isStartupGrace.collectAsStateWithLifecycle()
    val isPerfectFocus by viewModel.isPerfectFocus.collectAsStateWithLifecycle()
    val currentView = LocalView.current
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    // Screen-pinning & immediate re-pin loop + background Foreground Guard Service
    LaunchedEffect(isRunning) {
        if (isRunning) {
            showSettingsDialog = false
            showStatsDialog = false
            showShopDialog = false
            showOverlayPermissionDialog = false
            try {
                activity?.let { MainActivity.checkAndRelock(it) }
            } catch (_: Exception) {}
            try {
                val serviceIntent = Intent(context, TiltLockService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            } catch (_: Exception) {}
        } else {
            try {
                activity?.stopLockTask()
            } catch (_: Exception) {}
            try {
                val stopServiceIntent = Intent(context, TiltLockService::class.java).apply {
                    action = TiltLockService.ACTION_STOP
                }
                context.startService(stopServiceIntent)
            } catch (_: Exception) {}
        }
    }

    // Keep screen awake while countdown is running
    DisposableEffect(isRunning) {
        currentView.keepScreenOn = isRunning
        onDispose {
            currentView.keepScreenOn = false
        }
    }

    // Strictly disable back button during session - cannot cancel or exit
    BackHandler(enabled = isRunning) {
        // No-op: Back press is completely blocked during countdown
    }

    // Ensure normal window brightness (no dimming)
    LaunchedEffect(Unit) {
        activity?.let {
            val lp = it.window.attributes
            lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            it.window.attributes = lp
        }
    }

    val rootBackgroundModifier = if (currentTheme.isGradient) {
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .background(currentTheme.createBrush(alpha = 0.11f))
    } else {
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    }

    BoxWithConstraints(
        modifier = rootBackgroundModifier
    ) {
        val isLandscapeCompact = (maxWidth > maxHeight) && (maxHeight < 500.dp)
        val foxBarHeight = when {
            !isLandscapeCompact -> 96.dp
            maxHeight < 290.dp -> 68.dp
            else -> 86.dp
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(
                                WindowInsetsSides.Horizontal + WindowInsetsSides.Top
                            )
                        )
                        .padding(
                            horizontal = 8.dp,
                            vertical = if (isLandscapeCompact) 0.dp else 4.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.widthIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isRunning) {
                            IconButton(
                                onClick = {
                                    Toast.makeText(
                                        context,
                                        R.string.support_not_available,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("support_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalCafe,
                                    contentDescription = "Support TiltTimer",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.size(48.dp))
                        }
                    }

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CurrentTimeDisplay()
                    }

                    Row(
                        modifier = Modifier.widthIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (!isRunning) {
                            IconButton(
                                onClick = { showShopDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("shop_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Storefront,
                                    contentDescription = stringResource(R.string.cd_shop),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { showSettingsDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = stringResource(R.string.cd_settings),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.size(48.dp))
                        }
                    }
                }
            },
            bottomBar = {
                BottomWalkingFox(
                    equippedHeadwear = equippedHeadwear,
                    equippedAccessory = equippedAccessory,
                    equippedPose = equippedPose,
                    equippedFur = equippedFur,
                    equippedLegendary = equippedLegendary,
                    equippedPet = equippedPet,
                    equippedPets = equippedPets,
                    equippedClickEffect = equippedClickEffect ?: "click_heart",
                    barHeight = foxBarHeight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(
                                WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                            )
                        )
                        .padding(bottom = if (isLandscapeCompact) 2.dp else 6.dp)
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(
                        horizontal = 24.dp,
                        vertical = if (isLandscapeCompact) 8.dp else 24.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = if (isLandscapeCompact) 760.dp else 480.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (!isRunning) {
                        StartScreenContent(
                            selectedMinutes = selectedMinutes,
                            onMinutesChange = { viewModel.setSelectedMinutes(it) },
                            isLandscapeCompact = isLandscapeCompact,
                            onStart = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
                                    showOverlayPermissionDialog = true
                                } else {
                                    viewModel.startSession()
                                }
                            }
                        )
                    } else {
                        RunningScreenContent(
                            remainingSeconds = remainingSeconds,
                            totalSessionSeconds = totalSessionSeconds,
                            isTilted = isTilted,
                            isMuted = isMuted,
                            isStartupGrace = isStartupGrace,
                            isPerfectFocus = isPerfectFocus,
                            isLandscapeCompact = isLandscapeCompact,
                            onToggleMute = {
                                viewModel.toggleMute()
                            }
                        )
                    }
                }
            }
        }

        // Fast zero-latency in-window dialogs
        AnimatedVisibility(
            visible = showSettingsDialog,
            enter = fadeIn(tween(130)) + scaleIn(initialScale = 0.94f, animationSpec = tween(130)),
            exit = fadeOut(tween(90)) + scaleOut(targetScale = 0.96f, animationSpec = tween(90))
        ) {
            AppSettingsDialog(
                currentSound = selectedSound,
                onSoundSelected = { sound ->
                    viewModel.setSelectedSound(sound)
                    viewModel.previewSound(sound)
                },
                onPreviewSound = { sound ->
                    viewModel.previewSound(sound)
                },
                alarmVolumePercent = alarmVolumePercent,
                onAlarmVolumeChange = { percent ->
                    viewModel.setAlarmVolumePercent(percent)
                },
                customAudioName = customAudioName,
                customAudioError = customAudioErrorRes?.let { stringResource(it) },
                onCustomAudioSelected = { uri ->
                    viewModel.importCustomAudio(uri)
                },
                currentTheme = currentTheme,
                isRandomTheme = isRandomTheme,
                onThemeSelected = { theme ->
                    viewModel.setSelectedThemeColor(theme)
                },
                onRandomThemeSelected = {
                    viewModel.selectRandomTheme()
                },
                defaultMuted = defaultMuted,
                onDefaultMutedChange = { viewModel.setDefaultMuted(it) },
                currentLanguage = appLanguage,
                onLanguageSelected = { viewModel.setAppLanguage(it) },
                onDismiss = {
                    viewModel.stopPreview()
                    viewModel.clearCustomAudioError()
                    showSettingsDialog = false
                }
            )
        }

        AnimatedVisibility(
            visible = showStatsDialog,
            enter = fadeIn(tween(130)) + scaleIn(initialScale = 0.94f, animationSpec = tween(130)),
            exit = fadeOut(tween(90)) + scaleOut(targetScale = 0.96f, animationSpec = tween(90))
        ) {
            LockStatsDialog(
                statsManager = viewModel.statsManager,
                onDismiss = { showStatsDialog = false }
            )
        }

        AnimatedVisibility(
            visible = showShopDialog,
            enter = fadeIn(tween(130)) + scaleIn(initialScale = 0.94f, animationSpec = tween(130)),
            exit = fadeOut(tween(90)) + scaleOut(targetScale = 0.96f, animationSpec = tween(90))
        ) {
            PetShopDialog(
                shopManager = viewModel.shopManager,
                walletManager = viewModel.walletManager,
                onDismiss = { showShopDialog = false }
            )
        }

        if (showOverlayPermissionDialog) {
            FastModalDialog(
                onDismissRequest = {
                    showOverlayPermissionDialog = false
                    viewModel.startSession()
                },
                title = {
                    Text(
                        text = stringResource(R.string.overlay_dialog_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.overlay_dialog_body),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = {
                                showOverlayPermissionDialog = false
                                viewModel.startSession()
                            }
                        ) {
                            Text(stringResource(R.string.overlay_dialog_skip))
                        }
                        Button(
                            onClick = {
                                showOverlayPermissionDialog = false
                                try {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                        val intent = Intent(
                                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                            Uri.parse("package:${context.packageName}")
                                        )
                                        context.startActivity(intent)
                                    }
                                } catch (_: Exception) {
                                    try {
                                        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
                                        context.startActivity(intent)
                                    } catch (_: Exception) {}
                                }
                            },
                            modifier = Modifier.testTag("grant_overlay_permission_button")
                        ) {
                            Text(stringResource(R.string.overlay_dialog_open))
                        }
                    }
                }
            )
        }


        if (lastEarnedTokens != null) {
            FastModalDialog(
                onDismissRequest = { viewModel.clearEarnedCelebration() },
                title = {
                    Text(
                        text = stringResource(R.string.focus_done_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.focus_done_earned, lastEarnedTokens ?: 0),
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        lastEarnedBreakdown?.let { b ->
                            Text(
                                text = stringResource(R.string.focus_done_base, b.baseTokens),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (b.perfectEligible) {
                                Text(
                                    text = if (b.isPerfectFocus) {
                                        stringResource(R.string.focus_done_perfect_yes, b.perfectBonusTokens)
                                    } else {
                                        stringResource(R.string.focus_done_perfect_no)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (b.isPerfectFocus) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { viewModel.clearEarnedCelebration() },
                        modifier = Modifier.testTag("collect_tokens_button")
                    ) {
                        Text(stringResource(R.string.action_ok))
                    }
                }
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun formatCurrentTimeWithDay(timeMillis: Long, resources: Resources? = null): String {
    val calendar = Calendar.getInstance().apply { timeInMillis = timeMillis }
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val minute = "%02d".format(calendar.get(Calendar.MINUTE))
    val dayOfWeek = if (resources != null) {
        when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> resources.getString(R.string.weekday_sunday)
            Calendar.MONDAY -> resources.getString(R.string.weekday_monday)
            Calendar.TUESDAY -> resources.getString(R.string.weekday_tuesday)
            Calendar.WEDNESDAY -> resources.getString(R.string.weekday_wednesday)
            Calendar.THURSDAY -> resources.getString(R.string.weekday_thursday)
            Calendar.FRIDAY -> resources.getString(R.string.weekday_friday)
            Calendar.SATURDAY -> resources.getString(R.string.weekday_saturday)
            else -> ""
        }
    } else {
        when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "星期日"
            Calendar.MONDAY -> "星期一"
            Calendar.TUESDAY -> "星期二"
            Calendar.WEDNESDAY -> "星期三"
            Calendar.THURSDAY -> "星期四"
            Calendar.FRIDAY -> "星期五"
            Calendar.SATURDAY -> "星期六"
            else -> ""
        }
    }
    return "$hour:$minute ($dayOfWeek)"
}
