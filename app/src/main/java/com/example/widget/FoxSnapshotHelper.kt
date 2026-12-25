package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.LinearGradient
import android.graphics.Shader
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.example.pet.PetShopManager
import com.example.ui.pet.FoxState
import com.example.ui.pet.drawTamagotchiExactPixelFox
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin

/**
 * Helper to render the pixel fox into a Bitmap for the widget
 */
object FoxSnapshotHelper {

    private const val GRID_SIZE = 16
    private const val BITMAP_SIZE = 512 // Ultra-HD 512x512 crisp resolution for retina phone screens

    fun updateSnapshot(context: Context, shopManager: PetShopManager) {
        val fur = shopManager.equippedFur.value
        val borderId = shopManager.equippedWidgetBorder.value
        val borderThicknessLevel = shopManager.widgetBorderThickness.value
        val borderColors = PetShopManager.resolveWidgetBorderArgbColors(borderId, fur)

        val bgId = shopManager.equippedWidgetBg.value
        val bgBitmap0 = renderBackground(bgId, borderColors, borderThicknessLevel, 0)
        val bgBitmap1 = renderBackground(bgId, borderColors, borderThicknessLevel, 1)
        val bgBitmap2 = renderBackground(bgId, borderColors, borderThicknessLevel, 2)
        val bgBitmap3 = renderBackground(bgId, borderColors, borderThicknessLevel, 3)

        val headwear = shopManager.equippedHeadwear.value
        val accessory = shopManager.equippedAccessory.value
        val legendary = shopManager.equippedLegendary.value
        val pets = shopManager.equippedPets.value
        val pet = shopManager.equippedPet.value
        val pose = shopManager.equippedPose.value

        val spriteBitmap0 = renderFox(headwear, accessory, fur, legendary, pet, pets, pose, 0)
        val spriteBitmap1 = renderFox(headwear, accessory, fur, legendary, pet, pets, pose, 1)
        val spriteBitmap2 = renderFox(headwear, accessory, fur, legendary, pet, pets, pose, 2)
        val spriteBitmap3 = renderFox(headwear, accessory, fur, legendary, pet, pets, pose, 3)
        
        saveBitmap(context, bgBitmap0, "fox_bg_0.png")
        saveBitmap(context, bgBitmap1, "fox_bg_1.png")
        saveBitmap(context, bgBitmap2, "fox_bg_2.png")
        saveBitmap(context, bgBitmap3, "fox_bg_3.png")
        saveBitmap(context, bgBitmap0, "fox_bg.png")

        saveBitmap(context, spriteBitmap0, "fox_sprite_0.png")
        saveBitmap(context, spriteBitmap1, "fox_sprite_1.png")
        saveBitmap(context, spriteBitmap2, "fox_sprite_2.png")
        saveBitmap(context, spriteBitmap3, "fox_sprite_3.png")
        saveBitmap(context, spriteBitmap0, "fox_sprite.png")
    }

