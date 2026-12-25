package com.example.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundEffectType
import com.example.audio.TiltSoundPlayer
import com.example.ui.common.FastModalDialog
import com.example.ui.theme.AppThemeColor
import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt

@Composable
fun AppSettingsDialog(
    currentSound: SoundEffectType,
    onSoundSelected: (SoundEffectType) -> Unit,
    onPreviewSound: (SoundEffectType) -> Unit,
    alarmVolumePercent: Int,
    onAlarmVolumeChange: (Int) -> Unit,
    customAudioName: String?,
    customAudioError: String?,
    onCustomAudioSelected: (Uri) -> Unit,
    currentTheme: AppThemeColor,
    isRandomTheme: Boolean,
    onThemeSelected: (AppThemeColor) -> Unit,
    onRandomThemeSelected: () -> Unit,
    defaultMuted: Boolean,
    onDefaultMutedChange: (Boolean) -> Unit,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onLanguageSelected: (AppLanguage) -> Unit = {},
    onDismiss: () -> Unit
) {
    val soundList = remember { SoundEffectType.entries.filter { it != SoundEffectType.CUSTOM } }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: General, 1: Sound, 2: Theme

    val tabs = listOf(
        stringResource(R.string.settings_tab_general),
        stringResource(R.string.settings_tab_sound),
        stringResource(R.string.settings_tab_theme)
    )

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
                            280.dp
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(contentHeight)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_title),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                TextButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("settings_confirm_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_confirm),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .width(136.dp)
                                        .fillMaxHeight()
                                        .background(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .padding(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    tabs.forEachIndexed { index, tabTitle ->
                                        val isSelected = selectedTab == index
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    color = if (isSelected) {
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                                    } else {
                                                        Color.Transparent
                                                    }
                                                )
                                                .border(
                                                    width = if (isSelected) 1.dp else 0.dp,
                                                    color = if (isSelected) {
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                                    } else {
                                                        Color.Transparent
                                                    },
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null
                                                ) { selectedTab = index }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Text(
                                                text = tabTitle,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    when (selectedTab) {
                                        0 -> FocusGuardTabContent(
                                            tabHeight = null,
                                            defaultMuted = defaultMuted,
                                            onDefaultMutedChange = onDefaultMutedChange,
                                            currentLanguage = currentLanguage,
                                            onLanguageSelected = onLanguageSelected
                                        )
                                        1 -> SoundEffectTabContent(
                                            tabHeight = null,
                                            isWide = true,
                                            soundList = soundList,
                                            currentSound = currentSound,
                                            onSoundSelected = onSoundSelected,
                                            onPreviewSound = onPreviewSound,
                                            alarmVolumePercent = alarmVolumePercent,
                                            onAlarmVolumeChange = onAlarmVolumeChange,
                                            customAudioName = customAudioName,
                                            customAudioError = customAudioError,
                                            onCustomAudioSelected = onCustomAudioSelected
                                        )
                                        else -> ThemeColorTabContent(
                                            tabHeight = null,
                                            isWide = true,
                                            currentTheme = currentTheme,
                                            isRandomTheme = isRandomTheme,
                                            onThemeSelected = onThemeSelected,
                                            onRandomThemeSelected = onRandomThemeSelected
                                        )
                                    }
                                }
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
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            tabs.forEachIndexed { index, tabTitle ->
                                val isSelected = selectedTab == index
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent
                                        )
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { selectedTab = index }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tabTitle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.sp
                                        ),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                text = {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val tabHeight = if (constraints.hasBoundedHeight) {
                            minOf(340.dp, maxHeight.coerceAtLeast(140.dp))
                        } else {
                            340.dp
                        }
                        val isWide = maxWidth >= 460.dp

                        when (selectedTab) {
                            0 -> FocusGuardTabContent(
                                tabHeight = tabHeight,
                                defaultMuted = defaultMuted,
                                onDefaultMutedChange = onDefaultMutedChange,
                                currentLanguage = currentLanguage,
                                onLanguageSelected = onLanguageSelected
                            )
                            1 -> SoundEffectTabContent(
                                tabHeight = tabHeight,
                                isWide = isWide,
                                soundList = soundList,
                                currentSound = currentSound,
                                onSoundSelected = onSoundSelected,
                                onPreviewSound = onPreviewSound,
                                alarmVolumePercent = alarmVolumePercent,
                                onAlarmVolumeChange = onAlarmVolumeChange,
                                customAudioName = customAudioName,
                                customAudioError = customAudioError,
                                onCustomAudioSelected = onCustomAudioSelected
                            )
                            else -> ThemeColorTabContent(
                                tabHeight = tabHeight,
                                isWide = isWide,
                                currentTheme = currentTheme,
                                isRandomTheme = isRandomTheme,
                                onThemeSelected = onThemeSelected,
                                onRandomThemeSelected = onRandomThemeSelected
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("settings_confirm_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_confirm),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun FocusGuardTabContent(
    tabHeight: Dp?,
    defaultMuted: Boolean,
    onDefaultMutedChange: (Boolean) -> Unit,
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit
) {
    val scrollModifier = if (tabHeight != null) {
        Modifier.fillMaxWidth().height(tabHeight).verticalScroll(rememberScrollState())
    } else {
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
    }

    Column(
        modifier = scrollModifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_default_mute_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(
                            if (defaultMuted) R.string.settings_default_mute_on else R.string.settings_default_mute_off
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = defaultMuted,
                    onCheckedChange = onDefaultMutedChange,
                    modifier = Modifier.testTag("default_mute_switch")
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_language_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val options = listOf(
                        Triple(AppLanguage.SYSTEM, R.string.settings_language_system, "language_option_system"),
                        Triple(AppLanguage.ZH_TW, R.string.settings_language_zh_tw, "language_option_zh_tw"),
                        Triple(AppLanguage.EN, R.string.settings_language_en, "language_option_en")
                    )
                    options.forEach { (lang, labelRes, tag) ->
                        val isSelected = currentLanguage == lang
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag(tag)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onLanguageSelected(lang) }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }

        val context = LocalContext.current
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                    try {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://www.instagram.com/glacey.tilttimer/")
                            )
                        )
                    } catch (_: Exception) {}
                }
                .testTag("instagram_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "@",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_instagram_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.settings_instagram_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "›",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SoundEffectTabContent(
    tabHeight: Dp?,
    isWide: Boolean,
    soundList: List<SoundEffectType>,
    currentSound: SoundEffectType,
    onSoundSelected: (SoundEffectType) -> Unit,
    onPreviewSound: (SoundEffectType) -> Unit,
    alarmVolumePercent: Int,
    onAlarmVolumeChange: (Int) -> Unit,
    customAudioName: String?,
    customAudioError: String?,
    onCustomAudioSelected: (Uri) -> Unit
) {
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onCustomAudioSelected(uri)
        }
    }

    val scrollModifier = if (tabHeight != null) {
        Modifier.fillMaxWidth().height(tabHeight).verticalScroll(rememberScrollState())
    } else {
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
    }

    Column(
        modifier = scrollModifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.settings_volume_title),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "$alarmVolumePercent%",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("alarm_volume_value")
                    )
                }
                Text(
                    text = stringResource(R.string.settings_volume_desc),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Slider(
                    value = alarmVolumePercent.toFloat(),
                    onValueChange = { raw ->
                        val stepped = ((raw / 5f).roundToInt() * 5).coerceIn(
                            TiltSoundPlayer.MIN_VOLUME_PERCENT,
                            TiltSoundPlayer.MAX_VOLUME_PERCENT
                        )
                        if (stepped != alarmVolumePercent) {
                            onAlarmVolumeChange(stepped)
                        }
                    },
                    onValueChangeFinished = {
                        onPreviewSound(currentSound)
                    },
                    valueRange = TiltSoundPlayer.MIN_VOLUME_PERCENT.toFloat()..TiltSoundPlayer.MAX_VOLUME_PERCENT.toFloat(),
                    steps = 18,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("alarm_volume_slider")
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = stringResource(R.string.settings_sound_prompt),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        val renderSoundOption: @Composable (SoundEffectType, Modifier) -> Unit = { sound, itemModifier ->
            val isSelected = sound == currentSound
            Row(
                modifier = itemModifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        }
                    )
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onSoundSelected(sound) }
                    .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = isSelected,
                    onClick = { onSoundSelected(sound) }
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(sound.titleRes),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { onPreviewSound(sound) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.cd_preview_sound),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (isWide) {
            soundList.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { sound ->
                        renderSoundOption(sound, Modifier.weight(1f))
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            soundList.forEach { sound ->
                renderSoundOption(sound, Modifier.fillMaxWidth())
            }
        }

        // Custom user audio file option
        val hasCustomFile = !customAudioName.isNullOrBlank()
        val isCustomSelected = currentSound == SoundEffectType.CUSTOM && hasCustomFile
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        color = if (isCustomSelected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        }
                    )
                    .border(
                        width = if (isCustomSelected) 1.5.dp else 1.dp,
                        color = if (isCustomSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        if (hasCustomFile) {
                            onSoundSelected(SoundEffectType.CUSTOM)
                        } else {
                            audioPickerLauncher.launch(arrayOf("audio/*"))
                        }
                    }
                    .padding(start = 6.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = isCustomSelected,
                    onClick = {
                        if (hasCustomFile) {
                            onSoundSelected(SoundEffectType.CUSTOM)
                        } else {
                            audioPickerLauncher.launch(arrayOf("audio/*"))
                        }
                    }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(SoundEffectType.CUSTOM.titleRes),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isCustomSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = customAudioName ?: stringResource(R.string.settings_custom_audio_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (hasCustomFile) {
                    IconButton(
                        onClick = { onPreviewSound(SoundEffectType.CUSTOM) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = stringResource(R.string.cd_preview_custom_sound),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                OutlinedButton(
                    onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("pick_custom_audio_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AudioFile,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(if (hasCustomFile) R.string.action_change else R.string.action_pick),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            if (!customAudioError.isNullOrBlank()) {
                Text(
                    text = customAudioError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun ThemeColorTabContent(
    tabHeight: Dp?,
    isWide: Boolean,
    currentTheme: AppThemeColor,
    isRandomTheme: Boolean,
    onThemeSelected: (AppThemeColor) -> Unit,
    onRandomThemeSelected: () -> Unit
) {
    val scrollModifier = if (tabHeight != null) {
        Modifier.fillMaxWidth().height(tabHeight).verticalScroll(rememberScrollState())
    } else {
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
    }

    Column(
        modifier = scrollModifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_theme_prompt),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    brush = if (isRandomTheme) {
                        currentTheme.createBrush(alpha = 0.16f)
                    } else {
                        androidx.compose.ui.graphics.SolidColor(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        )
                    }
                )
                .border(
                    width = if (isRandomTheme) 1.5.dp else 1.dp,
                    color = if (isRandomTheme) currentTheme.primaryColor else Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable { onRandomThemeSelected() }
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("random_theme_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(currentTheme.createBrush(alpha = 0.24f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = null,
                    tint = currentTheme.primaryColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_theme_random),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isRandomTheme) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isRandomTheme) {
                        stringResource(
                            R.string.settings_theme_random_active,
                            stringResource(currentTheme.titleRes)
                        )
                    } else {
                        stringResource(R.string.settings_theme_random_hint)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            RadioButton(
                selected = isRandomTheme,
                onClick = onRandomThemeSelected
            )
        }

        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.settings_theme_section_gradient),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ThemeColorGridSection(
            themes = AppThemeColor.gradientThemes,
            isWide = isWide,
            isRandomTheme = isRandomTheme,
            currentTheme = currentTheme,
            onThemeSelected = onThemeSelected
        )

        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.settings_theme_section_solid),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ThemeColorGridSection(
            themes = AppThemeColor.solidThemes,
            isWide = isWide,
            isRandomTheme = isRandomTheme,
            currentTheme = currentTheme,
            onThemeSelected = onThemeSelected
        )
    }
}

@Composable
private fun ThemeColorGridSection(
    themes: List<AppThemeColor>,
    isWide: Boolean,
    isRandomTheme: Boolean,
    currentTheme: AppThemeColor,
    onThemeSelected: (AppThemeColor) -> Unit
) {
    if (!isWide) {
        themes.forEach { theme ->
            ThemeColorOptionRow(
                theme = theme,
                isSelected = !isRandomTheme && theme == currentTheme,
                onClick = { onThemeSelected(theme) }
            )
        }
    } else {
        themes.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { theme ->
                    Box(modifier = Modifier.weight(1f)) {
                        ThemeColorOptionRow(
                            theme = theme,
                            isSelected = !isRandomTheme && theme == currentTheme,
                            onClick = { onThemeSelected(theme) }
                        )
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ThemeColorOptionRow(
    theme: AppThemeColor,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundBrush = if (isSelected) {
        theme.createBrush(alpha = 0.16f)
    } else {
        androidx.compose.ui.graphics.SolidColor(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(brush = backgroundBrush)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) theme.primaryColor else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("theme_option_${theme.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(brush = theme.createBrush(), shape = CircleShape)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = stringResource(theme.titleRes),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        RadioButton(
            selected = isSelected,
            onClick = onClick
        )
    }
}
