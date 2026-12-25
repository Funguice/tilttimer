package com.example.stats

import android.content.Context
import android.content.res.Resources
import com.example.R
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class LockSession(
    val timestamp: Long,
    val durationSeconds: Long
)

data class DayLockStat(
    val dayLabel: String,      // "週一", "週二", ... "週日"
    val dateLabel: String,     // "10/26"
    val minutes: Int,          // Total locked minutes
    val isToday: Boolean
)

data class WeekLockStat(
    val weekOffset: Int,       // 0 = This week, 1 = 1 week ago, 2 = 2 weeks ago, 3 = 3 weeks ago
    val title: String,         // "本週", "上週", "2週前", "3週前"
    val dateRange: String,     // "10/26 - 11/01"
    val days: List<DayLockStat>, // 7 items (Mon to Sun)
    val totalMinutes: Int,
    val maxDayMinutes: Int,
    val activeDaysCount: Int
)

class LockStatsManager(context: Context) {

    private val prefs = context.getSharedPreferences("lock_stats_prefs", Context.MODE_PRIVATE)
    private var cachedSessions: List<LockSession>? = null
    private var lastRawJson: String? = null

    @Synchronized
    fun recordLockSession(durationSeconds: Long, timestamp: Long = System.currentTimeMillis()) {
        if (durationSeconds <= 0) return
        val list = getSessions().toMutableList()
        list.add(LockSession(timestamp = timestamp, durationSeconds = durationSeconds))

        // Keep records for the most recent 4 weeks (28 days + buffer) for weekly bar chart
        val fourWeeksCutoff = System.currentTimeMillis() - (30L * 24L * 60L * 60L * 1000L)
        val filtered = list.filter { it.timestamp >= fourWeeksCutoff }

        val jsonArray = JSONArray()
        for (item in filtered) {
            val obj = JSONObject().apply {
                put("t", item.timestamp)
                put("d", item.durationSeconds)
            }
            jsonArray.put(obj)
        }
        val rawJson = jsonArray.toString()
        cachedSessions = filtered
        lastRawJson = rawJson
        prefs.edit().putString("sessions_json", rawJson).apply()
    }