    private fun renderBackground(
        bgId: String,
        borderColors: IntArray,
        borderThicknessLevel: Int = PetShopManager.DEFAULT_WIDGET_BORDER_THICKNESS,
        frame: Int = 0
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(BITMAP_SIZE, BITMAP_SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Clear canvas with full transparency so no pixels exist outside outer rounded rect
        canvas.drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)

        val borderRatio = PetShopManager.computeWidgetBorderRatio(borderThicknessLevel)
        val borderThickness = BITMAP_SIZE * borderRatio
        val outerRadius = BITMAP_SIZE * 0.18f // ~92px squircle corner radius
        val outerRect = RectF(0f, 0f, BITMAP_SIZE.toFloat(), BITMAP_SIZE.toFloat())

        if (borderThickness > 0f) {
            // 1. Draw solid or gradient outer border fill covering exact perimeter
            paint.style = Paint.Style.FILL
            if (borderColors.size > 1) {
                paint.shader = LinearGradient(
                    0f, 0f, BITMAP_SIZE.toFloat(), BITMAP_SIZE.toFloat(),
                    borderColors, null, Shader.TileMode.CLAMP
                )
            } else {
                paint.color = borderColors.firstOrNull() ?: 0xFFFF7700.toInt()
            }
            canvas.drawRoundRect(outerRect, outerRadius, outerRadius, paint)
            paint.shader = null
        }

        // 2. Draw background fill inside inner bounds (100% flush with inner border, 0 gap!)
        val innerRect = RectF(
            borderThickness,
            borderThickness,
            BITMAP_SIZE.toFloat() - borderThickness,
            BITMAP_SIZE.toFloat() - borderThickness
        )
        val innerRadius = (outerRadius - borderThickness).coerceAtLeast(0f)
        val innerPath = android.graphics.Path().apply {
            addRoundRect(innerRect, innerRadius, innerRadius, android.graphics.Path.Direction.CW)
        }

        canvas.save()
        canvas.clipPath(innerPath)
        drawBackground(canvas, bgId, BITMAP_SIZE.toFloat(), frame)
        canvas.restore()

        // 3. Premium Sleek Inner Rim Accent (Subtle Light Highlight for 3D metallic/glass bezel finish)
        if (borderThickness > 0f) {
            val primaryBorder = borderColors.firstOrNull() ?: 0xFFFF7700.toInt()
            val highlightStroke = (BITMAP_SIZE * 0.005f).coerceAtMost(borderThickness * 0.42f)
            val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = highlightStroke
                color = lightenColor(primaryBorder, 1.35f)
            }
            val innerRimRect = RectF(
                borderThickness * 0.6f,
                borderThickness * 0.6f,
                BITMAP_SIZE.toFloat() - (borderThickness * 0.6f),
                BITMAP_SIZE.toFloat() - (borderThickness * 0.6f)
            )
            val innerRimRadius = (outerRadius - borderThickness * 0.6f).coerceAtLeast(0f)
            canvas.drawRoundRect(innerRimRect, innerRimRadius, innerRimRadius, highlightPaint)
        }

