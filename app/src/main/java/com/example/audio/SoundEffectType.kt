package com.example.audio

import androidx.annotation.StringRes
import com.example.R

enum class SoundEffectType(
    val id: String,
    @StringRes val titleRes: Int,
    val rawResId: Int?
) {
    SYSTEM_ALARM("alarm", R.string.sound_alarm, null),
    BEEP("beep", R.string.sound_beep, R.raw.sound_beep),
    CHIME("chime", R.string.sound_chime, R.raw.sound_chime),
    BELL("bell", R.string.sound_bell, R.raw.sound_bell),
    CUSTOM("custom", R.string.sound_custom, null);

    companion object {
        fun fromId(id: String): SoundEffectType =
            entries.find { it.id == id } ?: SYSTEM_ALARM
    }
}