    @Synchronized
    fun getSessions(): List<LockSession> {
        val raw = prefs.getString("sessions_json", null)
        if (raw == null) {
            cachedSessions = emptyList()
            lastRawJson = null
            return emptyList()
        }
        if (raw == lastRawJson && cachedSessions != null) {
            return cachedSessions!!
        }
        val result = mutableListOf<LockSession>()
        try {
            val jsonArray = JSONArray(raw)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                result.add(
                    LockSession(
                        timestamp = obj.getLong("t"),
                        durationSeconds = obj.getLong("d")
                    )
                )
            }
        } catch (_: Exception) {
            // Ignore parse errors
        }
        cachedSessions = result
        lastRawJson = raw
        return result
    }

    fun getDurationForPeriod(startEpochMs: Long, endEpochMs: Long): Long {
        return getSessions()
            .filter { it.timestamp in startEpochMs..endEpochMs }
            .sumOf { it.durationSeconds }
    }

    fun getWeekStats(
        weekOffset: Int,
        nowMillis: Long = System.currentTimeMillis(),
        resources: Resources? = null
    ): WeekLockStat {
        val clampedOffset = weekOffset.coerceIn(0, 3)
        val thisWeekMonday = getWeekStart(nowMillis)
        val targetMonday = thisWeekMonday - (clampedOffset * 7L * 24L * 60L * 60L * 1000L)

        val dayLabels = if (resources != null) {
            listOf(
                resources.getString(R.string.weekday_short_mon),
                resources.getString(R.string.weekday_short_tue),
                resources.getString(R.string.weekday_short_wed),
                resources.getString(R.string.weekday_short_thu),
                resources.getString(R.string.weekday_short_fri),
                resources.getString(R.string.weekday_short_sat),
                resources.getString(R.string.weekday_short_sun)
            )
        } else {
            listOf("週一", "週二", "週三", "週四", "週五", "週六", "週日")
        }
        val cal = Calendar.getInstance()
        val todayCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val todayDayOfYear = todayCal.get(Calendar.DAY_OF_YEAR)
        val todayYear = todayCal.get(Calendar.YEAR)

        val sessions = getSessions()
        val days = mutableListOf<DayLockStat>()
        val dateFormat = SimpleDateFormat("MM/dd", Locale.getDefault())

        for (i in 0..6) {
            val dayStart = targetMonday + (i * 24L * 60L * 60L * 1000L)
            val dayEnd = dayStart + (24L * 60L * 60L * 1000L) - 1L
            val seconds = sessions
                .filter { it.timestamp in dayStart..dayEnd }
                .sumOf { it.durationSeconds }
            val minutes = (seconds / 60L).toInt()

            cal.timeInMillis = dayStart
            val isToday = (cal.get(Calendar.DAY_OF_YEAR) == todayDayOfYear && cal.get(Calendar.YEAR) == todayYear)

            days.add(
                DayLockStat(
                    dayLabel = dayLabels[i],
                    dateLabel = dateFormat.format(cal.time),
                    minutes = minutes,
                    isToday = isToday
                )
            )
        }

        val sundayEndCal = Calendar.getInstance().apply { timeInMillis = targetMonday + (6L * 24L * 60L * 60L * 1000L) }
        val mondayCal = Calendar.getInstance().apply { timeInMillis = targetMonday }
        val dateRange = "${dateFormat.format(mondayCal.time)} - ${dateFormat.format(sundayEndCal.time)}"

        val title = if (resources != null) {
            when (clampedOffset) {
                0 -> resources.getString(R.string.stats_this_week)
                1 -> resources.getString(R.string.stats_last_week)
                else -> resources.getString(R.string.stats_weeks_ago, clampedOffset)
            }
        } else {
            when (clampedOffset) {
                0 -> "本週"
                1 -> "上週"
                else -> "${clampedOffset}週前"
            }
        }

        val totalMinutes = days.sumOf { it.minutes }
        val maxDayMinutes = days.maxOfOrNull { it.minutes } ?: 0
        val activeDaysCount = days.count { it.minutes > 0 }

        return WeekLockStat(
            weekOffset = clampedOffset,
            title = title,
            dateRange = dateRange,
            days = days,
            totalMinutes = totalMinutes,
            maxDayMinutes = maxDayMinutes,
            activeDaysCount = activeDaysCount
        )
    }

    companion object {
        fun getWeekStart(nowMillis: Long = System.currentTimeMillis()): Long {
            return Calendar.getInstance().apply {
                timeInMillis = nowMillis
                firstDayOfWeek = Calendar.MONDAY
                val day = get(Calendar.DAY_OF_WEEK)
                val diff = if (day == Calendar.SUNDAY) 6 else day - Calendar.MONDAY
                add(Calendar.DAY_OF_MONTH, -diff)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        fun formatMinutesToDisplay(totalMinutes: Int, resources: Resources? = null): String {
            if (totalMinutes <= 0) {
                return resources?.getString(R.string.duration_zero_min) ?: "0 分鐘"
            }
            val hours = totalMinutes / 60
            val mins = totalMinutes % 60
            return if (resources != null) {
                when {
                    hours > 0 && mins > 0 -> resources.getString(R.string.duration_hours_mins, hours, mins)
                    hours > 0 -> resources.getString(R.string.duration_hours, hours)
                    else -> resources.getString(R.string.duration_mins, mins)
                }
            } else {
                when {
                    hours > 0 && mins > 0 -> "$hours 小時 $mins 分鐘"
                    hours > 0 -> "$hours 小時"
                    else -> "$mins 分鐘"
                }
            }
        }
    }
}
