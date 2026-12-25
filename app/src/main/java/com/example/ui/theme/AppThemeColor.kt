package com.example.ui.theme

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.R

enum class AppThemeColor(
    val id: String,
    @StringRes val titleRes: Int,
    val primaryColor: Color,
    val onPrimaryColor: Color,
    val gradientEndColor: Color? = null
) {
    SAGE(
        id = "sage",
        titleRes = R.string.theme_sage,
        primaryColor = Color(0xFF95B890),
        onPrimaryColor = Color(0xFF0D1D0F)
    ),
    EMERALD(
        id = "emerald",
        titleRes = R.string.theme_emerald,
        primaryColor = Color(0xFF10B981),
        onPrimaryColor = Color(0xFF022C22)
    ),
    OCEAN(
        id = "ocean",
        titleRes = R.string.theme_ocean,
        primaryColor = Color(0xFF3B82F6),
        onPrimaryColor = Color(0xFF0F172A)
    ),
    SAKURA(
        id = "sakura",
        titleRes = R.string.theme_sakura,
        primaryColor = Color(0xFFEC4899),
        onPrimaryColor = Color(0xFF280517)
    ),
    LAVENDER(
        id = "lavender",
        titleRes = R.string.theme_lavender,
        primaryColor = Color(0xFF8B5CF6),
        onPrimaryColor = Color(0xFF1E1035)
    ),
    SUNSET(
        id = "sunset",
        titleRes = R.string.theme_sunset,
        primaryColor = Color(0xFFF59E0B),
        onPrimaryColor = Color(0xFF2E1903)
    ),
    RUBY(
        id = "ruby",
        titleRes = R.string.theme_ruby,
        primaryColor = Color(0xFFEF4444),
        onPrimaryColor = Color(0xFF2B0A0A)
    ),
    TEAL(
        id = "teal",
        titleRes = R.string.theme_teal,
        primaryColor = Color(0xFF06B6D4),
        onPrimaryColor = Color(0xFF042027)
    ),
    AURORA_GRADIENT(
        id = "aurora_gradient",
        titleRes = R.string.theme_aurora_gradient,
        primaryColor = Color(0xFF10B981),
        onPrimaryColor = Color(0xFF032018),
        gradientEndColor = Color(0xFF38BDF8)
    ),
    DAWN_GRADIENT(
        id = "dawn_gradient",
        titleRes = R.string.theme_dawn_gradient,
        primaryColor = Color(0xFFF59E0B),
        onPrimaryColor = Color(0xFF2E1205),
        gradientEndColor = Color(0xFFEC4899)
    ),
    TWILIGHT_GRADIENT(
        id = "twilight_gradient",
        titleRes = R.string.theme_twilight_gradient,
        primaryColor = Color(0xFF6366F1),
        onPrimaryColor = Color(0xFFF8FAFC),
        gradientEndColor = Color(0xFFA855F7)
    ),
    SEAFOAM_GRADIENT(
        id = "seafoam_gradient",
        titleRes = R.string.theme_seafoam_gradient,
        primaryColor = Color(0xFF84CC9E),
        onPrimaryColor = Color(0xFF092216),
        gradientEndColor = Color(0xFF2DD4BF)
    );

    val isGradient: Boolean
        get() = gradientEndColor != null

    fun createBrush(alpha: Float = 1f): Brush {
        val end = gradientEndColor ?: primaryColor
        return Brush.linearGradient(
            colors = listOf(primaryColor.copy(alpha = alpha), end.copy(alpha = alpha))
        )
    }

    companion object {
        val solidThemes: List<AppThemeColor>
            get() = entries.filter { !it.isGradient }

        val gradientThemes: List<AppThemeColor>
            get() = entries.filter { it.isGradient }

        fun fromId(id: String?): AppThemeColor {
            return entries.find { it.id == id } ?: SAGE
        }

        fun randomDifferentFrom(current: AppThemeColor?): AppThemeColor {
            val candidates = if (current != null && entries.size > 1) {
                entries.filter { it != current }
            } else {
                entries.toList()
            }
            return candidates.random()
        }
    }
}
