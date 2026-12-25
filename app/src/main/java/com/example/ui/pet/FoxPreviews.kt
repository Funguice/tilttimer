package com.example.ui.pet

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.pet.ItemCategory
import com.example.pet.PetShopManager
import com.example.pet.ShopItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private fun resolveWidgetBorderBrush(borderId: String, furId: String): Brush {
    val colors = PetShopManager.resolveWidgetBorderArgbColors(borderId, furId).map { Color(it) }
    return if (colors.size > 1) {
        Brush.linearGradient(colors = colors)
    } else {
        SolidColor(colors.first())
    }
}

/**
 * Shop Item Preview: displays pixel fox wearing or previewing the item
 */
@Composable
fun FoxPixelPreview(
    item: ShopItem,
    equippedPose: String? = null,
    equippedHeadwear: String? = null,
    equippedAccessory: String? = null,
    equippedFur: String = "default",
    equippedLegendary: String? = null,
    equippedWidgetBg: String = "wbg_black",
    widgetBorderThickness: Int = PetShopManager.DEFAULT_WIDGET_BORDER_THICKNESS,
    modifier: Modifier = Modifier
) {
    if (item.category == ItemCategory.CLICK_EFFECT) {
        var effectFrame by remember { mutableIntStateOf(0) }
        LaunchedEffect(Unit) {
            while (isActive) {
                delay(240)
                effectFrame = (effectFrame + 1) % 4
            }
        }
        Box(
            modifier = modifier
                .size(52.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp)
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(36.dp)) {
                val pSize = size.width / 13f
                drawPixelClickEffect(
                    effectId = item.id,
                    pixelSize = pSize,
                    animFrame = effectFrame,
                    originX = 0f,
                    originY = 0f
                )
            }
        }
        return
    }

    if (item.category == ItemCategory.PET) {
        var petFrame by remember { mutableIntStateOf(0) }
        LaunchedEffect(Unit) {
            while (isActive) {
                delay(180)
                petFrame = (petFrame + 1) % 4
            }
        }
        Box(
            modifier = modifier
                .size(52.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp)
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(36.dp)) {
                val petPixelSize = size.width / 8f
                drawPixelPet(
                    petId = item.id,
                    pixelSize = petPixelSize,
                    petFrame = petFrame,
                    originX = 0f,
                    originY = 0f
                )
            }
        }
        return
    }

    var poseFrame by remember { mutableIntStateOf(0) }
    var bgFrame by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(500)
            poseFrame = (poseFrame + 1) % 2
        }
    }
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(180)
            bgFrame = (bgFrame + 1) % 4
        }
    }

    val isWidgetPreviewItem = item.category == ItemCategory.WIDGET_BG || item.category == ItemCategory.WIDGET_BORDER
    val borderBrush = if (item.category == ItemCategory.WIDGET_BORDER) {
        resolveWidgetBorderBrush(item.id, equippedFur)
    } else {
        SolidColor(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    }

    val thumbnailBorderWidth = when {
        item.category != ItemCategory.WIDGET_BORDER -> 1.dp
        widgetBorderThickness <= 0 -> 2.dp
        else -> (widgetBorderThickness * 0.7f).dp.coerceIn(1.2.dp, 5.5.dp)
    }

    Box(
        modifier = modifier
            .size(52.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                color = if (isWidgetPreviewItem) Color.Black else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp)
            )
            .border(
                width = thumbnailBorderWidth,
                brush = borderBrush,
                shape = RoundedCornerShape(10.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(44.dp)) {
            if (isWidgetPreviewItem) {
                val targetBg = if (item.category == ItemCategory.WIDGET_BG) item.id else equippedWidgetBg
                drawWidgetBackgroundCompose(targetBg, size.width, bgFrame)
            }

            val pSize = size.width / 20f
            translate(left = 2f * pSize, top = 2.5f * pSize) {
                drawTamagotchiExactPixelFox(
                    foxState = if (isWidgetPreviewItem) FoxState.SLEEPING else FoxState.IDLE,
                    walkFrame = 0,
                    pixelSize = pSize,
                    showHeartBubble = false,
                    showDeepSleepBlanket = isWidgetPreviewItem && equippedPose == "pose_deepsleep",
                    equippedHeadwear = if (item.category == ItemCategory.HEADWEAR) item.id else if (isWidgetPreviewItem) equippedHeadwear else null,
                    equippedAccessory = if (item.category == ItemCategory.ACCESSORY || item.category == ItemCategory.OUTFIT) item.id else if (isWidgetPreviewItem) equippedAccessory else null,
                    equippedFur = if (item.category == ItemCategory.FUR) item.id else if (isWidgetPreviewItem) equippedFur else "default",
                    equippedLegendary = if (item.category == ItemCategory.LEGENDARY) item.id else if (isWidgetPreviewItem) equippedLegendary else null,
                    equippedPose = if (item.category == ItemCategory.POSE) item.id else if (isWidgetPreviewItem) equippedPose else null,
                    poseFrame = poseFrame
                )
            }
        }
    }
}

