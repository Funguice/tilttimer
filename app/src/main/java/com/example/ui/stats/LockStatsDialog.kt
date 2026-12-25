package com.example.ui.stats

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import android.content.res.Resources
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.stats.DayLockStat
import com.example.stats.LockStatsManager
import com.example.stats.WeekLockStat
import com.example.ui.common.FastModalDialog
import com.example.ui.theme.LocalAppThemeColor

@Composable
fun LockStatsDialog(
    statsManager: LockStatsManager,
    onDismiss: () -> Unit
) {
    val resources = LocalContext.current.resources
    var selectedWeekOffset by remember { mutableIntStateOf(0) }
    val now = remember { System.currentTimeMillis() }
    val weekStat = remember(selectedWeekOffset, now, resources.configuration.locales) {
        statsManager.getWeekStats(selectedWeekOffset, now, resources)
    }

    val orderedDays = weekStat.days

    var selectedDayIndex by remember(orderedDays) {
        val todayIdx = orderedDays.indexOfFirst { it.isToday }
        val initialIdx = if (todayIdx >= 0) {
            todayIdx
        } else {
            val maxIdx = orderedDays.indexOfFirst { it.minutes == weekStat.maxDayMinutes }
            if (maxIdx >= 0 && weekStat.maxDayMinutes > 0) maxIdx else 0
        }
        mutableIntStateOf(initialIdx)
    }

    val scaleMaxMinutes = remember(weekStat.maxDayMinutes) {
        computeChartScaleMinutes(weekStat.maxDayMinutes)
    }

    val inspectedDay = orderedDays.getOrNull(selectedDayIndex) ?: orderedDays.firstOrNull()
    val totalMins = inspectedDay?.minutes ?: 0
    val durationText = LockStatsManager.formatMinutesToDisplay(totalMins, resources)
    val dayDateSuffix = inspectedDay?.dateLabel?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
    val subtitleText = when {
        selectedWeekOffset == 0 && (inspectedDay?.isToday == true) -> "${stringResource(R.string.stats_today)}$dayDateSuffix"
        else -> "${inspectedDay?.dayLabel ?: ""}$dayDateSuffix"
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscapeCompact = (maxWidth > maxHeight) && (maxHeight < 500.dp)

        if (isLandscapeCompact) {
            FastModalDialog(
                onDismissRequest = onDismiss,
                title = null,
                text = {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val contentHeight = if (constraints.hasBoundedHeight) {
                            maxHeight.coerceAtLeast(200.dp)
                        } else {
                            270.dp
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(contentHeight)
                        ) {
                            // Top navigation + close bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    TextButton(
                                        onClick = { selectedWeekOffset++ },
                                        enabled = selectedWeekOffset < 3,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(stringResource(R.string.stats_prev_week), style = MaterialTheme.typography.labelMedium)
                                    }
                                    Text(
                                        text = "${weekStat.title} (${weekStat.dateRange})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    TextButton(
                                        onClick = { selectedWeekOffset-- },
                                        enabled = selectedWeekOffset > 0,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(stringResource(R.string.stats_next_week), style = MaterialTheme.typography.labelMedium)
                                    }
                                }

                                TextButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("stats_confirm_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_close),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Two-pane summary + full-height chart
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier
                                        .width(184.dp)
                                        .fillMaxHeight()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = subtitleText,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = durationText,
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = stringResource(
                                                    R.string.stats_week_total,
                                                    LockStatsManager.formatMinutesToDisplay(weekStat.totalMinutes, resources)
                                                ),
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = if (weekStat.activeDaysCount > 0) {
                                                    stringResource(R.string.stats_active_days, weekStat.activeDaysCount)
                                                } else {
                                                    stringResource(R.string.stats_tap_bar_hint)
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                WeeklyBarChart(
                                    days = orderedDays,
                                    selectedDayIndex = selectedDayIndex,
                                    scaleMaxMinutes = scaleMaxMinutes,
                                    onSelectDay = { selectedDayIndex = it },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(top = 6.dp, bottom = 2.dp)
                                )
                            }
                        }
                    }
                },
                confirmButton = null
            )
        } else {
            FastModalDialog(
                onDismissRequest = onDismiss,
                title = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = durationText,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                letterSpacing = (-0.5).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        WeeklySummaryPill(weekStat = weekStat)
                    }
                },
                text = {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                    ) {
                        val chartBlockHeight = if (constraints.hasBoundedHeight) {
                            maxHeight.coerceIn(136.dp, 210.dp)
                        } else {
                            200.dp
                        }
                        WeeklyBarChart(
                            days = orderedDays,
                            selectedDayIndex = selectedDayIndex,
                            scaleMaxMinutes = scaleMaxMinutes,
                            onSelectDay = { selectedDayIndex = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(chartBlockHeight)
                        )
                    }
                },
                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectedWeekOffset < 3) {
                            TextButton(onClick = { selectedWeekOffset++ }) {
                                Text(
                                    text = stringResource(R.string.stats_prev_week),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(56.dp))
                        }

                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("stats_confirm_button")
                        ) {
                            Text(
                                text = stringResource(R.string.action_close),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        if (selectedWeekOffset > 0) {
                            TextButton(onClick = { selectedWeekOffset-- }) {
                                Text(
                                    text = stringResource(R.string.stats_next_week),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(56.dp))
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun WeeklySummaryPill(weekStat: WeekLockStat) {
    val resources = LocalContext.current.resources
    val summary = if (weekStat.totalMinutes > 0) {
        stringResource(
            R.string.stats_summary_total,
            weekStat.title,
            weekStat.dateRange,
            LockStatsManager.formatMinutesToDisplay(weekStat.totalMinutes, resources)
        )
    } else {
        stringResource(R.string.stats_summary_empty, weekStat.title, weekStat.dateRange)
    }
    Box(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = summary,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WeeklyBarChart(
    days: List<DayLockStat>,
    selectedDayIndex: Int,
    scaleMaxMinutes: Int,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTheme = LocalAppThemeColor.current
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val baseLineColor = MaterialTheme.colorScheme.outlineVariant
    val slotColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val unselectedBarColor = primaryColor.copy(alpha = 0.34f)

    val resources = LocalContext.current.resources
    val topLabel = formatAxisMinutesLabel(scaleMaxMinutes, resources)
    val midLabel = formatAxisMinutesLabel(scaleMaxMinutes / 2, resources)
    val bottomLabel = "0"

    Column(modifier = modifier) {
        // Plot area + Y-axis labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                // Exact 0%, 50%, 100% gridlines matching bar height bounds
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, size.height / 2f),
                        end = Offset(size.width, size.height / 2f),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = baseLineColor,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    days.forEachIndexed { index, dayStat ->
                        val isSelected = (selectedDayIndex == index)
                        val heightRatio = if (scaleMaxMinutes > 0 && dayStat.minutes > 0) {
                            (dayStat.minutes.toFloat() / scaleMaxMinutes.toFloat()).coerceIn(0.05f, 1f)
                        } else 0f

                        val animatedRatio by animateFloatAsState(
                            targetValue = heightRatio,
                            animationSpec = tween(durationMillis = 240),
                            label = "barHeight"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSelectDay(index) },
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            // Subtle column track slot
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.58f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(if (isSelected) primaryColor.copy(alpha = 0.08f) else slotColor)
                            )

                            if (animatedRatio > 0f) {
                                val barBrush = if (isSelected && currentTheme.isGradient) {
                                    currentTheme.createBrush()
                                } else {
                                    SolidColor(if (isSelected) primaryColor else unselectedBarColor)
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.58f)
                                        .fillMaxHeight(animatedRatio)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(brush = barBrush)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(
                modifier = Modifier
                    .width(44.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = topLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = labelColor,
                    maxLines = 1
                )
                Text(
                    text = midLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = labelColor,
                    maxLines = 1
                )
                Text(
                    text = bottomLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = labelColor,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // X-axis day labels row aligned with bars
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f)) {
                days.forEachIndexed { index, dayStat ->
                    val isSelected = (selectedDayIndex == index)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectDay(index) }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isSelected) primaryColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                                )
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayStat.dayLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) primaryColor else labelColor,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                        if (dayStat.isToday) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(primaryColor, CircleShape)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(50.dp))
        }
    }
}

internal fun computeChartScaleMinutes(maxDayMinutes: Int): Int {
    val candidates = intArrayOf(60, 120, 240, 360, 600, 960, 1440)
    return candidates.firstOrNull { maxDayMinutes <= it } ?: 1440
}

internal fun formatAxisMinutesLabel(minutes: Int, resources: Resources? = null): String {
    return if (resources != null) {
        when {
            minutes <= 0 -> "0"
            minutes < 60 -> resources.getString(R.string.axis_mins, minutes)
            minutes % 60 == 0 -> resources.getString(R.string.axis_hours, minutes / 60)
            else -> resources.getString(R.string.axis_hours_mins, minutes / 60, minutes % 60)
        }
    } else {
        when {
            minutes <= 0 -> "0"
            minutes < 60 -> "${minutes}分"
            minutes % 60 == 0 -> "${minutes / 60}小時"
            else -> "${minutes / 60}h${minutes % 60}m"
        }
    }
}
