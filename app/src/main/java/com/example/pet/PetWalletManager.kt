package com.example.pet

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

data class EarnedRewardBreakdown(
    val baseTokens: Int,
    val perfectBonusTokens: Int,
    val totalTokens: Int,
    val isPerfectFocus: Boolean,
    val perfectEligible: Boolean
)

class PetWalletManager(context: Context) {

    private val prefs = context.getSharedPreferences("pet_wallet_prefs", Context.MODE_PRIVATE)

    private val _tokens = MutableStateFlow(0)
    val tokens: StateFlow<Int> = _tokens.asStateFlow()

    init {
        // Reset test tokens if previously granted, restoring default balance
        if (prefs.contains("test_granted_900k") || prefs.getInt(KEY_TOKENS, 0) >= 800000) {
            prefs.edit().remove("test_granted_900k").putInt(KEY_TOKENS, 0).apply()
        }
        _tokens.value = prefs.getInt(KEY_TOKENS, 0)
    }

    @Synchronized
    fun addTokens(amount: Int): Int {
        if (amount <= 0) return _tokens.value
        val newTotal = _tokens.value + amount
        _tokens.value = newTotal
        prefs.edit().putInt(KEY_TOKENS, newTotal).apply()
        return newTotal
    }

    @Synchronized
    fun spendTokens(amount: Int): Boolean {
        if (amount <= 0 || _tokens.value < amount) return false
        val newTotal = _tokens.value - amount
        _tokens.value = newTotal
        prefs.edit().putInt(KEY_TOKENS, newTotal).apply()
        return true
    }

    companion object {
        const val KEY_TOKENS = "tokens"
        const val PERFECT_FOCUS_MIN_MINUTES = 15
        const val PERFECT_FOCUS_MULTIPLIER = 1.15

        /**
         * Balanced saturation curve anchored at f(5) = 5:
         * Base(t) = round(t * (1 + (t - 5) / (t + 85)))
         * Gradually rises from 1.0/min at 5m toward a 2.0/min cap to avoid 5h AFK exploits.
         */
        fun calculateEarnedTokens(durationMinutes: Int): Int {
            if (durationMinutes <= 0) return 0
            if (durationMinutes <= 5) return durationMinutes
            val t = durationMinutes.toDouble()
            val saturationBonus = (t - 5.0) / (t + 85.0)
            return (t * (1.0 + saturationBonus)).roundToInt().coerceAtLeast(0)
        }

        fun calculateRewardBreakdown(
            durationMinutes: Int,
            isPerfectFocus: Boolean
        ): EarnedRewardBreakdown {
            val base = calculateEarnedTokens(durationMinutes)
            val perfectEligible = durationMinutes >= PERFECT_FOCUS_MIN_MINUTES
            val total = if (perfectEligible && isPerfectFocus) {
                (base * PERFECT_FOCUS_MULTIPLIER).roundToInt()
            } else {
                base
            }
            val perfectBonus = (total - base).coerceAtLeast(0)

            return EarnedRewardBreakdown(
                baseTokens = base,
                perfectBonusTokens = perfectBonus,
                totalTokens = total,
                isPerfectFocus = isPerfectFocus,
                perfectEligible = perfectEligible
            )
        }
    }
}