/**
 * Interactive Live Fitting Room Stage Preview (小狐狸伸展台)
 */
@Composable
fun FoxStagePreview(
    equippedHeadwear: String?,
    equippedAccessory: String?,
    equippedPose: String?,
    equippedFur: String,
    equippedLegendary: String?,
    equippedPet: String? = null,
    equippedPets: Set<String> = emptySet(),
    equippedClickEffect: String? = null,
    equippedWidgetBg: String = "wbg_black",
    equippedWidgetBorder: String = "wborder_default",
    widgetBorderThickness: Int = PetShopManager.DEFAULT_WIDGET_BORDER_THICKNESS,
    previewItem: ShopItem?,
    currentCategory: ItemCategory? = null,
    stageSize: Dp = 92.dp,
    modifier: Modifier = Modifier
) {
    var poseFrame by remember { mutableIntStateOf(0) }
    var flameFrame by remember { mutableIntStateOf(0) }
    var petFrame by remember { mutableIntStateOf(0) }
    var bgFrame by remember { mutableIntStateOf(0) }
    var effectFrame by remember { mutableIntStateOf(0) }
    var stageTapTrigger by remember { mutableLongStateOf(0L) }
    val stageJumpAnim = remember { Animatable(0f) }
    val stageActivePops = remember { mutableStateListOf<ActiveClickPop>() }
    val stageSnowParticles = remember { mutableStateListOf<SnowSplashParticle>() }
    var stageSnowTimeMs by remember { mutableLongStateOf(0L) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (isActive) {
            delay(500)
            poseFrame = (poseFrame + 1) % 2
        }
    }
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(130)
            flameFrame = (flameFrame + 1) % 3
        }
    }
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(180)
            petFrame = (petFrame + 1) % 4
        }
    }
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(180)
            bgFrame = (bgFrame + 1) % 4
        }
    }
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(240)
            effectFrame = (effectFrame + 1) % 4
        }
    }

    LaunchedEffect(stageActivePops.size) {
        while (stageActivePops.isNotEmpty()) {
            delay(16)
            val now = System.currentTimeMillis()
            stageActivePops.removeAll { now - it.startTime >= 800L }
        }
    }

    LaunchedEffect(stageSnowParticles.isNotEmpty()) {
        while (stageSnowParticles.isNotEmpty()) {
            val now = System.currentTimeMillis()
            stageSnowTimeMs = now
            stageSnowParticles.removeAll { now - it.startTimeMs >= SNOW_SPLASH_DURATION_MS }
            delay(16)
        }
    }

    val isWidgetBgPreview = previewItem?.category == ItemCategory.WIDGET_BG || (previewItem == null && currentCategory == ItemCategory.WIDGET_BG)
    val isWidgetBorderPreview = previewItem?.category == ItemCategory.WIDGET_BORDER || (previewItem == null && currentCategory == ItemCategory.WIDGET_BORDER)
    val isWidgetStageMode = isWidgetBgPreview || isWidgetBorderPreview
    val isClickEffectPreview = previewItem?.category == ItemCategory.CLICK_EFFECT || (previewItem == null && currentCategory == ItemCategory.CLICK_EFFECT)

    LaunchedEffect(isClickEffectPreview) {
        if (isClickEffectPreview) {
            while (isActive) {
                val now = System.currentTimeMillis()
                val offsetOptions = floatArrayOf(0f, -1.5f, 1.5f, -2.5f, 2.5f)
                val offset = offsetOptions[stageActivePops.size % offsetOptions.size]
                if (stageActivePops.size >= 12) {
                    stageActivePops.removeAt(0)
                }
                stageActivePops.add(ActiveClickPop(id = now, startTime = now, offsetX = offset))
                delay(600)
            }
        }
    }

    val activePose = if (previewItem?.category == ItemCategory.POSE) previewItem.id else equippedPose
    val activeHeadwear = if (previewItem?.category == ItemCategory.HEADWEAR) previewItem.id else equippedHeadwear
    val activeAccessory = if (previewItem?.category == ItemCategory.ACCESSORY || previewItem?.category == ItemCategory.OUTFIT) previewItem.id else equippedAccessory
    val activeFur = if (previewItem?.category == ItemCategory.FUR) previewItem.id else equippedFur
    val activeLegendary = if (previewItem?.category == ItemCategory.LEGENDARY) previewItem.id else equippedLegendary
    val activeClickEffect = if (previewItem?.category == ItemCategory.CLICK_EFFECT) previewItem.id else (equippedClickEffect ?: "click_heart")
    val activeWidgetBg = if (previewItem?.category == ItemCategory.WIDGET_BG) previewItem.id else equippedWidgetBg
    val activeWidgetBorder = if (previewItem?.category == ItemCategory.WIDGET_BORDER) previewItem.id else equippedWidgetBorder

    val basePets = if (equippedPets.isNotEmpty()) equippedPets else (equippedPet?.let { setOf(it) } ?: emptySet())
    val activePets = if (previewItem?.category == ItemCategory.PET) (basePets + previewItem.id) else basePets

    val isSleepPose = activePose == "pose_deepsleep" || activePose == "pose_pillow" || activePose == "pose_kotatsu" || activePose == "pose_onsen" || isWidgetStageMode
    val foxState = if (isSleepPose) FoxState.SLEEPING else FoxState.IDLE
    val showBlanket = activePose == "pose_deepsleep"

    val showClickEffectOnStage = isClickEffectPreview || stageActivePops.isNotEmpty()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                stageTapTrigger = System.currentTimeMillis()
                val now = System.currentTimeMillis()
                if (activePose == "pose_dive_snow") {
                    stageSnowTimeMs = now
                    if (stageSnowParticles.size > 16) {
                        stageSnowParticles.removeRange(0, stageSnowParticles.size - 16)
                    }
                    stageSnowParticles.addAll(createSnowSplashBurst(now))
                }
                val offsetOptions = floatArrayOf(0f, -1.8f, 1.8f, -2.8f, 2.8f, -1.0f, 1.0f)
                val offset = offsetOptions[stageActivePops.size % offsetOptions.size]
                if (stageActivePops.size >= 12) {
                    stageActivePops.removeAt(0)
                }
                stageActivePops.add(ActiveClickPop(id = now, startTime = now, offsetX = offset))

                coroutineScope.launch {
                    val peakJump = if (activePose == "pose_dive_snow") -3.5f else -14f
                    stageJumpAnim.snapTo(0f)
                    stageJumpAnim.animateTo(peakJump, tween(130, easing = FastOutSlowInEasing))
                    stageJumpAnim.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
                }
            }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        val stageBorderWidth = if (isWidgetStageMode) {
            if (widgetBorderThickness <= 0) 0.dp else (widgetBorderThickness * 1.15f).dp
        } else {
            1.dp
        }
        val stageBorderBrush = if (isWidgetStageMode) {
            resolveWidgetBorderBrush(activeWidgetBorder, activeFur)
        } else {
            SolidColor(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        }

        Box(
            modifier = Modifier
                .size(stageSize)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    color = if (isWidgetStageMode) Color.Black else MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(14.dp)
                )
                .then(
                    if (stageBorderWidth > 0.dp) {
                        Modifier.border(
                            width = stageBorderWidth,
                            brush = stageBorderBrush,
                            shape = RoundedCornerShape(14.dp)
                        )
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (isWidgetStageMode) {
                    drawWidgetBackgroundCompose(activeWidgetBg, size.width, bgFrame)
                }

                val pixelSizePx = size.width / 28f
                val jumpPx = stageJumpAnim.value.dp.toPx()
                translate(left = 6f * pixelSizePx, top = 9.5f * pixelSizePx + jumpPx) {
                    drawTamagotchiExactPixelFox(
                        foxState = foxState,
                        walkFrame = 0,
                        pixelSize = pixelSizePx,
                        showHeartBubble = showClickEffectOnStage,
                        showDeepSleepBlanket = showBlanket,
                        equippedHeadwear = activeHeadwear,
                        equippedAccessory = activeAccessory,
                        equippedFur = activeFur,
                        equippedLegendary = activeLegendary,
                        equippedPose = activePose,
                        equippedPets = activePets,
                        equippedPet = activePets.firstOrNull(),
                        equippedClickEffect = activeClickEffect,
                        effectFrame = effectFrame,
                        activePops = stageActivePops.toList(),
                        poseFrame = poseFrame,
                        flameFrame = flameFrame,
                        petFrame = petFrame
                    )
                }
                val activeStageSnow = stageSnowParticles.toList()
                if (activeStageSnow.isNotEmpty()) {
                    drawSnowSplashParticles(
                        particles = activeStageSnow,
                        pixelSize = pixelSizePx,
                        originX = 6f * pixelSizePx,
                        originY = 9.5f * pixelSizePx,
                        nowMs = stageSnowTimeMs
                    )
                }
            }
        }
    }
}
