package com.example.ui.pet

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

internal fun DrawScope.drawTamagotchiExactPixelFox(
    foxState: FoxState,
    walkFrame: Int,
    pixelSize: Float,
    showHeartBubble: Boolean,
    showDeepSleepBlanket: Boolean,
    equippedHeadwear: String?,
    equippedAccessory: String?,
    equippedFur: String,
    equippedLegendary: String?,
    equippedPose: String? = null,
    equippedPet: String? = null,
    equippedPets: Set<String> = emptySet(),
    equippedClickEffect: String = "click_heart",
    effectFrame: Int = 0,
    popProgress: Float = 0f,
    isPopping: Boolean = true,
    activePops: List<ActiveClickPop> = emptyList(),
    poseFrame: Int = 0,
    flameFrame: Int = 0,
    petFrame: Int = 0,
    transitionPhase: Float = 1f,
    drawPets: Boolean = true,
    drawClickEffects: Boolean = true
) {
    val isFrame0 = (poseFrame % 2 == 0)
    val isSleepFrame0 = (poseFrame % 2 == 0)

    val grid = when {
        foxState == FoxState.WALKING -> when (walkFrame % 4) {
            0 -> EXACT_FOX_WALK_0
            1 -> EXACT_FOX_WALK_1
            2 -> EXACT_FOX_WALK_2
            else -> EXACT_FOX_WALK_3
        }
        foxState == FoxState.TRANSITION && transitionPhase < 0.95f -> EXACT_FOX_IDLE
        equippedPose == "pose_sit_wave" -> if (isFrame0) EXACT_FOX_WAVE_0 else EXACT_FOX_WAVE_1
        equippedPose == "pose_loaf" -> if (isFrame0) EXACT_FOX_LOAF_0 else EXACT_FOX_LOAF_1
        equippedPose == "pose_stretch" -> if (isFrame0) EXACT_FOX_STRETCH_0 else EXACT_FOX_STRETCH_1
        equippedPose == "pose_deepsleep" -> if (isSleepFrame0) EXACT_FOX_DEEPSLEEP_0 else EXACT_FOX_DEEPSLEEP_1
        equippedPose == "pose_pillow" -> if (isSleepFrame0) EXACT_FOX_PILLOW_0 else EXACT_FOX_PILLOW_1
        equippedPose == "pose_belly_rub" -> if (isSleepFrame0) EXACT_FOX_BELLY_RUB_0 else EXACT_FOX_BELLY_RUB_1
        equippedPose == "pose_tea_time" -> if (isFrame0) EXACT_FOX_TEA_TIME_0 else EXACT_FOX_TEA_TIME_1
        equippedPose == "pose_meditate" -> if (isFrame0) EXACT_FOX_MEDITATE_0 else EXACT_FOX_MEDITATE_1
        equippedPose == "pose_book_study" -> if (isFrame0) EXACT_FOX_BOOK_STUDY_0 else EXACT_FOX_BOOK_STUDY_1
        equippedPose == "pose_dive_snow" -> if (isFrame0) EXACT_FOX_DIVE_SNOW_0 else EXACT_FOX_DIVE_SNOW_1
        equippedPose == "pose_picnic_bento" -> if (isFrame0) EXACT_FOX_PICNIC_0 else EXACT_FOX_PICNIC_1
        equippedPose == "pose_kotatsu" -> if (isSleepFrame0) EXACT_FOX_KOTATSU_0 else EXACT_FOX_KOTATSU_1
        equippedPose == "pose_stargaze" -> if (isFrame0) EXACT_FOX_STARGAZE_0 else EXACT_FOX_STARGAZE_1
        equippedPose == "pose_guitar" -> if (isFrame0) EXACT_FOX_GUITAR_0 else EXACT_FOX_GUITAR_1
        equippedPose == "pose_onsen" -> if (isSleepFrame0) EXACT_FOX_ONSEN_0 else EXACT_FOX_ONSEN_1
        equippedPose == "pose_gaming" -> if (isFrame0) EXACT_FOX_GAMING_0 else EXACT_FOX_GAMING_1
        showDeepSleepBlanket -> if (isSleepFrame0) EXACT_FOX_DEEPSLEEP_0 else EXACT_FOX_DEEPSLEEP_1
        foxState == FoxState.SLEEPING -> if (isSleepFrame0) EXACT_FOX_SLEEP_0 else EXACT_FOX_SLEEP_1
        else -> EXACT_FOX_IDLE
    }

    val (primaryFur, chestFur) = resolveFoxFurPalette(equippedFur)

    // 0. Dynamic Animated Roaring Dragon Flame (3-frame cycling fire)
    if (equippedLegendary == "dragon_aura") {
        val flamePixels = when (flameFrame % 3) {
            0 -> DRAGON_AURA_FRAME_0
            1 -> DRAGON_AURA_FRAME_1
            else -> DRAGON_AURA_FRAME_2
        }
        for (p in flamePixels) {
            drawRect(
                color = p.color,
                topLeft = Offset(p.c * pixelSize, p.r * pixelSize),
                size = Size(pixelSize, pixelSize)
            )
        }
    }

    val isShowingSpecialPose = foxState != FoxState.WALKING &&
        !(foxState == FoxState.TRANSITION && transitionPhase < 0.95f)
    val isDiveSnow = isShowingSpecialPose && equippedPose == "pose_dive_snow"

    // 1. Back-mounted Wings & Sacred Nine Tails (hidden when upside-down in snowbank)
    if (!isDiveSnow) {
        if (equippedLegendary == "wings") {
            val wingPixels = if (isFrame0) ANGEL_WINGS_FRAME_0 else ANGEL_WINGS_FRAME_1
            for (p in wingPixels) {
                drawRect(
                    color = p.color,
                    topLeft = Offset(p.c * pixelSize, p.r * pixelSize),
                    size = Size(pixelSize, pixelSize)
                )
            }
        } else if (equippedLegendary == "phoenix_wings") {
            val wingPixels = if (isFrame0) PHOENIX_WINGS_FRAME_0 else PHOENIX_WINGS_FRAME_1
            for (p in wingPixels) {
                drawRect(
                    color = p.color,
                    topLeft = Offset(p.c * pixelSize, p.r * pixelSize),
                    size = Size(pixelSize, pixelSize)
                )
            }
        } else if (equippedLegendary == "kitsune_nine_tails") {
            drawKitsuneNineTails(pixelSize = pixelSize, animFrame = flameFrame)
        }
    }

    // 1.5 Body/Aura Overlays
    if (equippedLegendary == "sakura_bloom") {
        drawSakuraBloom(pixelSize = pixelSize, animFrame = flameFrame)
    } else if (equippedLegendary == "cyber_matrix") {
        drawCyberMatrix(pixelSize = pixelSize, animFrame = flameFrame)
    }

    // 2. Base Fox Pixels (Row-run combined for fast rendering)
    for (r in 0 until 16) {
        val rowStr = grid[r]
        var startC = 0
        while (startC < 16) {
            val char = rowStr[startC]
            if (char == '.') {
                startC++
                continue
            }
            var endC = startC + 1
            while (endC < 16 && rowStr[endC] == char) {
                endC++
            }
            val color = when (char) {
                'P' -> primaryFur
                'C' -> COLOR_PINK
                'W' -> chestFur
                'B' -> COLOR_EYE_NOSE
                'Z' -> COLOR_SLEEP_Z
                'Y' -> COLOR_SPARK
                'K' -> COLOR_PILLOW_PINK
                'k' -> COLOR_PILLOW_TUFT
                'D' -> COLOR_DUVET_BLUE
                'A' -> COLOR_DUVET_ACCENT
                'L' -> COLOR_LOTUS_GOLD
                'l' -> COLOR_LOTUS_LIGHT
                'M' -> COLOR_WOOD_BROWN
                'T' -> COLOR_TEAL_BLUE
                'S' -> COLOR_SNOW_PUFF
                'G' -> COLOR_GLASSES_GOLD
                'H' -> COLOR_HEART_PINK
                'R' -> COLOR_CRIMSON_BRIGHT
                'r' -> COLOR_CRIMSON_DARK
                'E' -> COLOR_EMERALD_BRIGHT
                'e' -> COLOR_EMERALD_DARK
                'U' -> COLOR_INDIGO_BRIGHT
                'u' -> COLOR_NAVY_DARK
                'O' -> COLOR_WARM_CREAM
                else -> null
            }
            if (color != null) {
                val runLength = endC - startC
                drawRect(
                    color = color,
                    topLeft = Offset(startC * pixelSize, r * pixelSize),
                    size = Size(runLength * pixelSize, pixelSize)
                )
            }
            startC = endC
        }
    }

    // 3. Flying Companion Pets (if enabled in current context)
    if (drawPets) {
        drawCompanionPets(equippedPets, equippedPet, pixelSize, petFrame)
    }

    if (isShowingSpecialPose && equippedPose == "pose_dive_snow") {
        if (equippedLegendary == "halo") {
            drawGalacticHalo(pixelSize = pixelSize, baseRow = 1f, headOffset = 0, animFrame = flameFrame)
        } else if (equippedLegendary == "abyssal_crown") {
            drawAbyssalCrown(pixelSize = pixelSize, headOffset = 1, animFrame = flameFrame)
        } else if (equippedLegendary == "starfall_orbit") {
            drawStarfallOrbit(pixelSize = pixelSize, animFrame = flameFrame)
        }
        if (drawClickEffects) {
            drawClickEffectsLayer(
                activePops = activePops,
                showHeartBubble = showHeartBubble,
                equippedClickEffect = equippedClickEffect,
                pixelSize = pixelSize,
                effectFrame = effectFrame,
                headOffset = 0,
                popProgress = popProgress,
                isPopping = isPopping
            )
        }
        return
    }

    if (isShowingSpecialPose && equippedPose == "pose_belly_rub") {
        drawBellyRubAccessoriesAndHeadwear(
            pixelSize = pixelSize,
            equippedAccessory = equippedAccessory,
            equippedHeadwear = equippedHeadwear
        )
        if (equippedLegendary == "halo") {
            drawGalacticHalo(pixelSize = pixelSize, baseRow = 15f, headOffset = 0, animFrame = flameFrame)
        } else if (equippedLegendary == "abyssal_crown") {
            drawAbyssalCrown(pixelSize = pixelSize, headOffset = 15, animFrame = flameFrame)
        } else if (equippedLegendary == "starfall_orbit") {
            drawStarfallOrbit(pixelSize = pixelSize, animFrame = flameFrame)
        }
        if (drawClickEffects) {
            drawClickEffectsLayer(
                activePops = activePops,
                showHeartBubble = showHeartBubble,
                equippedClickEffect = equippedClickEffect,
                pixelSize = pixelSize,
                effectFrame = effectFrame,
                headOffset = 0,
                popProgress = popProgress,
                isPopping = isPopping
            )
        }
        return
    }

    // 4. Accessories & Headwear vertical alignment synced with state frame
    val isWalkBob = (foxState == FoxState.WALKING) && (walkFrame % 2 == 1)
    val headOffset = when {
        isWalkBob -> 1
        isShowingSpecialPose && equippedPose == "pose_book_study" -> -2
        else -> 0
    }
    val accRow = if (isWalkBob) 11 else 10

    // Skip chest/torso outfits on poses where foreground props, blankets, quilts, or tubs cover the body
    val hidesTorsoOutfit = showDeepSleepBlanket || (isShowingSpecialPose && equippedPose in setOf(
        "pose_onsen", "pose_kotatsu", "pose_gaming", "pose_book_study",
        "pose_guitar", "pose_picnic_bento", "pose_tea_time", "pose_deepsleep", "pose_pillow"
    ))
    if (!hidesTorsoOutfit) {
        drawStandardAccessories(
            pixelSize = pixelSize,
            accRow = accRow,
            headOffset = headOffset,
            isFrame0 = isFrame0,
            equippedAccessory = equippedAccessory,
            equippedHeadwear = equippedHeadwear
        )
    }

    val allowTopHeadwear = !(isShowingSpecialPose && equippedPose == "pose_onsen") ||
        equippedHeadwear in setOf("sunglasses", "flower", "fox_mask")
    if (allowTopHeadwear) {
        drawStandardHeadwear(
            pixelSize = pixelSize,
            headOffset = headOffset,
            isFrame0 = isFrame0,
            equippedHeadwear = equippedHeadwear
        )
    }

    // 6. Halo, Abyssal Crown & Starfall Orbit
    if (equippedLegendary == "halo") {
        drawGalacticHalo(pixelSize = pixelSize, baseRow = 0f, headOffset = headOffset, animFrame = flameFrame)
    } else if (equippedLegendary == "abyssal_crown") {
        drawAbyssalCrown(pixelSize = pixelSize, headOffset = headOffset, animFrame = flameFrame)
    } else if (equippedLegendary == "starfall_orbit") {
        drawStarfallOrbit(pixelSize = pixelSize, animFrame = flameFrame)
    }

    // 7. Click Effect Pixel Art Animation Above Fox
    if (drawClickEffects) {
        drawClickEffectsLayer(
            activePops = activePops,
            showHeartBubble = showHeartBubble,
            equippedClickEffect = equippedClickEffect,
            pixelSize = pixelSize,
            effectFrame = effectFrame,
            headOffset = headOffset,
            popProgress = popProgress,
            isPopping = isPopping
        )
    }
}