        return bitmap
    }

    private fun lightenColor(color: Int, factor: Float): Int {
        val r = ((color shr 16 and 0xFF) * factor).coerceAtMost(255f).toInt()
        val g = ((color shr 8 and 0xFF) * factor).coerceAtMost(255f).toInt()
        val b = ((color and 0xFF) * factor).coerceAtMost(255f).toInt()
        val a = (color ushr 24) and 0xFF
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun renderFox(
        headwear: String?,
        accessory: String?,
        fur: String,
        legendary: String?,
        pet: String?,
        pets: Set<String> = emptySet(),
        pose: String? = null,
        frame: Int = 0
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(BITMAP_SIZE, BITMAP_SIZE, Bitmap.Config.ARGB_8888)
        val androidCanvas = Canvas(bitmap)

        // Clear with absolute transparency
        androidCanvas.drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)

        val paddingX = BITMAP_SIZE * 0.27f
        val paddingY = BITMAP_SIZE * 0.22f
        val pixelSize = BITMAP_SIZE / 24.5f

        val composeCanvas = ComposeCanvas(androidCanvas)
        val drawScope = CanvasDrawScope()

        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = composeCanvas,
            size = Size(BITMAP_SIZE.toFloat(), BITMAP_SIZE.toFloat())
        ) {
            translate(left = paddingX, top = paddingY) {
                drawTamagotchiExactPixelFox(
                    foxState = FoxState.SLEEPING,
                    walkFrame = 0,
                    pixelSize = pixelSize,
                    showHeartBubble = false,
                    showDeepSleepBlanket = (pose == "pose_deepsleep"),
                    equippedHeadwear = headwear,
                    equippedAccessory = accessory,
                    equippedFur = fur,
                    equippedLegendary = legendary,
                    equippedPose = pose,
                    equippedPets = pets,
                    equippedPet = pet,
                    poseFrame = frame / 2,
                    flameFrame = frame,
                    petFrame = frame
                )
            }
        }

        return bitmap
    }

    private fun drawStar(canvas: Canvas, cx: Float, cy: Float, isExpanded: Boolean, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val beamLength = if (isExpanded) 14f else 6f
        val coreRadius = if (isExpanded) 4.5f else 2f
        val haloRadius = if (isExpanded) 12f else 0f

        // Soft ambient radiant glow
        if (haloRadius > 0) {
            paint.color = color
            paint.alpha = 65
            canvas.drawCircle(cx, cy, haloRadius, paint)
        }

        // Diamond cross star beams
        paint.color = color
        paint.alpha = if (isExpanded) 255 else 120
        paint.strokeWidth = if (isExpanded) 3f else 1.8f
        canvas.drawLine(cx - beamLength, cy, cx + beamLength, cy, paint)
        canvas.drawLine(cx, cy - beamLength, cx, cy + beamLength, paint)

        // Bright white star core
        paint.color = 0xFFFFFFFF.toInt()
        paint.alpha = 255
        canvas.drawCircle(cx, cy, coreRadius, paint)
    }

    private fun drawBackground(canvas: Canvas, bgId: String, size: Float, frame: Int = 0) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val f = frame % 4
        val theta = (f * Math.PI / 2.0).toFloat() // Exact 4-phase circle: 0 -> PI/2 -> PI -> 3PI/2 -> 2PI (0)

        when (bgId) {
            "wbg_starry" -> {
                canvas.drawColor(0xFF0A0F1D.toInt()) // Deep space cosmic midnight blue
                val rand = java.util.Random(42)
                for (i in 0 until 40) {
                    val x = rand.nextFloat() * size
                    val y = rand.nextFloat() * size
                    val baseR = rand.nextFloat() * 2f + 1f
                    val starPulse = sin(theta + i * 0.785f) * 0.5f + 0.5f
                    val alpha = (70 + starPulse * 185).toInt()
                    paint.color = 0xFFFFFFFF.toInt()
                    paint.alpha = alpha
                    canvas.drawCircle(x, y, baseR * (0.75f + starPulse * 0.45f), paint)
                }

                // 4-point cross stars (✦) pulsating in continuous harmonic sinusoidal phases
                val stars = listOf(
                    Triple(size * 0.22f, size * 0.20f, 0xFFFEF08A.toInt()),
                    Triple(size * 0.80f, size * 0.32f, 0xFFFFFFFF.toInt()),
                    Triple(size * 0.35f, size * 0.80f, 0xFFBAE6FD.toInt()),
                    Triple(size * 0.75f, size * 0.18f, 0xFFFDF4FF.toInt()),
                    Triple(size * 0.18f, size * 0.45f, 0xFFFEF08A.toInt()),
                    Triple(size * 0.82f, size * 0.72f, 0xFFFFFFFF.toInt())
                )
                for ((idx, s) in stars.withIndex()) {
                    val pulse = sin(theta + idx * 1.57f) * 0.5f + 0.5f
                    val beamLen = 7f + pulse * 7f
                    val coreR = 2.2f + pulse * 2.3f
                    val haloR = 4f + pulse * 8f
                    
                    paint.color = s.third
                    paint.alpha = (pulse * 70).toInt()
                    canvas.drawCircle(s.first, s.second, haloR, paint)

                    paint.alpha = (140 + pulse * 115).toInt()
                    paint.strokeWidth = 2f + pulse * 1.2f
                    canvas.drawLine(s.first - beamLen, s.second, s.first + beamLen, s.second, paint)
                    canvas.drawLine(s.first, s.second - beamLen, s.first, s.second + beamLen, paint)

                    paint.color = 0xFFFFFFFF.toInt()
                    paint.alpha = 255
                    canvas.drawCircle(s.first, s.second, coreR, paint)
                }

                // Celestial stardust particles orbiting in closed harmonic ellipses (seamless 360° return)
                val motes = listOf(
                    Triple(size * 0.25f, size * 0.35f, 22f),
                    Triple(size * 0.72f, size * 0.25f, 26f),
                    Triple(size * 0.40f, size * 0.75f, 18f),
                    Triple(size * 0.80f, size * 0.65f, 20f),
                    Triple(size * 0.15f, size * 0.60f, 16f)
                )
                for ((idx, m) in motes.withIndex()) {
                    val angle = theta + idx * 1.256f
                    val mx = m.first + cos(angle) * m.third
                    val my = m.second + sin(angle) * (m.third * 0.55f)
                    val glow = (sin(angle) * 0.5f + 0.5f)
                    paint.color = 0xFFBAE6FD.toInt()
                    paint.alpha = (90 + glow * 140).toInt().coerceIn(30, 255)
                    canvas.drawCircle(mx, my, 2.5f + glow * 1.5f, paint)
                }
            }
            "wbg_forest" -> {
                val gradient = LinearGradient(0f, 0f, 0f, size, 
                    0xFF0F3B20.toInt(), 0xFF14532D.toInt(), Shader.TileMode.CLAMP)
                paint.shader = gradient
                canvas.drawRect(0f, 0f, size, size, paint)
                paint.shader = null

                // Ambient forest moonbeams swaying in smooth harmonic pendulum oscillation
                paint.color = 0x1A22C55E.toInt()
                val beamSway = sin(theta) * (size * 0.035f)
                canvas.drawCircle(size * 0.2f + beamSway, size * 0.15f, size * 0.35f, paint)
                canvas.drawCircle(size * 0.8f - beamSway, size * 0.75f, size * 0.45f, paint)

                // Glowing fireflies tracing closed elliptical orbits (zero-jump 360° loop)
                val fireflies = listOf(
                    Pair(size * 0.20f, size * 0.65f),
                    Pair(size * 0.78f, size * 0.32f),
                    Pair(size * 0.45f, size * 0.22f),
                    Pair(size * 0.82f, size * 0.78f),
                    Pair(size * 0.15f, size * 0.38f)
                )

                for ((idx, ff) in fireflies.withIndex()) {
                    val ffAngle = theta + idx * 1.256f
                    val ox = cos(ffAngle) * 14f
                    val oy = sin(ffAngle) * 9f
                    val glowPulse = sin(ffAngle) * 0.5f + 0.5f
                    val outerR = 12f + glowPulse * 12f
                    val innerR = 3.5f + glowPulse * 3f
                    val glowAlpha = (30 + glowPulse * 70).toInt()
                    paint.color = (glowAlpha shl 24) or 0x00FDE047
                    canvas.drawCircle(ff.first + ox, ff.second + oy, outerR, paint)

                    paint.color = 0xFFFEF08A.toInt()
                    paint.alpha = 255
                    canvas.drawCircle(ff.first + ox, ff.second + oy, innerR, paint)
                }
            }
            "wbg_cloud" -> {
                val gradient = LinearGradient(0f, 0f, size, size, 
                    0xFFFBCFE8.toInt(), 0xFFDDD6FE.toInt(), Shader.TileMode.CLAMP)
                paint.shader = gradient
                canvas.drawRect(0f, 0f, size, size, paint)
                paint.shader = null

                // Continuous drifting pastel clouds in closed harmonic floating paths
                paint.color = 0x44FFFFFF.toInt()
                val driftA_x = sin(theta) * (size * 0.035f)
                val driftA_y = cos(theta) * (size * 0.015f)
                val driftB_x = -sin(theta) * (size * 0.030f)
                val driftB_y = -cos(theta) * (size * 0.018f)
                val driftC_x = sin(theta + 1.57f) * (size * 0.025f)
                val driftC_y = cos(theta + 1.57f) * (size * 0.012f)
                canvas.drawCircle(size * 0.26f + driftA_x, size * 0.32f + driftA_y, size * 0.22f, paint)
                canvas.drawCircle(size * 0.75f + driftB_x, size * 0.65f + driftB_y, size * 0.26f, paint)
                canvas.drawCircle(size * 0.50f + driftC_x, size * 0.82f + driftC_y, size * 0.20f, paint)
                canvas.drawCircle(size * 0.82f + driftA_x * 0.8f, size * 0.25f + driftA_y * 0.8f, size * 0.16f, paint)

                // Twinkling pastel sparkles
                val spList = listOf(
                    Pair(size * 0.82f, size * 0.20f),
                    Pair(size * 0.18f, size * 0.75f),
                    Pair(size * 0.40f, size * 0.15f),
                    Pair(size * 0.85f, size * 0.85f)
                )
                for ((idx, sp) in spList.withIndex()) {
                    val exp = ((idx + f) % 2 == 0)
                    drawStar(canvas, sp.first, sp.second, isExpanded = exp, color = 0xFFFFFFFF.toInt())
                }
            }
            "wbg_cyber" -> {
                val gradient = LinearGradient(0f, 0f, 0f, size, 
                    0xFF0A0518.toInt(), 0xFF020617.toInt(), Shader.TileMode.CLAMP)
                paint.shader = gradient
                canvas.drawRect(0f, 0f, size, size, paint)
                paint.shader = null
                
                // Infinite closed modulo scanline stream (4 frames advance exactly 1 line interval)
                val lineCount = 12
                val spacing = size / lineCount
                val scanShift = f * (spacing / 4f)
                for (i in 0 until lineCount) {
                    val y = (i * spacing + scanShift).mod(size)
                    val pulse = sin(theta + i * 0.523f) * 0.5f + 0.5f
                    paint.color = 0xFFFF00E0.toInt()
                    paint.alpha = (50 + pulse * 140).toInt()
                    paint.strokeWidth = 2.2f
                    canvas.drawLine(0f, y, size, y, paint)
                }
                
                // Vertical Cyan laser columns with harmonic breathing
                val colSpacing = size / 10f
                for (i in 0 until 10) {
                    val x = i * colSpacing
                    val colPulse = sin(theta + i * 0.628f) * 0.5f + 0.5f
                    paint.color = 0xFF00F3FF.toInt()
                    paint.alpha = (45 + colPulse * 95).toInt()
                    paint.strokeWidth = 2f
                    canvas.drawLine(x, 0f, x, size, paint)
                }
                
                // Pulsating cyber nodes with micro-packets circulating along closed orbits
                val rand = java.util.Random(1337)
                for (i in 0 until 16) {
                    val bx = rand.nextFloat() * size
                    val by = rand.nextFloat() * size
                    val nodeAngle = theta + i * 0.785f
                    val nx = bx + cos(nodeAngle) * 8f
                    val ny = by + sin(nodeAngle) * 8f
                    val isBright = sin(nodeAngle) > 0.2f
                    paint.alpha = if (isBright) 255 else 80
                    paint.color = if (i % 2 == 0) 0xFF00F3FF.toInt() else 0xFFFF00E0.toInt()
                    canvas.drawCircle(nx, ny, if (isBright) 5.5f else 3f, paint)
                }
            }
            "wbg_sunset" -> {
                val gradient = LinearGradient(0f, 0f, 0f, size, 
                    intArrayOf(0xFF581C87.toInt(), 0xFFC2410C.toInt(), 0xFFF59E0B.toInt()), null, Shader.TileMode.CLAMP)
                paint.shader = gradient
                canvas.drawRect(0f, 0f, size, size, paint)
                paint.shader = null

                // Breathing sunset sun halo with continuous sinusoidal oscillation
                val sunPulse = sin(theta) * 0.5f + 0.5f
                val sunR = size * (0.33f + sunPulse * 0.035f)
                val coreR = size * (0.17f + (1f - sunPulse) * 0.02f)
                val sunY = size * 0.65f

                paint.color = 0x44FEF08A.toInt()
                canvas.drawCircle(size * 0.5f, sunY, sunR * 1.35f, paint)
                paint.color = 0x66FEF08A.toInt()
                canvas.drawCircle(size * 0.5f, sunY, sunR, paint)
                paint.color = 0xCCFFFFFF.toInt()
                canvas.drawCircle(size * 0.5f, sunY, coreR, paint)

                // Drifting dusk clouds along horizon swaying in closed harmonic loop
                paint.color = 0x333B0764.toInt()
                val cShiftX = sin(theta) * (size * 0.035f)
                val cShiftY = cos(theta) * (size * 0.012f)
                canvas.drawRoundRect(RectF(-size * 0.2f + cShiftX, size * 0.72f + cShiftY, size * 0.6f + cShiftX, size * 0.78f + cShiftY), 12f, 12f, paint)
                canvas.drawRoundRect(RectF(size * 0.4f - cShiftX, size * 0.80f - cShiftY, size * 1.2f - cShiftX, size * 0.86f - cShiftY), 12f, 12f, paint)
            }
            "wbg_matrix_rain" -> {
                canvas.drawColor(0xFF030712.toInt())
                val rand = java.util.Random(101)
                val stepY = 20f
                val perFrameShift = stepY / 4f
                val shiftY = f * perFrameShift
                for (col in 0 until 14) {
                    val colBaseY = rand.nextFloat() * size
                    val x = (col * size / 14) + 6f
                    for (step in 0 until 9) {
                        val y = (colBaseY + shiftY - step * stepY).mod(size)
                        val alpha = ((1f - step / 9f) * 255).toInt().coerceIn(30, 255)
                        paint.color = when (step) {
                            0 -> 0xFFFFFFFF.toInt()
                            1 -> 0xFFDCFCE7.toInt()
                            2 -> 0xFF4ADE80.toInt()
                            else -> 0xFF16A34A.toInt()
                        }
                        paint.alpha = alpha
                        canvas.drawRect(x, y, x + 9f, y + 14f, paint)
                    }
                }
            }
            "wbg_sakura_garden" -> {
                val gradient = LinearGradient(0f, 0f, 0f, size, 
                    intArrayOf(0xFF0F172A.toInt(), 0xFF311B92.toInt(), 0xFF881337.toInt()), null, Shader.TileMode.CLAMP)
                paint.shader = gradient
                canvas.drawRect(0f, 0f, size, size, paint)
                paint.shader = null

                // Night Shrine Moon Halo with radiant harmonic breath
                val moonPulse = sin(theta) * 0.5f + 0.5f
                val moonR = size * (0.34f + moonPulse * 0.03f)
                paint.color = 0x22F472B6.toInt()
                canvas.drawCircle(size * 0.8f, size * 0.2f, moonR * 1.25f, paint)
                paint.color = 0x44FBCFE8.toInt()
                canvas.drawCircle(size * 0.8f, size * 0.2f, moonR, paint)

                // Falling sakura petals fluttering along harmonic Lissajous curves (seamless loop)
                val rand = java.util.Random(88)
                for (i in 0 until 18) {
                    val bx = rand.nextFloat() * size
                    val by = rand.nextFloat() * size
                    val pAngle = theta + i * 0.785f
                    val px = bx + sin(pAngle) * (size * 0.04f)
                    val py = by + cos(pAngle * 2f) * (size * 0.025f)
                    val petalR = if (i % 2 == 0) 5.5f else 4f
                    paint.color = if (i % 3 == 0) 0xFFFDF2F8.toInt() else 0xFFFDA4AF.toInt()
                    paint.alpha = 220
                    canvas.drawCircle(px, py, petalR, paint)
                    paint.alpha = 75
                    canvas.drawCircle(px - 3f, py - 3f, petalR * 0.7f, paint)
                }
            }
            "wbg_underwater" -> {
                val gradient = LinearGradient(0f, 0f, 0f, size, 
                    intArrayOf(0xFF0284C7.toInt(), 0xFF0369A1.toInt(), 0xFF0C4A6E.toInt()), null, Shader.TileMode.CLAMP)
                paint.shader = gradient
                canvas.drawRect(0f, 0f, size, size, paint)
                paint.shader = null

                // Water surface caustics light ripples swaying in closed cycle
                val causticsX = sin(theta) * (size * 0.035f)
                val causticsY = cos(theta) * (size * 0.015f)
                paint.color = 0x33BAE6FD.toInt()
                canvas.drawCircle(size * 0.3f + causticsX, size * 0.1f + causticsY, size * 0.25f, paint)
                canvas.drawCircle(size * 0.7f - causticsX, size * 0.08f - causticsY, size * 0.30f, paint)

                // Bubbles gently bobbing and floating in closed harmonic water current loop
                val rand = java.util.Random(99)
                for (i in 0 until 18) {
                    val bx = rand.nextFloat() * size
                    val by = rand.nextFloat() * size
                    val bAngle = theta + i * 0.785f
                    val ox = sin(bAngle) * (size * 0.025f)
                    val oy = -cos(bAngle) * (size * 0.035f)
                    val br = rand.nextFloat() * 6f + 3f
                    paint.color = 0x66E0F2FE.toInt()
                    canvas.drawCircle(bx + ox, by + oy, br, paint)
                    paint.color = 0xAAFFFFFF.toInt()
                    canvas.drawCircle(bx + ox - br * 0.3f, by + oy - br * 0.3f, br * 0.35f, paint)
                }
            }
            "wbg_volcano" -> {
                val gradient = LinearGradient(0f, 0f, 0f, size, 
                    intArrayOf(0xFF18181B.toInt(), 0xFF7F1D1D.toInt(), 0xFFB45309.toInt()), null, Shader.TileMode.CLAMP)
                paint.shader = gradient
                canvas.drawRect(0f, 0f, size, size, paint)
                paint.shader = null

                // Bottom magma surge glow breathing harmonically
                val surge = sin(theta) * 0.5f + 0.5f
                val magmaR = size * (0.35f + surge * 0.04f)
                val magmaAlpha = (70 + surge * 70).toInt()
                paint.color = 0xEA580C.toInt()
                paint.alpha = magmaAlpha
                canvas.drawCircle(size * 0.5f, size * 0.95f, magmaR, paint)

                // Hot thermal convection sparks / embers rising in closed convective orbits
                val rand = java.util.Random(77)
                for (i in 0 until 22) {
                    val bx = rand.nextFloat() * size
                    val by = rand.nextFloat() * size
                    val eAngle = theta + i * 0.628f
                    val ox = sin(eAngle) * (size * 0.03f)
                    val oy = -cos(eAngle) * (size * 0.045f)
                    val glow = sin(eAngle) * 0.5f + 0.5f
                    val er = rand.nextFloat() * 4.5f + 2f
                    paint.color = if (i % 3 == 0) 0xFFFEF08A.toInt() else 0xFFF97316.toInt()
                    paint.alpha = (100 + glow * 155).toInt()
                    canvas.drawCircle(bx + ox, by + oy, er, paint)
                }
            }
            else -> {
                // 純黑靜謐 (wbg_black 或預設)：極致純黑，乾淨沉靜，無任何星光雜點干擾
                canvas.drawColor(android.graphics.Color.BLACK)
            }
        }
    }

    private fun saveBitmap(context: Context, bitmap: Bitmap, fileName: String) {
        val dir = context.filesDir ?: return
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

}
