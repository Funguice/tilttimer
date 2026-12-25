package com.example.ui.timer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import android.content.res.Resources
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.formatCurrentTimeWithDay
import com.example.ui.theme.LocalAppThemeColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

@Composable
fun StartScreenContent(
    selectedMinutes: Int,
    onMinutesChange: (Int) -> Unit,
    isLandscapeCompact: Boolean = false,
    onStart: () -> Unit
) {
    val themeColor = MaterialTheme.colorScheme.primary
    val themeOnColor = MaterialTheme.colorScheme.onPrimary
    val currentTheme = LocalAppThemeColor.current
    val resources = LocalContext.current.resources

    if (isLandscapeCompact) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            Column(
                modifier = Modifier.weight(1.35f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = formatDurationDisplay(selectedMinutes, resources),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 32.sp
                    ),
                    maxLines = 1,
                    softWrap = false,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("duration_display")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Slider(
                    value = selectedMinutes.toFloat(),
                    onValueChange = {
                        val stepped = ((it / 5f).roundToInt() * 5).coerceIn(5, 300)
                        onMinutesChange(stepped)
                    },
                    valueRange = 5f..300f,
                    steps = 58,
                    colors = SliderDefaults.colors(
                        thumbColor = themeColor,
                        activeTrackColor = themeColor,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("duration_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.duration_min_short),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.duration_max_short),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier.weight(0.65f),
                contentAlignment = Alignment.Center
            ) {
                StartSessionActionButton(
                    currentTheme = currentTheme,
                    themeColor = themeColor,
                    themeOnColor = themeOnColor,
                    onStart = onStart
                )
            }
        }
        return
    }

    Text(
        text = formatDurationDisplay(selectedMinutes, resources),
        style = MaterialTheme.typography.displayMedium.copy(
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            fontSize = 36.sp
        ),
        maxLines = 1,
        softWrap = false,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.testTag("duration_display")
    )

    Spacer(modifier = Modifier.height(28.dp))

    // 5 minutes to 300 minutes (5 hours), 58 steps = every 5 minutes
    Slider(
        value = selectedMinutes.toFloat(),
        onValueChange = {
            val stepped = ((it / 5f).roundToInt() * 5).coerceIn(5, 300)
            onMinutesChange(stepped)
        },
        valueRange = 5f..300f,
        steps = 58,
        colors = SliderDefaults.colors(
            thumbColor = themeColor,
            activeTrackColor = themeColor,
            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("duration_slider")
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(R.string.duration_min_short),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.duration_max_short),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Spacer(modifier = Modifier.height(36.dp))

    StartSessionActionButton(
        currentTheme = currentTheme,
        themeColor = themeColor,
        themeOnColor = themeOnColor,
        onStart = onStart
    )
}

@Composable
private fun StartSessionActionButton(
    currentTheme: com.example.ui.theme.AppThemeColor,
    themeColor: Color,
    themeOnColor: Color,
    onStart: () -> Unit
) {
    val buttonModifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
        .testTag("start_button")

    if (currentTheme.isGradient) {
        Button(
            onClick = onStart,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = themeOnColor
            ),
            contentPadding = PaddingValues(0.dp),
            modifier = buttonModifier,
            shape = RoundedCornerShape(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = currentTheme.createBrush(),
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.action_start),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    } else {
        Button(
            onClick = onStart,
            colors = ButtonDefaults.buttonColors(
                containerColor = themeColor,
                contentColor = themeOnColor
            ),
            modifier = buttonModifier,
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = stringResource(R.string.action_start),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
fun RunningScreenContent(
    remainingSeconds: Long,
    totalSessionSeconds: Long,
    isTilted: Boolean,
    isMuted: Boolean,
    isStartupGrace: Boolean,
    isPerfectFocus: Boolean,
    isLandscapeCompact: Boolean = false,
    onToggleMute: () -> Unit
) {
    val progress = if (totalSessionSeconds > 0) {
        (remainingSeconds.toFloat() / totalSessionSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val currentTheme = LocalAppThemeColor.current
    val normalColor = MaterialTheme.colorScheme.primary
    val warningColor = Color(0xFFEF4444)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    val showTiltWarning = isTilted && !isStartupGrace
    val activeColor = if (showTiltWarning) warningColor else normalColor

    if (isLandscapeCompact) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val ringSize = if (constraints.hasBoundedHeight) {
                minOf(204.dp, maxHeight.coerceAtLeast(148.dp))
            } else {
                184.dp
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally)
            ) {
                TimerRingDisplay(
                    ringSize = ringSize,
                    strokeWidthDp = 10f,
                    timerFontSizeSp = if (ringSize < 170.dp) 28 else 32,
                    statusFontSizeSp = 13,
                    progress = progress,
                    currentTheme = currentTheme,
                    activeColor = activeColor,
                    trackColor = trackColor,
                    showTiltWarning = showTiltWarning,
                    isPerfectFocus = isPerfectFocus,
                    remainingSeconds = remainingSeconds,
                    isStartupGrace = isStartupGrace,
                    isTilted = isTilted,
                    warningColor = warningColor
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    MuteToggleButton(isMuted = isMuted, onToggleMute = onToggleMute)
                }
            }
        }
        return
    }

    TimerRingDisplay(
        ringSize = 260.dp,
        strokeWidthDp = 12f,
        timerFontSizeSp = 40,
        statusFontSizeSp = 16,
        progress = progress,
        currentTheme = currentTheme,
        activeColor = activeColor,
        trackColor = trackColor,
        showTiltWarning = showTiltWarning,
        isPerfectFocus = isPerfectFocus,
        remainingSeconds = remainingSeconds,
        isStartupGrace = isStartupGrace,
        isTilted = isTilted,
        warningColor = warningColor
    )

    Spacer(modifier = Modifier.height(24.dp))

    MuteToggleButton(isMuted = isMuted, onToggleMute = onToggleMute)
}

@Composable
private fun TimerRingDisplay(
    ringSize: androidx.compose.ui.unit.Dp,
    strokeWidthDp: Float,
    timerFontSizeSp: Int,
    statusFontSizeSp: Int,
    progress: Float,
    currentTheme: com.example.ui.theme.AppThemeColor,
    activeColor: Color,
    trackColor: Color,
    showTiltWarning: Boolean,
    isPerfectFocus: Boolean,
    remainingSeconds: Long,
    isStartupGrace: Boolean,
    isTilted: Boolean,
    warningColor: Color
) {
    Box(
        modifier = Modifier
            .size(ringSize)
            .testTag("visual_timer_container"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = strokeWidthDp.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            if (progress > 0.001f) {
                val gradientEnd = currentTheme.gradientEndColor
                if (!showTiltWarning && gradientEnd != null) {
                    drawArc(
                        brush = Brush.linearGradient(
                            colors = listOf(currentTheme.primaryColor, gradientEnd)
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                } else {
                    drawArc(
                        color = activeColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                if (isPerfectFocus) {
                    val haloSecondColor = currentTheme.gradientEndColor ?: MaterialTheme.colorScheme.primary
                    Box(
                        modifier = Modifier
                            .size(
                                width = ringSize * 0.68f,
                                height = ringSize * 0.24f
                            )
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                        haloSecondColor.copy(alpha = 0.08f),
                                        Color.Transparent
                                    )
                                ),
                                shape = RoundedCornerShape(32.dp)
                            )
                    )
                }

                Text(
                    text = formatRemainingTime(remainingSeconds),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = timerFontSizeSp.sp,
                        shadow = if (isPerfectFocus) {
                            Shadow(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                offset = Offset.Zero,
                                blurRadius = 14f
                            )
                        } else Shadow.None
                    ),
                    maxLines = 1,
                    softWrap = false,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("timer_display")
                )
            }

            Spacer(modifier = Modifier.height(if (ringSize < 220.dp) 6.dp else 10.dp))

            if (isStartupGrace) {
                Text(
                    text = stringResource(R.string.tilt_grace_text),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = statusFontSizeSp.sp
                    ),
                    maxLines = 1,
                    softWrap = false,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("tilt_grace_text")
                )
            } else if (isTilted) {
                Text(
                    text = stringResource(R.string.tilt_warning_text),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = (statusFontSizeSp + 4).sp
                    ),
                    maxLines = 1,
                    softWrap = false,
                    color = warningColor,
                    modifier = Modifier.testTag("tilt_warning_text")
                )
            } else {
                Spacer(modifier = Modifier.height(if (ringSize < 220.dp) 18.dp else 24.dp))
            }
        }
    }
}

@Composable
private fun MuteToggleButton(
    isMuted: Boolean,
    onToggleMute: () -> Unit
) {
    OutlinedButton(
        onClick = onToggleMute,
        modifier = Modifier.testTag("mute_toggle_button"),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isMuted) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f) else Color.Transparent
        )
    ) {
        Icon(
            imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
            contentDescription = stringResource(if (isMuted) R.string.cd_muted else R.string.cd_sound_on),
            tint = if (isMuted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(if (isMuted) R.string.mute_label_muted else R.string.mute_label_tap),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = if (isMuted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun CurrentTimeDisplay() {
    val resources = LocalContext.current.resources
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(1000L)
            currentTimeMillis = System.currentTimeMillis()
        }
    }
    Text(
        text = formatCurrentTimeWithDay(currentTimeMillis, resources),
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            fontSize = 16.sp
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.testTag("current_time_display")
    )
}

fun formatDurationDisplay(minutes: Int, resources: Resources? = null): String {
    val h = minutes / 60
    val m = minutes % 60
    return if (resources != null) {
        when {
            h > 0 && m > 0 -> resources.getString(R.string.duration_hours_mins, h, m)
            h > 0 -> resources.getString(R.string.duration_hours, h)
            else -> resources.getString(R.string.duration_mins, minutes)
        }
    } else {
        when {
            h > 0 && m > 0 -> "$h 小時 $m 分鐘"
            h > 0 -> "$h 小時"
            else -> "$minutes 分鐘"
        }
    }
}

fun formatRemainingTime(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%02d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