internal fun DrawScope.drawClickEffectsLayer(
    activePops: List<ActiveClickPop>,
    showHeartBubble: Boolean,
    equippedClickEffect: String,
    pixelSize: Float,
    effectFrame: Int,
    headOffset: Int,
    popProgress: Float,
    isPopping: Boolean
) {
    if (activePops.isNotEmpty()) {
        val now = System.currentTimeMillis()
        for (pop in activePops) {
            val progress = ((now - pop.startTime) / 800f).coerceIn(0f, 1f)
            if (progress < 1f) {
                drawPixelClickEffectAboveFox(
                    effectId = equippedClickEffect,
                    pixelSize = pixelSize,
                    animFrame = effectFrame,
                    headOffset = headOffset,
                    popProgress = progress,
                    isPopping = true,
                    offsetX = pop.offsetX
                )
            }
        }
    } else if (showHeartBubble) {
        drawPixelClickEffectAboveFox(
            effectId = equippedClickEffect,
            pixelSize = pixelSize,
            animFrame = effectFrame,
            headOffset = headOffset,
            popProgress = popProgress,
            isPopping = isPopping
        )
    }
}

private fun DrawScope.drawBellyRubAccessoriesAndHeadwear(
    pixelSize: Float,
    equippedAccessory: String?,
    equippedHeadwear: String?
) {
    val bellyAccRow = 9
    when (equippedAccessory) {
        "bowtie" -> {
            drawRect(color = Color(0xFFEF4444), topLeft = Offset(6f * pixelSize, bellyAccRow * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFF991B1B), topLeft = Offset(7f * pixelSize, bellyAccRow * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = Color(0xFFEF4444), topLeft = Offset(9f * pixelSize, bellyAccRow * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "scarf" -> {
            for (c in 5..10) {
                val scarfColor = if (c % 2 == 0) Color(0xFFEA580C) else Color(0xFFFEF08A)
                drawRect(color = scarfColor, topLeft = Offset(c * pixelSize, bellyAccRow * pixelSize), size = Size(pixelSize, pixelSize))
            }
        }
        "bell" -> {
            for (c in 5..10) {
                drawRect(color = Color(0xFFDC2626), topLeft = Offset(c * pixelSize, bellyAccRow * pixelSize), size = Size(pixelSize, pixelSize))
            }
            drawRect(color = Color(0xFFFACC15), topLeft = Offset(7f * pixelSize, bellyAccRow * pixelSize), size = Size(2f * pixelSize, pixelSize))
        }
        "backpack" -> {
            drawRect(color = Color(0xFF78350F), topLeft = Offset(13f * pixelSize, 6f * pixelSize), size = Size(2f * pixelSize, 3f * pixelSize))
            drawRect(color = Color(0xFFFBBF24), topLeft = Offset(13f * pixelSize, 7f * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "lantern_charm" -> {
            for (c in 5..10) {
                val rope = if (c % 2 == 0) Color(0xFFEF4444) else Color(0xFFFFFFFF)
                drawRect(color = rope, topLeft = Offset(c * pixelSize, bellyAccRow * pixelSize), size = Size(pixelSize, pixelSize))
            }
            drawRect(color = Color(0xFFFBBF24), topLeft = Offset(7f * pixelSize, (bellyAccRow - 1) * pixelSize), size = Size(2f * pixelSize, pixelSize))
        }
        "cape_starlight" -> {
            for (c in 1..2) drawRect(color = Color(0xFF1E1B4B), topLeft = Offset(c * pixelSize, 5f * pixelSize), size = Size(pixelSize, 4f * pixelSize))
            for (c in 13..14) drawRect(color = Color(0xFF1E1B4B), topLeft = Offset(c * pixelSize, 5f * pixelSize), size = Size(pixelSize, 4f * pixelSize))
            drawRect(color = Color(0xFFFDE047), topLeft = Offset(7f * pixelSize, bellyAccRow * pixelSize), size = Size(2f * pixelSize, pixelSize))
        }
        "peter_pan" -> {
            drawRect(color = Color(0xFF16A34A), topLeft = Offset(2f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
            drawRect(color = Color(0xFF16A34A), topLeft = Offset(13f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
        }
        "detective" -> {
            drawRect(color = Color(0xFF78350F), topLeft = Offset(2f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
            drawRect(color = Color(0xFF78350F), topLeft = Offset(13f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
        }
        "king_robe" -> {
            for (c in 1..2) drawRect(color = Color(0xFF991B1B), topLeft = Offset(c * pixelSize, 5f * pixelSize), size = Size(pixelSize, 4f * pixelSize))
            for (c in 13..14) drawRect(color = Color(0xFF991B1B), topLeft = Offset(c * pixelSize, 5f * pixelSize), size = Size(pixelSize, 4f * pixelSize))
        }
        "kimono" -> {
            drawRect(color = Color(0xFF1E3A8A), topLeft = Offset(2f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
            drawRect(color = Color(0xFF1E3A8A), topLeft = Offset(13f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
        }
        "shrine_miko" -> {
            drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(2f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 2f * pixelSize))
            drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(13f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 2f * pixelSize))
            drawRect(color = Color(0xFFDC2626), topLeft = Offset(2f * pixelSize, 8f * pixelSize), size = Size(pixelSize, 2f * pixelSize))
            drawRect(color = Color(0xFFDC2626), topLeft = Offset(13f * pixelSize, 8f * pixelSize), size = Size(pixelSize, 2f * pixelSize))
        }
        "astronaut" -> {
            drawRect(color = Color(0xFFF8FAFC), topLeft = Offset(2f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
            drawRect(color = Color(0xFFF8FAFC), topLeft = Offset(13f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
            drawRect(color = Color(0xFF38BDF8), topLeft = Offset(7f * pixelSize, 7f * pixelSize), size = Size(2f * pixelSize, pixelSize))
        }
        "samurai" -> {
            drawRect(color = Color(0xFF1E293B), topLeft = Offset(2f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
            drawRect(color = Color(0xFF1E293B), topLeft = Offset(13f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
            drawRect(color = Color(0xFFF59E0B), topLeft = Offset(7f * pixelSize, bellyAccRow * pixelSize), size = Size(2f * pixelSize, pixelSize))
        }
        "phantom_thief" -> {
            drawRect(color = Color(0xFF0F172A), topLeft = Offset(2f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
            drawRect(color = Color(0xFF0F172A), topLeft = Offset(13f * pixelSize, 6f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
            drawRect(color = Color(0xFFEF4444), topLeft = Offset(6f * pixelSize, 8f * pixelSize), size = Size(pixelSize, pixelSize))
        }
    }

    when (equippedHeadwear) {
        "sunglasses" -> {
            val glassRow = 11
            for (c in 3..12) {
                drawRect(color = Color(0xFF0F172A), topLeft = Offset(c * pixelSize, glassRow * pixelSize), size = Size(pixelSize, pixelSize))
            }
            drawRect(color = Color(0xFF38BDF8), topLeft = Offset(4f * pixelSize, glassRow * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFF38BDF8), topLeft = Offset(10f * pixelSize, glassRow * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "flower" -> {
            val flowRow = 14
            drawRect(color = Color(0xFFF472B6), topLeft = Offset(13f * pixelSize, flowRow * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFFDE047), topLeft = Offset(14f * pixelSize, flowRow * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFF472B6), topLeft = Offset(15f * pixelSize, flowRow * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "crown" -> {
            val crownRow = 14
            for (c in 5..10) {
                drawRect(color = Color(0xFFF59E0B), topLeft = Offset(c * pixelSize, crownRow * pixelSize), size = Size(pixelSize, pixelSize))
            }
            drawRect(color = Color(0xFFFDE047), topLeft = Offset(5f * pixelSize, (crownRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFEF4444), topLeft = Offset(8f * pixelSize, (crownRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFFDE047), topLeft = Offset(10f * pixelSize, (crownRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "party_hat" -> {
            drawRect(color = Color(0xFF06B6D4), topLeft = Offset(12f * pixelSize, 13f * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = Color(0xFFEF4444), topLeft = Offset(13f * pixelSize, 14f * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFFDE047), topLeft = Offset(13f * pixelSize, 15f * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "wizard_hat" -> {
            for (c in 11..14) drawRect(color = Color(0xFF312E81), topLeft = Offset(c * pixelSize, 13f * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFF4F46E5), topLeft = Offset(12f * pixelSize, 14f * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = Color(0xFFFBBF24), topLeft = Offset(13f * pixelSize, 15f * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "beret" -> {
            for (c in 5..10) drawRect(color = Color(0xFFDC2626), topLeft = Offset(c * pixelSize, 14f * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFF991B1B), topLeft = Offset(7f * pixelSize, 15f * pixelSize), size = Size(2f * pixelSize, pixelSize))
        }
        "angel_bow" -> {
            drawRect(color = Color(0xFFF472B6), topLeft = Offset(5f * pixelSize, 13f * pixelSize), size = Size(2f * pixelSize, 2f * pixelSize))
            drawRect(color = Color(0xFFFDF2F8), topLeft = Offset(7f * pixelSize, 13f * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = Color(0xFFF472B6), topLeft = Offset(9f * pixelSize, 13f * pixelSize), size = Size(2f * pixelSize, 2f * pixelSize))
        }
        "fox_mask" -> {
            drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(10f * pixelSize, 13f * pixelSize), size = Size(3f * pixelSize, 2f * pixelSize))
            drawRect(color = Color(0xFFEF4444), topLeft = Offset(11f * pixelSize, 13f * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "headphones" -> {
            drawRect(color = Color(0xFF00F3FF), topLeft = Offset(2f * pixelSize, 11f * pixelSize), size = Size(pixelSize, 2f * pixelSize))
            drawRect(color = Color(0xFFFF00E0), topLeft = Offset(13f * pixelSize, 11f * pixelSize), size = Size(pixelSize, 2f * pixelSize))
            for (c in 3..12) drawRect(color = Color(0xFF1E293B), topLeft = Offset(c * pixelSize, 14f * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "chef_hat" -> {
            for (c in 5..10) drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(c * pixelSize, 14f * pixelSize), size = Size(pixelSize, 2f * pixelSize))
        }
    }
}

private fun DrawScope.drawStandardAccessories(
    pixelSize: Float,
    accRow: Int,
    headOffset: Int,
    isFrame0: Boolean,
    equippedAccessory: String?,
    equippedHeadwear: String?
) {
    when (equippedAccessory) {
        "bowtie" -> {
            // Proportioned velvet bowtie neatly framing neck without swallowing whole chest
            val knotSparkle = if (isFrame0) Color(0xFFFDE047) else Color(0xFFFEF08A)
            drawRect(color = Color(0xFFEF4444), topLeft = Offset(5f * pixelSize, accRow * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = Color(0xFF991B1B), topLeft = Offset(7f * pixelSize, accRow * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = Color(0xFFEF4444), topLeft = Offset(9f * pixelSize, accRow * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = Color(0xFFDC2626), topLeft = Offset(5f * pixelSize, (accRow + 1) * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = knotSparkle, topLeft = Offset(7f * pixelSize, (accRow + 1) * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = Color(0xFFDC2626), topLeft = Offset(9f * pixelSize, (accRow + 1) * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = Color(0xFFB91C1C), topLeft = Offset(6f * pixelSize, (accRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFB91C1C), topLeft = Offset(9f * pixelSize, (accRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "scarf" -> {
            for (c in 5..10) {
                val scarfColor = if (c % 2 == 0) Color(0xFFEA580C) else Color(0xFFFEF08A)
                drawRect(color = scarfColor, topLeft = Offset(c * pixelSize, accRow * pixelSize), size = Size(pixelSize, pixelSize))
            }
            val scarfTailC = if (isFrame0) 9f else 10f
            drawRect(color = Color(0xFFEA580C), topLeft = Offset(scarfTailC * pixelSize, (accRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFFEF08A), topLeft = Offset(scarfTailC * pixelSize, (accRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "bell" -> {
            val bellShift = if (isFrame0) 0f else 0.5f
            for (c in 5..10) {
                drawRect(color = Color(0xFFDC2626), topLeft = Offset(c * pixelSize, accRow * pixelSize), size = Size(pixelSize, pixelSize))
            }
            drawRect(color = Color(0xFFFACC15), topLeft = Offset((7f + bellShift) * pixelSize, (accRow + 1) * pixelSize), size = Size(2f * pixelSize, pixelSize))
            if (!isFrame0) {
                drawRect(color = Color(0xFFFEF08A), topLeft = Offset(8f * pixelSize, (accRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            }
        }
        "backpack" -> {
            // Connected shoulder straps + sculpted leather pack with tan top flap and gold buckle
            val buckleGlint = if (isFrame0) Color(0xFFFBBF24) else Color(0xFFFEF08A)
            drawRect(color = Color(0xFF92400E), topLeft = Offset(5f * pixelSize, accRow * pixelSize), size = Size(pixelSize, 2f * pixelSize))
            drawRect(color = Color(0xFF92400E), topLeft = Offset(10f * pixelSize, accRow * pixelSize), size = Size(pixelSize, 2f * pixelSize))
            drawRect(color = Color(0xFFB45309), topLeft = Offset(11f * pixelSize, accRow * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = Color(0xFF78350F), topLeft = Offset(11f * pixelSize, (accRow + 1) * pixelSize), size = Size(3f * pixelSize, 2f * pixelSize))
            drawRect(color = Color(0xFF92400E), topLeft = Offset(12f * pixelSize, (accRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = buckleGlint, topLeft = Offset(12f * pixelSize, (accRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "lantern_charm" -> {
            for (c in 5..10) {
                val ropeColor = if (c % 2 == 0) Color(0xFFEF4444) else Color(0xFFFFFFFF)
                drawRect(color = ropeColor, topLeft = Offset(c * pixelSize, accRow * pixelSize), size = Size(pixelSize, pixelSize))
            }
            val sway = if (isFrame0) 0f else 0.5f
            drawRect(color = Color(0xFFFBBF24), topLeft = Offset((7f + sway) * pixelSize, (accRow + 1) * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = Color(0xFFDC2626), topLeft = Offset((7f + sway) * pixelSize, (accRow + 2) * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = Color(0xFFFEF08A), topLeft = Offset((7.5f + sway) * pixelSize, (accRow + 3) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "cape_starlight" -> {
            val claspColor = if (isFrame0) Color(0xFFFDE047) else Color(0xFFFEF9C3)
            for (c in 4..11) {
                drawRect(color = Color(0xFF1E1B4B), topLeft = Offset(c * pixelSize, accRow * pixelSize), size = Size(pixelSize, pixelSize))
            }
            drawRect(color = claspColor, topLeft = Offset(7f * pixelSize, accRow * pixelSize), size = Size(2f * pixelSize, pixelSize))
            for (r in (accRow + 1)..(accRow + 3)) {
                if (r in 0..15) {
                    drawRect(color = Color(0xFF312E81), topLeft = Offset(4f * pixelSize, r * pixelSize), size = Size(pixelSize, pixelSize))
                    drawRect(color = Color(0xFF312E81), topLeft = Offset(11f * pixelSize, r * pixelSize), size = Size(pixelSize, pixelSize))
                }
            }
            drawRect(color = if (isFrame0) Color(0xFF38BDF8) else Color(0xFFFDE047), topLeft = Offset(4f * pixelSize, (accRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = if (isFrame0) Color(0xFFFDE047) else Color(0xFF38BDF8), topLeft = Offset(11f * pixelSize, (accRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "peter_pan" -> {
            // Tailored green woodland tunic with V-neck collar, leather belt & brass buckle
            for (r in accRow..(accRow + 3)) {
                if (r in 0..15) {
                    val colRange = if (r == accRow + 1 || r == accRow + 2) 4..11 else 5..10
                    for (c in colRange) {
                        val tunicColor = when {
                            r == accRow && (c == 7 || c == 8) -> Color(0xFFF8FAFC)
                            r == accRow -> Color(0xFF15803D)
                            r == accRow + 2 && (c == 7 || c == 8) -> Color(0xFFFBBF24)
                            r == accRow + 2 -> Color(0xFF78350F)
                            c == 4 || c == 11 -> Color(0xFF15803D)
                            else -> Color(0xFF16A34A)
                        }
                        drawRect(color = tunicColor, topLeft = Offset(c * pixelSize, r * pixelSize), size = Size(pixelSize, pixelSize))
                    }
                }
            }
            if (equippedHeadwear == null) {
                val featherGlint = if (isFrame0) Color(0xFFF87171) else Color(0xFFEF4444)
                drawRect(color = featherGlint, topLeft = Offset(9f * pixelSize, (0 + headOffset) * pixelSize), size = Size(2f * pixelSize, pixelSize))
                drawRect(color = Color(0xFFDC2626), topLeft = Offset(9f * pixelSize, (1 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = Color(0xFF15803D), topLeft = Offset(6f * pixelSize, (1 + headOffset) * pixelSize), size = Size(3f * pixelSize, pixelSize))
                for (c in 5..9) {
                    drawRect(color = Color(0xFF16A34A), topLeft = Offset(c * pixelSize, (2 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                }
                for (c in 4..10) {
                    drawRect(color = Color(0xFF22C55E), topLeft = Offset(c * pixelSize, (3 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                }
            }
        }
        "detective" -> {
            // Sherlock tailored camel trench coat, dark lapels, white collar, belt & deerstalker cap
            val buckleGlint = if (isFrame0) Color(0xFFFBBF24) else Color(0xFFFEF08A)
            for (r in accRow..(accRow + 3)) {
                if (r in 0..15) {
                    val colRange = if (r == accRow + 1 || r == accRow + 2) 4..11 else 5..10
                    for (c in colRange) {
                        val coatColor = when {
                            r == accRow && (c == 7 || c == 8) -> Color(0xFFF8FAFC)
                            r == accRow && (c == 6 || c == 9) -> Color(0xFF78350F)
                            r == accRow -> Color(0xFFB45309)
                            r == accRow + 1 && (c == 7 || c == 8) -> Color(0xFF78350F)
                            r == accRow + 2 && (c == 7 || c == 8) -> buckleGlint
                            r == accRow + 2 -> Color(0xFF78350F)
                            c == 4 || c == 11 -> Color(0xFF92400E)
                            else -> Color(0xFFD97706)
                        }
                        drawRect(color = coatColor, topLeft = Offset(c * pixelSize, r * pixelSize), size = Size(pixelSize, pixelSize))
                    }
                }
            }
            if (equippedHeadwear == null) {
                // Classic Sherlock deerstalker cap
                for (c in 5..10) {
                    val crown = if (c % 2 == 0) Color(0xFF92400E) else Color(0xFFB45309)
                    drawRect(color = crown, topLeft = Offset(c * pixelSize, (1 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                }
                for (c in 4..11) {
                    val band = if (c in 6..9) Color(0xFF78350F) else Color(0xFFD97706)
                    drawRect(color = band, topLeft = Offset(c * pixelSize, (2 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                }
                drawRect(color = Color(0xFF78350F), topLeft = Offset(3f * pixelSize, (3 + headOffset) * pixelSize), size = Size(3f * pixelSize, pixelSize))
                drawRect(color = Color(0xFF78350F), topLeft = Offset(10f * pixelSize, (3 + headOffset) * pixelSize), size = Size(3f * pixelSize, pixelSize))
            }
        }
        "king_robe" -> {
            // Royal crimson velvet mantle with spotted ermine fur collar & open gold-trimmed tunic
            val claspGlint = if (isFrame0) Color(0xFFFBBF24) else Color(0xFFFEF08A)
            for (c in 5..10) {
                val ermineColor = if (c == 6 || c == 9) Color(0xFF334155) else Color(0xFFF8FAFC)
                drawRect(color = ermineColor, topLeft = Offset(c * pixelSize, accRow * pixelSize), size = Size(pixelSize, pixelSize))
            }
            for (r in (accRow + 1)..(accRow + 3)) {
                if (r in 0..15) {
                    val colRange = if (r == accRow + 1 || r == accRow + 2) 4..11 else 5..10
                    for (c in colRange) {
                        val robeColor = when {
                            r == accRow + 1 && (c == 7 || c == 8) -> claspGlint
                            c == 7 || c == 8 -> Color(0xFFFEF3C7)
                            c == 4 || c == 11 -> Color(0xFF7F1D1D)
                            else -> Color(0xFFB91C1C)
                        }
                        drawRect(color = robeColor, topLeft = Offset(c * pixelSize, r * pixelSize), size = Size(pixelSize, pixelSize))
                    }
                }
            }
        }
        "kimono" -> {
            // Authentic Y-lapel kimono with white haneri collar, navy sleeves & crimson obi sash
            val obiGold = if (isFrame0) Color(0xFFFDE047) else Color(0xFFFBBF24)
            for (r in accRow..(accRow + 3)) {
                if (r in 0..15) {
                    val colRange = if (r == accRow + 1 || r == accRow + 2) 4..11 else 5..10
                    for (c in colRange) {
                        val kColor = when {
                            r == accRow && (c == 6 || c == 9) -> Color(0xFFFFFFFF)
                            r == accRow && (c == 7 || c == 8) -> Color(0xFFCBD5E1)
                            r == accRow + 1 && (c == 7 || c == 8) -> Color(0xFFFFFFFF)
                            r == accRow + 2 && c in 5..10 -> if (c == 7 || c == 8) obiGold else Color(0xFFEF4444)
                            c == 4 || c == 11 -> Color(0xFF172554)
                            else -> Color(0xFF1E3A8A)
                        }
                        drawRect(color = kColor, topLeft = Offset(c * pixelSize, r * pixelSize), size = Size(pixelSize, pixelSize))
                    }
                }
            }
        }
        "shrine_miko" -> {
            // Tapered white chihaya top with red collar ties & pleated crimson hakama skirt
            val bowGlint = if (isFrame0) Color(0xFFFDE047) else Color(0xFFFBBF24)
            for (r in accRow..(accRow + 3)) {
                if (r in 0..15) {
                    val colRange = if (r == accRow + 1 || r == accRow + 2) 4..11 else 5..10
                    for (c in colRange) {
                        val mikoColor = when {
                            r == accRow && (c == 7 || c == 8) -> Color(0xFFEF4444)
                            r <= accRow + 1 -> if (c == 4 || c == 11) Color(0xFFE2E8F0) else Color(0xFFFFFFFF)
                            r == accRow + 2 && (c == 7 || c == 8) -> bowGlint
                            else -> if (c % 2 == 0) Color(0xFFDC2626) else Color(0xFF991B1B)
                        }
                        drawRect(color = mikoColor, topLeft = Offset(c * pixelSize, r * pixelSize), size = Size(pixelSize, pixelSize))
                    }
                }
            }
            if (equippedHeadwear == null) {
                drawRect(color = Color(0xFFDC2626), topLeft = Offset(6f * pixelSize, (2 + headOffset) * pixelSize), size = Size(4f * pixelSize, pixelSize))
                drawRect(color = bowGlint, topLeft = Offset(7f * pixelSize, (2 + headOffset) * pixelSize), size = Size(2f * pixelSize, pixelSize))
                drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(5f * pixelSize, (3 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(10f * pixelSize, (3 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
            }
        }
        "astronaut" -> {
            // Contoured EVA space suit + rounded domed glass bubble helmet
            val ledColor = if (isFrame0) Color(0xFF38BDF8) else Color(0xFF22C55E)
            for (r in accRow..(accRow + 3)) {
                if (r in 0..15) {
                    val colRange = if (r == accRow + 1 || r == accRow + 2) 4..11 else 5..10
                    for (c in colRange) {
                        val suitColor = when {
                            r == accRow -> Color(0xFF94A3B8)
                            r == accRow + 1 && c in 6..9 -> if (c == 7) ledColor else if (c == 8) Color(0xFFEF4444) else Color(0xFF334155)
                            r == accRow + 2 && (c == 7 || c == 8) -> Color(0xFF64748B)
                            c == 4 || c == 11 -> Color(0xFFE2E8F0)
                            else -> Color(0xFFF8FAFC)
                        }
                        drawRect(color = suitColor, topLeft = Offset(c * pixelSize, r * pixelSize), size = Size(pixelSize, pixelSize))
                    }
                }
            }
            if (equippedHeadwear == null) {
                // Rounded bubble dome outline curving cleanly around the ears
                val rimCyan = Color(0xFF38BDF8)
                val glassTint = Color(0xFF7DD3FC).copy(alpha = 0.25f)
                val highlight = Color.White.copy(alpha = 0.78f)
                drawRect(color = rimCyan, topLeft = Offset(5f * pixelSize, (0 + headOffset) * pixelSize), size = Size(6f * pixelSize, pixelSize))
                drawRect(color = rimCyan, topLeft = Offset(3f * pixelSize, (1 + headOffset) * pixelSize), size = Size(2f * pixelSize, pixelSize))
                drawRect(color = rimCyan, topLeft = Offset(11f * pixelSize, (1 + headOffset) * pixelSize), size = Size(2f * pixelSize, pixelSize))
                drawRect(color = rimCyan, topLeft = Offset(2f * pixelSize, (2 + headOffset) * pixelSize), size = Size(pixelSize, 2f * pixelSize))
                drawRect(color = rimCyan, topLeft = Offset(13f * pixelSize, (2 + headOffset) * pixelSize), size = Size(pixelSize, 2f * pixelSize))
                for (r in 4..7) {
                    drawRect(color = rimCyan, topLeft = Offset(1f * pixelSize, (r + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                    drawRect(color = rimCyan, topLeft = Offset(14f * pixelSize, (r + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                }
                drawRect(color = rimCyan, topLeft = Offset(2f * pixelSize, (8 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = rimCyan, topLeft = Offset(13f * pixelSize, (8 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = rimCyan, topLeft = Offset(3f * pixelSize, (9 + headOffset) * pixelSize), size = Size(2f * pixelSize, pixelSize))
                drawRect(color = rimCyan, topLeft = Offset(11f * pixelSize, (9 + headOffset) * pixelSize), size = Size(2f * pixelSize, pixelSize))
                // Soft visor reflection across upper-left curve
                drawRect(color = glassTint, topLeft = Offset(4f * pixelSize, (1 + headOffset) * pixelSize), size = Size(8f * pixelSize, pixelSize))
                drawRect(color = highlight, topLeft = Offset(3f * pixelSize, (2 + headOffset) * pixelSize), size = Size(2f * pixelSize, pixelSize))
                drawRect(color = highlight, topLeft = Offset(2f * pixelSize, (3 + headOffset) * pixelSize), size = Size(pixelSize, 2f * pixelSize))
            }
        }
        "samurai" -> {
            val goldCrest = if (isFrame0) Color(0xFFFACC15) else Color(0xFFFEF08A)
            for (r in accRow..(accRow + 3)) {
                if (r in 0..15) {
                    val colRange = if (r == accRow + 1 || r == accRow + 2) 4..11 else 5..10
                    for (c in colRange) {
                        val armorColor = when {
                            r == accRow -> Color(0xFF991B1B)
                            c == 7 || c == 8 -> goldCrest
                            c == 4 || c == 11 -> Color(0xFF0F172A)
                            r % 2 == 0 -> Color(0xFF1E293B)
                            else -> Color(0xFF334155)
                        }
                        drawRect(color = armorColor, topLeft = Offset(c * pixelSize, r * pixelSize), size = Size(pixelSize, pixelSize))
                    }
                }
            }
            if (equippedHeadwear == null) {
                drawRect(color = goldCrest, topLeft = Offset(5f * pixelSize, (0 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = goldCrest, topLeft = Offset(10f * pixelSize, (0 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = goldCrest, topLeft = Offset(6f * pixelSize, (1 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = goldCrest, topLeft = Offset(9f * pixelSize, (1 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                for (c in 5..10) {
                    drawRect(color = Color(0xFF1E293B), topLeft = Offset(c * pixelSize, (2 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                }
                for (c in 3..12) {
                    val brimColor = if (c == 7 || c == 8) goldCrest else Color(0xFF0F172A)
                    drawRect(color = brimColor, topLeft = Offset(c * pixelSize, (3 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                }
            }
        }
        "phantom_thief" -> {
            // Tailored tuxedo with crisp V-front dress shirt, scarlet rose & shaped top hat
            val roseColor = if (isFrame0) Color(0xFFEF4444) else Color(0xFFF43F5E)
            for (r in accRow..(accRow + 3)) {
                if (r in 0..15) {
                    val colRange = if (r == accRow + 1 || r == accRow + 2) 4..11 else 5..10
                    for (c in colRange) {
                        val tuxColor = when {
                            r == accRow && c in 6..9 -> Color(0xFFFFFFFF)
                            r == accRow + 1 && (c == 7 || c == 8) -> Color(0xFFFFFFFF)
                            r == accRow + 2 && (c == 7 || c == 8) -> Color(0xFF334155)
                            c == 4 || c == 11 -> Color(0xFF020617)
                            else -> Color(0xFF0F172A)
                        }
                        drawRect(color = tuxColor, topLeft = Offset(c * pixelSize, r * pixelSize), size = Size(pixelSize, pixelSize))
                    }
                }
            }
            drawRect(color = roseColor, topLeft = Offset(5f * pixelSize, (accRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            if (equippedHeadwear == null) {
                for (c in 6..9) {
                    drawRect(color = Color(0xFF0F172A), topLeft = Offset(c * pixelSize, (-1 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                    drawRect(color = Color(0xFF1E293B), topLeft = Offset(c * pixelSize, (0 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                    drawRect(color = Color(0xFF0F172A), topLeft = Offset(c * pixelSize, (1 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                    drawRect(color = Color(0xFFEF4444), topLeft = Offset(c * pixelSize, (2 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                }
                for (c in 4..11) {
                    drawRect(color = Color(0xFF1E293B), topLeft = Offset(c * pixelSize, (3 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                }
                // Sleek winged white domino mask leaving crisp eye slits
                drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(3f * pixelSize, (7 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(5f * pixelSize, (7 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(10f * pixelSize, (7 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(12f * pixelSize, (7 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = Color(0xFF0F172A), topLeft = Offset(4f * pixelSize, (7 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = Color(0xFF0F172A), topLeft = Offset(11f * pixelSize, (7 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
            }
        }
    }
}

private fun DrawScope.drawStandardHeadwear(
    pixelSize: Float,
    headOffset: Int,
    isFrame0: Boolean,
    equippedHeadwear: String?
) {
    when (equippedHeadwear) {
        "wizard_hat" -> {
            val starColor = if (isFrame0) Color(0xFFFBBF24) else Color(0xFFFEF08A)
            drawRect(color = starColor, topLeft = Offset(7f * pixelSize, (0 + headOffset) * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = Color(0xFF6366F1), topLeft = Offset(7f * pixelSize, (1 + headOffset) * pixelSize), size = Size(2f * pixelSize, pixelSize))
            for (c in 6..9) {
                drawRect(color = Color(0xFF4F46E5), topLeft = Offset(c * pixelSize, (2 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
            }
            drawRect(color = starColor, topLeft = Offset(7f * pixelSize, (2 + headOffset) * pixelSize), size = Size(2f * pixelSize, pixelSize))
            for (c in 4..11) {
                drawRect(color = Color(0xFF312E81), topLeft = Offset(c * pixelSize, (3 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
            }
            if (!isFrame0) {
                drawRect(color = Color(0xFFFEF08A), topLeft = Offset(9f * pixelSize, (0 + headOffset) * pixelSize), size = Size(pixelSize, pixelSize))
            }
        }
        "sunglasses" -> {
            val glassRow = 7 + headOffset
            for (c in 3..12) {
                drawRect(color = Color(0xFF0F172A), topLeft = Offset(c * pixelSize, glassRow * pixelSize), size = Size(pixelSize, pixelSize))
            }
            val relectC1 = if (isFrame0) 4f else 5f
            val relectC2 = if (isFrame0) 10f else 11f
            drawRect(color = Color(0xFF38BDF8), topLeft = Offset(relectC1 * pixelSize, glassRow * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFF38BDF8), topLeft = Offset(relectC2 * pixelSize, glassRow * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "flower" -> {
            // 5-pixel blooming sakura flower + fresh leaf nestled by right ear
            val flowRow = 1 + headOffset
            val petal = if (isFrame0) Color(0xFFF472B6) else Color(0xFFFDA4AF)
            val center = Color(0xFFFDE047)
            drawRect(color = petal, topLeft = Offset(11f * pixelSize, flowRow * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = petal, topLeft = Offset(10f * pixelSize, (flowRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = center, topLeft = Offset(11f * pixelSize, (flowRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = petal, topLeft = Offset(12f * pixelSize, (flowRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = petal, topLeft = Offset(11f * pixelSize, (flowRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFF22C55E), topLeft = Offset(13f * pixelSize, (flowRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFF16A34A), topLeft = Offset(13f * pixelSize, (flowRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "crown" -> {
            val crownRow = 1 + headOffset
            val gemGlint = if (isFrame0) Color(0xFFEF4444) else Color(0xFFFEF08A)
            drawRect(color = Color(0xFFFDE047), topLeft = Offset(5f * pixelSize, crownRow * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = gemGlint, topLeft = Offset(8f * pixelSize, crownRow * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFFDE047), topLeft = Offset(10f * pixelSize, crownRow * pixelSize), size = Size(pixelSize, pixelSize))
            for (c in 5..10) {
                drawRect(color = Color(0xFFF59E0B), topLeft = Offset(c * pixelSize, (crownRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            }
        }
        "party_hat" -> {
            // Striped festive cone hat with bouncing gold pom-pom & ruffled trim
            val partyRow = -1 + headOffset
            val pomColor = if (isFrame0) Color(0xFFFDE047) else Color(0xFFFFFFFF)
            drawRect(color = pomColor, topLeft = Offset(8f * pixelSize, partyRow * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFEC4899), topLeft = Offset(8f * pixelSize, (partyRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFF06B6D4), topLeft = Offset(7f * pixelSize, (partyRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFFDE047), topLeft = Offset(8f * pixelSize, (partyRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFF06B6D4), topLeft = Offset(9f * pixelSize, (partyRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFF43F5E), topLeft = Offset(6f * pixelSize, (partyRow + 3) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFFDE047), topLeft = Offset(7f * pixelSize, (partyRow + 3) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFF8B5CF6), topLeft = Offset(8f * pixelSize, (partyRow + 3) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFFDE047), topLeft = Offset(9f * pixelSize, (partyRow + 3) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFF06B6D4), topLeft = Offset(10f * pixelSize, (partyRow + 3) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "beret" -> {
            // Asymmetrically tilted French artist beret with stem & dark band
            val beretRow = 0 + headOffset
            drawRect(color = Color(0xFF7F1D1D), topLeft = Offset(6f * pixelSize, beretRow * pixelSize), size = Size(pixelSize, pixelSize))
            for (c in 4..9) {
                val topColor = if (c == 5 || c == 6) Color(0xFFF87171) else Color(0xFFDC2626)
                drawRect(color = topColor, topLeft = Offset(c * pixelSize, (beretRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            }
            for (c in 3..10) {
                drawRect(color = Color(0xFFEF4444), topLeft = Offset(c * pixelSize, (beretRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
            }
            for (c in 4..9) {
                drawRect(color = Color(0xFF991B1B), topLeft = Offset(c * pixelSize, (beretRow + 3) * pixelSize), size = Size(pixelSize, pixelSize))
            }
        }
        "angel_bow" -> {
            // Sculpted pinched ribbon bow with tall outer loops, narrow center knot & trailing tips
            val bowRow = 1 + headOffset
            val pearlColor = if (isFrame0) Color(0xFFFFFFFF) else Color(0xFFFEF08A)
            // Outer tall loops (3 px high)
            drawRect(color = Color(0xFFEC4899), topLeft = Offset(4f * pixelSize, bowRow * pixelSize), size = Size(2f * pixelSize, 3f * pixelSize))
            drawRect(color = Color(0xFFF472B6), topLeft = Offset(4f * pixelSize, bowRow * pixelSize), size = Size(pixelSize, 2f * pixelSize))
            drawRect(color = Color(0xFFEC4899), topLeft = Offset(10f * pixelSize, bowRow * pixelSize), size = Size(2f * pixelSize, 3f * pixelSize))
            drawRect(color = Color(0xFFF472B6), topLeft = Offset(11f * pixelSize, bowRow * pixelSize), size = Size(pixelSize, 2f * pixelSize))
            // Pinched inner shoulders (1 px high at center row)
            drawRect(color = Color(0xFFDB2777), topLeft = Offset(6f * pixelSize, (bowRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFDB2777), topLeft = Offset(9f * pixelSize, (bowRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            // Pearl center knot
            drawRect(color = pearlColor, topLeft = Offset(7f * pixelSize, (bowRow + 1) * pixelSize), size = Size(2f * pixelSize, pixelSize))
            // Subtle lower ribbon tails
            drawRect(color = Color(0xFFBE185D), topLeft = Offset(6f * pixelSize, (bowRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFBE185D), topLeft = Offset(9f * pixelSize, (bowRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "fox_mask" -> {
            val maskRow = 1 + headOffset
            val sway = if (isFrame0) 0f else 0.5f
            drawRect(color = Color(0xFFFFFFFF), topLeft = Offset((10f + sway) * pixelSize, maskRow * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFFFFFFF), topLeft = Offset((12f + sway) * pixelSize, maskRow * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFFFFFFF), topLeft = Offset((10f + sway) * pixelSize, (maskRow + 1) * pixelSize), size = Size(3f * pixelSize, 2f * pixelSize))
            drawRect(color = Color(0xFFEF4444), topLeft = Offset((10f + sway) * pixelSize, (maskRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFFEF4444), topLeft = Offset((12f + sway) * pixelSize, (maskRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = Color(0xFF0F172A), topLeft = Offset((11f + sway) * pixelSize, (maskRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "headphones" -> {
            val bandRow = 2 + headOffset
            val neonL = if (isFrame0) Color(0xFF00F3FF) else Color(0xFFFF00E0)
            val neonR = if (isFrame0) Color(0xFFFF00E0) else Color(0xFF00F3FF)
            for (c in 3..12) {
                drawRect(color = Color(0xFF1E293B), topLeft = Offset(c * pixelSize, bandRow * pixelSize), size = Size(pixelSize, pixelSize))
            }
            for (r in (bandRow + 1)..(bandRow + 3)) {
                drawRect(color = Color(0xFF334155), topLeft = Offset(2f * pixelSize, r * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = Color(0xFF334155), topLeft = Offset(13f * pixelSize, r * pixelSize), size = Size(pixelSize, pixelSize))
            }
            drawRect(color = Color(0xFF0F172A), topLeft = Offset(1f * pixelSize, (5 + headOffset) * pixelSize), size = Size(2f * pixelSize, 3f * pixelSize))
            drawRect(color = neonL, topLeft = Offset(1f * pixelSize, (6 + headOffset) * pixelSize), size = Size(pixelSize, 2f * pixelSize))
            drawRect(color = Color(0xFF0F172A), topLeft = Offset(13f * pixelSize, (5 + headOffset) * pixelSize), size = Size(2f * pixelSize, 3f * pixelSize))
            drawRect(color = neonR, topLeft = Offset(14f * pixelSize, (6 + headOffset) * pixelSize), size = Size(pixelSize, 2f * pixelSize))
        }
        "chef_hat" -> {
            // Sculpted puffed mushroom-cloud French toque narrowing cleanly into headband
            val chefRow = -2 + headOffset
            for (c in 6..9) {
                drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(c * pixelSize, chefRow * pixelSize), size = Size(pixelSize, pixelSize))
            }
            for (c in 4..11) {
                val puffShade = if (c == 4 || c == 11) Color(0xFFF1F5F9) else if (c == 6 || c == 9) Color(0xFFE2E8F0) else Color(0xFFFFFFFF)
                drawRect(color = puffShade, topLeft = Offset(c * pixelSize, (chefRow + 1) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = puffShade, topLeft = Offset(c * pixelSize, (chefRow + 2) * pixelSize), size = Size(pixelSize, pixelSize))
            }
            for (c in 5..10) {
                drawRect(color = Color(0xFFF8FAFC), topLeft = Offset(c * pixelSize, (chefRow + 3) * pixelSize), size = Size(pixelSize, pixelSize))
                drawRect(color = Color(0xFFCBD5E1), topLeft = Offset(c * pixelSize, (chefRow + 4) * pixelSize), size = Size(pixelSize, pixelSize))
            }
        }
    }
}

internal const val SNOW_SPLASH_DURATION_MS = 520L

internal fun createSnowSplashBurst(nowMs: Long): List<SnowSplashParticle> = listOf(
    // Left-scattering pure white pixel snow chunks
    SnowSplashParticle(nowMs + 1L, vx = -15.5f, vy = -17.5f, startOffsetX = 5.5f, startOffsetY = 11.2f, sizePixels = 1.25f, startTimeMs = nowMs),
    SnowSplashParticle(nowMs + 2L, vx = -12.0f, vy = -21.0f, startOffsetX = 6.2f, startOffsetY = 10.6f, sizePixels = 1.0f, startTimeMs = nowMs),
    SnowSplashParticle(nowMs + 3L, vx = -8.5f, vy = -14.5f, startOffsetX = 5.0f, startOffsetY = 12.0f, sizePixels = 1.35f, startTimeMs = nowMs),
    SnowSplashParticle(nowMs + 4L, vx = -18.0f, vy = -12.0f, startOffsetX = 4.6f, startOffsetY = 11.6f, sizePixels = 0.9f, startTimeMs = nowMs),
    // Right-scattering pure white pixel snow chunks
    SnowSplashParticle(nowMs + 5L, vx = 15.5f, vy = -17.5f, startOffsetX = 9.5f, startOffsetY = 11.2f, sizePixels = 1.25f, startTimeMs = nowMs),
    SnowSplashParticle(nowMs + 6L, vx = 12.0f, vy = -21.0f, startOffsetX = 8.8f, startOffsetY = 10.6f, sizePixels = 1.0f, startTimeMs = nowMs),
    SnowSplashParticle(nowMs + 7L, vx = 8.5f, vy = -14.5f, startOffsetX = 10.0f, startOffsetY = 12.0f, sizePixels = 1.35f, startTimeMs = nowMs),
    SnowSplashParticle(nowMs + 8L, vx = 18.0f, vy = -12.0f, startOffsetX = 10.4f, startOffsetY = 11.6f, sizePixels = 0.9f, startTimeMs = nowMs)
)

internal fun computeSnowSplashAlpha(elapsedMs: Long): Float {
    if (elapsedMs < 0L || elapsedMs >= SNOW_SPLASH_DURATION_MS) return 0f
    val progress = elapsedMs.toFloat() / SNOW_SPLASH_DURATION_MS.toFloat()
    return if (progress <= 0.55f) 1f else (1f - (progress - 0.55f) / 0.45f).coerceIn(0f, 1f)
}

internal fun DrawScope.drawSnowSplashParticles(
    particles: List<SnowSplashParticle>,
    pixelSize: Float,
    originX: Float,
    originY: Float,
    nowMs: Long
) {
    if (particles.isEmpty()) return
    val gravity = 58f
    for (p in particles) {
        val elapsedMs = nowMs - p.startTimeMs
        val alpha = computeSnowSplashAlpha(elapsedMs)
        if (alpha <= 0f) continue

        val t = elapsedMs.toFloat() / 1000f
        val gx = p.startOffsetX + p.vx * t
        val gy = (p.startOffsetY + p.vy * t + 0.5f * gravity * t * t).coerceAtMost(14.5f)
        val blockSize = p.sizePixels * pixelSize

        drawRect(
            color = Color.White.copy(alpha = alpha),
            topLeft = Offset(originX + gx * pixelSize, originY + gy * pixelSize),
            size = Size(blockSize, blockSize)
        )
    }
}
