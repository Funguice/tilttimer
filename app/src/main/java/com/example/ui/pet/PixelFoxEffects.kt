package com.example.ui.pet

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawStarCompose(cx: Float, cy: Float, isExpanded: Boolean, color: Color) {
    val beamLength = if (isExpanded) 5f else 2.5f
    val coreRadius = if (isExpanded) 1.8f else 1.0f

    if (isExpanded) {
        drawCircle(color = color.copy(alpha = 0.25f), radius = 6f, center = Offset(cx, cy))
    }
    drawLine(
        color = color.copy(alpha = if (isExpanded) 1f else 0.5f),
        start = Offset(cx - beamLength, cy),
        end = Offset(cx + beamLength, cy),
        strokeWidth = 1.2f
    )
    drawLine(
        color = color.copy(alpha = if (isExpanded) 1f else 0.5f),
        start = Offset(cx, cy - beamLength),
        end = Offset(cx, cy + beamLength),
        strokeWidth = 1.2f
    )
    drawCircle(color = Color.White, radius = coreRadius, center = Offset(cx, cy))
}

internal fun DrawScope.drawWidgetBackgroundCompose(bgId: String, size: Float, frame: Int = 0) {
    val f = frame % 4
    val theta = (f * Math.PI / 2.0).toFloat()
    when (bgId) {
        "wbg_starry" -> {
            drawRect(color = Color(0xFF0A0F1D))
            val rand = java.util.Random(42)
            for (i in 0 until 24) {
                val x = rand.nextFloat() * size
                val y = rand.nextFloat() * size
                val starPulse = sin(theta + i * 0.785f) * 0.5f + 0.5f
                val alpha = 0.25f + starPulse * 0.75f
                drawCircle(color = Color.White.copy(alpha = alpha), radius = 1.2f * (0.8f + starPulse * 0.4f), center = Offset(x, y))
            }
            val stars = listOf(
                Pair(size * 0.22f, size * 0.20f),
                Pair(size * 0.80f, size * 0.32f),
                Pair(size * 0.35f, size * 0.80f),
                Pair(size * 0.75f, size * 0.18f)
            )
            for ((idx, s) in stars.withIndex()) {
                val isExp = (sin(theta + idx * 1.57f) > 0f)
                drawStarCompose(s.first, s.second, isExp, Color(0xFFFEF08A))
            }
            val motes = listOf(
                Triple(size * 0.25f, size * 0.35f, size * 0.05f),
                Triple(size * 0.72f, size * 0.25f, size * 0.06f),
                Triple(size * 0.40f, size * 0.75f, size * 0.04f),
                Triple(size * 0.80f, size * 0.65f, size * 0.05f)
            )
            for ((idx, m) in motes.withIndex()) {
                val angle = theta + idx * 1.57f
                val mx = m.first + cos(angle) * m.third
                val my = m.second + sin(angle) * (m.third * 0.6f)
                val glow = sin(angle) * 0.5f + 0.5f
                drawCircle(color = Color(0xFFBAE6FD).copy(alpha = 0.3f + glow * 0.6f), radius = 1.6f, center = Offset(mx, my))
            }
        }
        "wbg_forest" -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F3B20), Color(0xFF14532D))
                )
            )
            val beamSway = sin(theta) * (size * 0.035f)
            drawCircle(color = Color(0x1A22C55E), radius = size * 0.35f, center = Offset(size * 0.2f + beamSway, size * 0.15f))
            drawCircle(color = Color(0x1A22C55E), radius = size * 0.45f, center = Offset(size * 0.8f - beamSway, size * 0.75f))

            val fireflies = listOf(
                Pair(size * 0.20f, size * 0.65f),
                Pair(size * 0.78f, size * 0.32f),
                Pair(size * 0.45f, size * 0.22f),
                Pair(size * 0.82f, size * 0.78f)
            )
            for ((idx, ff) in fireflies.withIndex()) {
                val ffAngle = theta + idx * 1.57f
                val ox = cos(ffAngle) * (size * 0.035f)
                val oy = sin(ffAngle) * (size * 0.02f)
                val glowPulse = sin(ffAngle) * 0.5f + 0.5f
                val outerR = 6f + glowPulse * 6f
                val alpha = 0.15f + glowPulse * 0.35f
                drawCircle(color = Color(0xFFFDE047).copy(alpha = alpha), radius = outerR, center = Offset(ff.first + ox, ff.second + oy))
                drawCircle(color = Color(0xFFFEF08A), radius = 2.2f, center = Offset(ff.first + ox, ff.second + oy))
            }
        }
        "wbg_cloud" -> {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFBCFE8), Color(0xFFDDD6FE))
                )
            )
            val driftAX = sin(theta) * (size * 0.035f)
            val driftAY = cos(theta) * (size * 0.015f)
            val driftBX = -sin(theta) * (size * 0.030f)
            val driftBY = -cos(theta) * (size * 0.018f)
            val driftCX = sin(theta + 1.57f) * (size * 0.025f)
            val driftCY = cos(theta + 1.57f) * (size * 0.012f)
            drawCircle(color = Color.White.copy(alpha = 0.35f), radius = size * 0.22f, center = Offset(size * 0.26f + driftAX, size * 0.32f + driftAY))
            drawCircle(color = Color.White.copy(alpha = 0.35f), radius = size * 0.26f, center = Offset(size * 0.75f + driftBX, size * 0.65f + driftBY))
            drawCircle(color = Color.White.copy(alpha = 0.35f), radius = size * 0.20f, center = Offset(size * 0.50f + driftCX, size * 0.82f + driftCY))

            val spList = listOf(
                Pair(size * 0.82f, size * 0.20f),
                Pair(size * 0.18f, size * 0.75f)
            )
            for ((idx, sp) in spList.withIndex()) {
                val exp = (sin(theta + idx * 1.57f) > 0f)
                drawStarCompose(sp.first, sp.second, exp, Color.White)
            }
        }
        "wbg_cyber" -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0518), Color(0xFF020617))
                )
            )
            val gridColorCyan = Color(0xFF00F3FF)
            val gridColorMagenta = Color(0xFFFF00E0)

            val lineCount = 10
            val spacing = size / lineCount
            val scanShift = f * (spacing / 4f)
            for (i in 0 until lineCount) {
                val y = (i * spacing + scanShift).mod(size)
                val pulse = sin(theta + i * 0.628f) * 0.5f + 0.5f
                val alpha = 0.2f + pulse * 0.5f
                drawLine(
                    color = gridColorMagenta.copy(alpha = alpha),
                    start = Offset(0f, y),
                    end = Offset(size, y),
                    strokeWidth = 1.2f
                )
            }

            for (i in 0 until 10) {
                val x = (i * size / 10f)
                val colPulse = sin(theta + i * 0.628f) * 0.5f + 0.5f
                val alpha = 0.15f + colPulse * 0.35f
                drawLine(
                    color = gridColorCyan.copy(alpha = alpha),
                    start = Offset(x, 0f),
                    end = Offset(x, size),
                    strokeWidth = 1f
                )
            }

            val rand = java.util.Random(1337)
            for (i in 0 until 12) {
                val bx = rand.nextFloat() * size
                val by = rand.nextFloat() * size
                val nodeAngle = theta + i * 0.785f
                val nx = bx + cos(nodeAngle) * (size * 0.02f)
                val ny = by + sin(nodeAngle) * (size * 0.02f)
                val isBright = sin(nodeAngle) > 0.2f
                val color = if (i % 2 == 0) gridColorCyan else gridColorMagenta
                drawCircle(color = color.copy(alpha = if (isBright) 0.9f else 0.35f), radius = if (isBright) 2.2f else 1.2f, center = Offset(nx, ny))
            }
        }
        "wbg_sunset" -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF581C87), Color(0xFFC2410C), Color(0xFFF59E0B))
                )
            )
            val sunPulse = sin(theta) * 0.5f + 0.5f
            val sunR = size * (0.33f + sunPulse * 0.035f)
            val coreR = size * (0.17f + (1f - sunPulse) * 0.02f)
            val sunY = size * 0.65f

            drawCircle(color = Color(0xFFFEF08A).copy(alpha = 0.25f), radius = sunR * 1.3f, center = Offset(size * 0.5f, sunY))
            drawCircle(color = Color(0xFFFEF08A).copy(alpha = 0.4f), radius = sunR, center = Offset(size * 0.5f, sunY))
            drawCircle(color = Color.White.copy(alpha = 0.8f), radius = coreR, center = Offset(size * 0.5f, sunY))

            val cShiftX = sin(theta) * (size * 0.035f)
            val cShiftY = cos(theta) * (size * 0.012f)
            drawCircle(color = Color(0xFF3B0764).copy(alpha = 0.2f), radius = size * 0.3f, center = Offset(size * 0.2f + cShiftX, size * 0.75f + cShiftY))
            drawCircle(color = Color(0xFF3B0764).copy(alpha = 0.2f), radius = size * 0.3f, center = Offset(size * 0.8f - cShiftX, size * 0.80f - cShiftY))
        }
        "wbg_matrix_rain" -> {
            drawRect(color = Color(0xFF030712))
            val rand = java.util.Random(101)
            val stepY = size / 14f
            val perFrameShift = stepY / 4f
            val shiftY = f * perFrameShift
            for (col in 0 until 12) {
                val colBaseY = rand.nextFloat() * size
                val x = (col * size / 12f) + 2f
                for (step in 0 until 8) {
                    val y = (colBaseY + shiftY - step * stepY).mod(size)
                    val alpha = (1f - step / 8f).coerceIn(0.2f, 1f)
                    val color = when (step) {
                        0 -> Color.White
                        1 -> Color(0xFFDCFCE7)
                        else -> Color(0xFF22C55E)
                    }
                    drawRect(color = color.copy(alpha = alpha), topLeft = Offset(x, y), size = Size(2.5f, 4.5f))
                }
            }
        }
        "wbg_sakura_garden" -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF311B92), Color(0xFF881337))
                )
            )
            val moonPulse = sin(theta) * 0.5f + 0.5f
            val moonR = size * (0.34f + moonPulse * 0.03f)
            drawCircle(color = Color(0xFFF472B6).copy(alpha = 0.2f), radius = moonR * 1.25f, center = Offset(size * 0.8f, size * 0.2f))
            drawCircle(color = Color(0xFFFBCFE8).copy(alpha = 0.4f), radius = moonR, center = Offset(size * 0.8f, size * 0.2f))

            val rand = java.util.Random(88)
            for (i in 0 until 16) {
                val bx = rand.nextFloat() * size
                val by = rand.nextFloat() * size
                val pAngle = theta + i * 0.785f
                val px = bx + sin(pAngle) * (size * 0.04f)
                val py = by + cos(pAngle * 2f) * (size * 0.025f)
                val petalColor = if (i % 3 == 0) Color(0xFFFDF2F8) else Color(0xFFFDA4AF)
                drawCircle(color = petalColor.copy(alpha = 0.85f), radius = 2f, center = Offset(px, py))
            }
        }
        "wbg_underwater" -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFF0C4A6E))
                )
            )
            val causticsX = sin(theta) * (size * 0.035f)
            val causticsY = cos(theta) * (size * 0.015f)
            drawCircle(color = Color(0xFFBAE6FD).copy(alpha = 0.2f), radius = size * 0.25f, center = Offset(size * 0.3f + causticsX, size * 0.1f + causticsY))
            drawCircle(color = Color(0xFFBAE6FD).copy(alpha = 0.2f), radius = size * 0.30f, center = Offset(size * 0.7f - causticsX, size * 0.08f - causticsY))

            val rand = java.util.Random(99)
            for (i in 0 until 14) {
                val bx = rand.nextFloat() * size
                val by = rand.nextFloat() * size
                val bAngle = theta + i * 0.785f
                val ox = sin(bAngle) * (size * 0.025f)
                val oy = -cos(bAngle) * (size * 0.035f)
                val br = rand.nextFloat() * 2.5f + 1.5f
                drawCircle(color = Color(0x88E0F2FE), radius = br, center = Offset(bx + ox, by + oy))
                drawCircle(color = Color.White.copy(alpha = 0.8f), radius = br * 0.35f, center = Offset(bx + ox - br * 0.3f, by + oy - br * 0.3f))
            }
        }
        "wbg_volcano" -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF18181B), Color(0xFF7F1D1D), Color(0xFFB45309))
                )
            )
            val surge = sin(theta) * 0.5f + 0.5f
            val magmaR = size * (0.35f + surge * 0.04f)
            val magmaAlpha = 0.25f + surge * 0.25f
            drawCircle(color = Color(0xFFEA580C).copy(alpha = magmaAlpha), radius = magmaR, center = Offset(size * 0.5f, size * 0.95f))

            val rand = java.util.Random(77)
            for (i in 0 until 18) {
                val bx = rand.nextFloat() * size
                val by = rand.nextFloat() * size
                val eAngle = theta + i * 0.628f
                val ox = sin(eAngle) * (size * 0.03f)
                val oy = -cos(eAngle) * (size * 0.045f)
                val glow = sin(eAngle) * 0.5f + 0.5f
                val er = rand.nextFloat() * 2f + 1f
                val color = if (i % 3 == 0) Color(0xFFFEF08A) else Color(0xFFF97316)
                drawCircle(color = color.copy(alpha = 0.4f + glow * 0.6f), radius = er, center = Offset(bx + ox, by + oy))
            }
        }
        else -> {
            drawRect(color = Color.Black)
        }
    }
}

internal fun DrawScope.drawSakuraBloom(pixelSize: Float, animFrame: Int) {
    val f = animFrame % 3
    val pink = Color(0xFFF472B6)
    val deepPink = Color(0xFFEC4899)
    val rose = Color(0xFFFDA4AF)
    val pale = Color(0xFFFDF2F8)

    val petals = when (f) {
        0 -> listOf(
            PixelItem(-1, 3, pink), PixelItem(0, 3, rose),
            PixelItem(15, 2, deepPink), PixelItem(16, 2, pink),
            PixelItem(-2, 8, rose), PixelItem(-1, 9, pink),
            PixelItem(17, 9, pink), PixelItem(16, 10, deepPink),
            PixelItem(2, 14, pale), PixelItem(3, 14, pink),
            PixelItem(13, 13, rose), PixelItem(14, 14, deepPink),
            PixelItem(7, -1, pale), PixelItem(8, -1, rose)
        )
        1 -> listOf(
            PixelItem(1, 1, rose), PixelItem(2, 1, pale),
            PixelItem(14, 4, pink), PixelItem(15, 4, deepPink),
            PixelItem(-1, 6, deepPink), PixelItem(0, 7, pink),
            PixelItem(16, 7, pale), PixelItem(17, 8, rose),
            PixelItem(4, 15, pink), PixelItem(5, 15, rose),
            PixelItem(11, 14, pale), PixelItem(12, 14, pink),
            PixelItem(9, -2, rose), PixelItem(10, -2, pale)
        )
        else -> listOf(
            PixelItem(3, 0, pale), PixelItem(4, 0, pink),
            PixelItem(16, 1, rose), PixelItem(17, 2, pale),
            PixelItem(0, 5, pink), PixelItem(-1, 5, pale),
            PixelItem(15, 8, deepPink), PixelItem(16, 9, pink),
            PixelItem(1, 13, deepPink), PixelItem(2, 13, rose),
            PixelItem(14, 12, pink), PixelItem(15, 13, pale),
            PixelItem(6, -2, pink), PixelItem(7, -2, pale)
        )
    }

    for (p in petals) {
        drawRect(
            color = p.color,
            topLeft = Offset(p.c * pixelSize, p.r * pixelSize),
            size = Size(pixelSize, pixelSize)
        )
    }
}

internal fun DrawScope.drawCyberMatrix(pixelSize: Float, animFrame: Int) {
    val cyan = Color(0xFF00F3FF)
    val magenta = Color(0xFFFF00E0)
    val purple = Color(0xFFA855F7)
    val white = Color(0xFFFFFFFF)

    val f = animFrame % 3

    drawRect(color = cyan, topLeft = Offset(-2f * pixelSize, -1f * pixelSize), size = Size(3f * pixelSize, pixelSize))
    drawRect(color = cyan, topLeft = Offset(-2f * pixelSize, 0f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
    drawRect(color = cyan, topLeft = Offset(15f * pixelSize, -1f * pixelSize), size = Size(3f * pixelSize, pixelSize))
    drawRect(color = cyan, topLeft = Offset(17f * pixelSize, 0f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
    drawRect(color = magenta, topLeft = Offset(-2f * pixelSize, 15f * pixelSize), size = Size(3f * pixelSize, pixelSize))
    drawRect(color = magenta, topLeft = Offset(-2f * pixelSize, 13f * pixelSize), size = Size(pixelSize, 3f * pixelSize))
    drawRect(color = magenta, topLeft = Offset(15f * pixelSize, 15f * pixelSize), size = Size(3f * pixelSize, pixelSize))
    drawRect(color = magenta, topLeft = Offset(17f * pixelSize, 13f * pixelSize), size = Size(pixelSize, 3f * pixelSize))

    val matrixBits = when (f) {
        0 -> listOf(
            PixelItem(-3, 4, cyan), PixelItem(-3, 5, white),
            PixelItem(18, 6, magenta), PixelItem(19, 6, purple),
            PixelItem(-1, 11, purple), PixelItem(-2, 11, cyan),
            PixelItem(17, 10, cyan), PixelItem(18, 11, white),
            PixelItem(5, -2, cyan), PixelItem(10, -2, magenta)
        )
        1 -> listOf(
            PixelItem(-2, 3, magenta), PixelItem(-3, 3, cyan),
            PixelItem(19, 5, cyan), PixelItem(18, 5, white),
            PixelItem(-3, 10, white), PixelItem(-2, 10, magenta),
            PixelItem(18, 11, purple), PixelItem(19, 12, cyan),
            PixelItem(7, -3, white), PixelItem(12, -2, cyan)
        )
        else -> listOf(
            PixelItem(-3, 6, purple), PixelItem(-2, 6, cyan),
            PixelItem(18, 4, white), PixelItem(19, 4, magenta),
            PixelItem(-2, 12, cyan), PixelItem(-3, 12, white),
            PixelItem(17, 9, magenta), PixelItem(18, 9, purple),
            PixelItem(4, -2, magenta), PixelItem(11, -3, white)
        )
    }

    for (p in matrixBits) {
        drawRect(
            color = p.color,
            topLeft = Offset(p.c * pixelSize, p.r * pixelSize),
            size = Size(pixelSize, pixelSize)
        )
    }
}

internal fun DrawScope.drawAbyssalCrown(pixelSize: Float, headOffset: Int = 0, animFrame: Int = 0) {
    val rBase = -2f + headOffset
    val f = animFrame % 3
    val obsidian = Color(0xFF1E1B4B)
    val amethyst = Color(0xFF7E22CE)
    val violet = Color(0xFFA855F7)
    val cyan = Color(0xFF06B6D4)
    val gold = Color(0xFFFDE047)

    val gemColor = if (f == 0) gold else if (f == 1) violet else cyan

    drawRect(color = obsidian, topLeft = Offset(5f * pixelSize, rBase * pixelSize), size = Size(pixelSize, pixelSize))
    drawRect(color = gemColor, topLeft = Offset(8f * pixelSize, (rBase - 1f) * pixelSize), size = Size(pixelSize, pixelSize))
    drawRect(color = obsidian, topLeft = Offset(10f * pixelSize, rBase * pixelSize), size = Size(pixelSize, pixelSize))

    for (c in 5..10) {
        drawRect(color = obsidian, topLeft = Offset(c * pixelSize, (rBase + 1f) * pixelSize), size = Size(pixelSize, pixelSize))
    }
    drawRect(color = amethyst, topLeft = Offset(6f * pixelSize, (rBase + 1f) * pixelSize), size = Size(4f * pixelSize, pixelSize))
    drawRect(color = gemColor, topLeft = Offset(8f * pixelSize, (rBase + 1f) * pixelSize), size = Size(pixelSize, pixelSize))

    for (c in 4..11) {
        val rimColor = if (c % 2 == 0) violet else obsidian
        drawRect(color = rimColor, topLeft = Offset(c * pixelSize, (rBase + 2f) * pixelSize), size = Size(pixelSize, pixelSize))
    }

    val nebulaWaves = when (f) {
        0 -> listOf(
            PixelItem(3, (rBase - 1f).toInt(), amethyst), PixelItem(4, (rBase - 2f).toInt(), cyan),
            PixelItem(11, (rBase - 2f).toInt(), violet), PixelItem(12, (rBase - 1f).toInt(), amethyst)
        )
        1 -> listOf(
            PixelItem(4, (rBase - 1f).toInt(), violet), PixelItem(3, (rBase - 2f).toInt(), amethyst),
            PixelItem(12, (rBase - 2f).toInt(), cyan), PixelItem(11, (rBase - 1f).toInt(), violet)
        )
        else -> listOf(
            PixelItem(3, (rBase - 2f).toInt(), cyan), PixelItem(4, (rBase - 1f).toInt(), amethyst),
            PixelItem(11, (rBase - 1f).toInt(), amethyst), PixelItem(12, (rBase - 2f).toInt(), gold)
        )
    }

    for (p in nebulaWaves) {
        drawRect(
            color = p.color,
            topLeft = Offset(p.c * pixelSize, p.r * pixelSize),
            size = Size(pixelSize, pixelSize)
        )
    }
}

internal fun DrawScope.drawGalacticHalo(
    pixelSize: Float,
    baseRow: Float,
    headOffset: Int = 0,
    animFrame: Int = 0
) {
    val r0 = baseRow + headOffset
    val r1 = r0 + 1f
    val f = animFrame % 3

    val gold = Color(0xFFFDE047)
    val cyan = Color(0xFF38BDF8)
    val purple = Color(0xFFA855F7)
    val white = Color(0xFFFFFFFF)

    drawRect(color = cyan, topLeft = Offset(4f * pixelSize, r0 * pixelSize), size = Size(pixelSize, pixelSize))
    drawRect(color = gold, topLeft = Offset(5f * pixelSize, r0 * pixelSize), size = Size(2f * pixelSize, pixelSize))
    drawRect(color = white, topLeft = Offset(7f * pixelSize, r0 * pixelSize), size = Size(2f * pixelSize, pixelSize))
    drawRect(color = gold, topLeft = Offset(9f * pixelSize, r0 * pixelSize), size = Size(2f * pixelSize, pixelSize))
    drawRect(color = cyan, topLeft = Offset(11f * pixelSize, r0 * pixelSize), size = Size(pixelSize, pixelSize))

    drawRect(color = purple, topLeft = Offset(5f * pixelSize, r1 * pixelSize), size = Size(pixelSize, pixelSize))
    drawRect(color = cyan, topLeft = Offset(6f * pixelSize, r1 * pixelSize), size = Size(4f * pixelSize, pixelSize))
    drawRect(color = purple, topLeft = Offset(10f * pixelSize, r1 * pixelSize), size = Size(pixelSize, pixelSize))

    when (f) {
        0 -> {
            drawRect(color = white, topLeft = Offset(3f * pixelSize, (r0 - 1f) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = gold, topLeft = Offset(12f * pixelSize, (r1 + 1f) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = cyan, topLeft = Offset(7f * pixelSize, (r0 - 1f) * pixelSize), size = Size(2f * pixelSize, pixelSize))
        }
        1 -> {
            drawRect(color = white, topLeft = Offset(7f * pixelSize, (r0 - 1f) * pixelSize), size = Size(2f * pixelSize, pixelSize))
            drawRect(color = gold, topLeft = Offset(3f * pixelSize, r1 * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = cyan, topLeft = Offset(12f * pixelSize, (r0 - 1f) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        else -> {
            drawRect(color = white, topLeft = Offset(12f * pixelSize, (r0 - 1f) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = gold, topLeft = Offset(7f * pixelSize, (r0 - 2f) * pixelSize), size = Size(2f * pixelSize, pixelSize))
        }
    }
}

internal fun DrawScope.drawKitsuneNineTails(pixelSize: Float, animFrame: Int) {
    val f = animFrame % 3
    val cream = Color(0xFFFFFBEB)
    val goldTip = Color(0xFFFDE047)
    val sakuraTip = Color(0xFFFDA4AF)
    val mysticCyan = Color(0xFF67E8F9)
    val glowAlpha = if (f == 1) 0.95f else 0.85f

    val fanTails = mutableListOf<PixelItem>(
        // Far-left outer tails
        PixelItem(-3, 7, sakuraTip), PixelItem(-2, 7, cream), PixelItem(-2, 8, cream), PixelItem(-1, 8, goldTip),
        PixelItem(-3, 10, goldTip), PixelItem(-2, 10, cream), PixelItem(-1, 10, cream), PixelItem(-1, 11, cream),
        PixelItem(-2, 13, mysticCyan), PixelItem(-1, 13, cream), PixelItem(0, 12, cream),
        // Upper crown-fan tails behind head
        PixelItem(0, 4, goldTip), PixelItem(1, 5, cream), PixelItem(2, 6, cream),
        PixelItem(15, 4, goldTip), PixelItem(14, 5, cream), PixelItem(13, 6, cream),
        // Far-right outer tails
        PixelItem(18, 7, sakuraTip), PixelItem(17, 7, cream), PixelItem(17, 8, cream), PixelItem(16, 8, goldTip),
        PixelItem(18, 10, goldTip), PixelItem(17, 10, cream), PixelItem(16, 10, cream), PixelItem(16, 11, cream),
        PixelItem(17, 13, mysticCyan), PixelItem(16, 13, cream), PixelItem(15, 12, cream)
    )

    when (f) {
        0 -> {
            fanTails.add(PixelItem(-3, 5, goldTip))
            fanTails.add(PixelItem(18, 5, mysticCyan))
            fanTails.add(PixelItem(1, 3, sakuraTip))
            fanTails.add(PixelItem(14, 3, goldTip))
        }
        1 -> {
            fanTails.add(PixelItem(-4, 6, mysticCyan))
            fanTails.add(PixelItem(19, 6, sakuraTip))
            fanTails.add(PixelItem(0, 2, goldTip))
            fanTails.add(PixelItem(15, 2, goldTip))
        }
        else -> {
            fanTails.add(PixelItem(-3, 8, sakuraTip))
            fanTails.add(PixelItem(18, 8, goldTip))
            fanTails.add(PixelItem(2, 4, mysticCyan))
            fanTails.add(PixelItem(13, 4, sakuraTip))
        }
    }

    for (p in fanTails) {
        drawRect(
            color = p.color.copy(alpha = glowAlpha),
            topLeft = Offset(p.c * pixelSize, p.r * pixelSize),
            size = Size(pixelSize, pixelSize)
        )
    }
}

internal fun DrawScope.drawStarfallOrbit(pixelSize: Float, animFrame: Int) {
    val f = animFrame % 3
    val gold = Color(0xFFFDE047)
    val cyan = Color(0xFF38BDF8)
    val rose = Color(0xFFF472B6)
    val violet = Color(0xFFC084FC)
    val white = Color(0xFFFFFFFF)

    val nodes = when (f) {
        0 -> listOf(
            // Orbiting star planet left-top
            PixelItem(-1, 2, cyan), PixelItem(0, 2, white), PixelItem(-1, 3, violet),
            PixelItem(-2, 4, cyan.copy(alpha = 0.6f)),
            // Upper-right ringed comet
            PixelItem(15, 0, gold), PixelItem(16, 0, white), PixelItem(16, 1, gold),
            PixelItem(14, -1, rose),
            // Lower-right twin stars
            PixelItem(17, 10, rose), PixelItem(16, 11, white),
            PixelItem(-2, 11, gold), PixelItem(-1, 12, white),
            PixelItem(7, -2, white), PixelItem(8, -2, gold)
        )
        1 -> listOf(
            PixelItem(0, 0, cyan), PixelItem(1, 0, white), PixelItem(0, 1, violet),
            PixelItem(-1, 2, cyan.copy(alpha = 0.6f)),
            PixelItem(16, 2, gold), PixelItem(17, 2, white), PixelItem(17, 3, gold),
            PixelItem(15, 1, rose),
            PixelItem(16, 12, rose), PixelItem(15, 13, white),
            PixelItem(-1, 9, gold), PixelItem(-2, 10, white),
            PixelItem(9, -2, white), PixelItem(10, -2, cyan)
        )
        else -> listOf(
            PixelItem(2, -1, cyan), PixelItem(3, -1, white), PixelItem(1, 0, violet),
            PixelItem(0, 1, cyan.copy(alpha = 0.6f)),
            PixelItem(14, 4, gold), PixelItem(15, 4, white), PixelItem(16, 5, gold),
            PixelItem(15, 3, rose),
            PixelItem(14, 13, rose), PixelItem(13, 13, white),
            PixelItem(-2, 7, gold), PixelItem(-2, 8, white),
            PixelItem(5, -2, white), PixelItem(6, -2, rose)
        )
    }

    for (p in nodes) {
        drawRect(
            color = p.color,
            topLeft = Offset(p.c * pixelSize, p.r * pixelSize),
            size = Size(pixelSize, pixelSize)
        )
    }
}

internal fun getPixelClickEffectItems(
    effectId: String,
    animFrame: Int,
    centerC: Int,
    centerR: Int
): List<PixelItem> {
    val f = (animFrame % 4 + 4) % 4
    return when (effectId) {
        "click_star" -> {
            val list = mutableListOf(
                PixelItem(centerC, centerR, Color(0xFFFFFFFF)),
                PixelItem(centerC - 1, centerR, Color(0xFFFEF08A)),
                PixelItem(centerC + 1, centerR, Color(0xFFFEF08A)),
                PixelItem(centerC, centerR - 1, Color(0xFFFEF08A)),
                PixelItem(centerC, centerR + 1, Color(0xFFFEF08A)),
                PixelItem(centerC, centerR - 2, Color(0xFFFBBF24)),
                PixelItem(centerC, centerR - 3, Color(0xFFF59E0B)),
                PixelItem(centerC, centerR + 2, Color(0xFFFBBF24)),
                PixelItem(centerC, centerR + 3, Color(0xFFF59E0B)),
                PixelItem(centerC - 2, centerR, Color(0xFFFBBF24)),
                PixelItem(centerC - 3, centerR, Color(0xFFF59E0B)),
                PixelItem(centerC + 2, centerR, Color(0xFFFBBF24)),
                PixelItem(centerC + 3, centerR, Color(0xFFF59E0B)),
                PixelItem(centerC - 1, centerR - 1, Color(0xFFFBBF24)),
                PixelItem(centerC + 1, centerR - 1, Color(0xFFFBBF24)),
                PixelItem(centerC - 1, centerR + 1, Color(0xFFFBBF24)),
                PixelItem(centerC + 1, centerR + 1, Color(0xFFFBBF24))
            )
            when (f) {
                0 -> {
                    list.add(PixelItem(centerC - 4, centerR - 4, Color(0xFFFEF08A)))
                    list.add(PixelItem(centerC + 4, centerR + 3, Color(0xFFFFFFFF)))
                }
                1 -> {
                    list.add(PixelItem(centerC - 5, centerR - 3, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 4, centerR - 4, Color(0xFFFEF08A)))
                    list.add(PixelItem(centerC, centerR - 4, Color(0xFFFFFFFF)))
                }
                2 -> {
                    list.add(PixelItem(centerC + 4, centerR - 5, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 4, centerR + 3, Color(0xFFFEF08A)))
                    list.add(PixelItem(centerC + 4, centerR, Color(0xFFFFFFFF)))
                }
                else -> {
                    list.add(PixelItem(centerC + 3, centerR - 4, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 3, centerR + 2, Color(0xFFFBBF24)))
                    list.add(PixelItem(centerC, centerR + 4, Color(0xFFFFFFFF)))
                }
            }
            list
        }
        "click_spark" -> {
            val list = mutableListOf(
                PixelItem(centerC, centerR, Color(0xFFFFFFFF)),
                PixelItem(centerC - 1, centerR, Color(0xFFC084FC)),
                PixelItem(centerC + 1, centerR, Color(0xFFC084FC)),
                PixelItem(centerC, centerR - 1, Color(0xFFC084FC)),
                PixelItem(centerC, centerR + 1, Color(0xFFC084FC)),
                PixelItem(centerC, centerR - 2, Color(0xFFA855F7)),
                PixelItem(centerC, centerR + 2, Color(0xFFA855F7)),
                PixelItem(centerC - 2, centerR, Color(0xFFA855F7)),
                PixelItem(centerC + 2, centerR, Color(0xFFA855F7))
            )
            when (f) {
                0 -> {
                    list.add(PixelItem(centerC - 3, centerR - 3, Color(0xFF22D3EE)))
                    list.add(PixelItem(centerC + 3, centerR + 3, Color(0xFF67E8F9)))
                    list.add(PixelItem(centerC + 3, centerR - 3, Color(0xFFFDE047)))
                    list.add(PixelItem(centerC - 3, centerR + 3, Color(0xFFF59E0B)))
                }
                1 -> {
                    list.add(PixelItem(centerC - 4, centerR - 4, Color(0xFF67E8F9)))
                    list.add(PixelItem(centerC + 4, centerR + 4, Color(0xFF22D3EE)))
                    list.add(PixelItem(centerC + 4, centerR - 4, Color(0xFFF59E0B)))
                    list.add(PixelItem(centerC - 4, centerR + 4, Color(0xFFFDE047)))
                    list.add(PixelItem(centerC - 2, centerR + 2, Color(0xFFE879F9)))
                }
                2 -> {
                    list.add(PixelItem(centerC - 3, centerR - 4, Color(0xFF22D3EE)))
                    list.add(PixelItem(centerC + 3, centerR + 4, Color(0xFF67E8F9)))
                    list.add(PixelItem(centerC + 4, centerR - 3, Color(0xFFFDE047)))
                    list.add(PixelItem(centerC - 4, centerR + 3, Color(0xFFF59E0B)))
                    list.add(PixelItem(centerC + 2, centerR - 2, Color(0xFFE879F9)))
                }
                else -> {
                    list.add(PixelItem(centerC - 4, centerR - 3, Color(0xFF67E8F9)))
                    list.add(PixelItem(centerC + 4, centerR + 3, Color(0xFF22D3EE)))
                    list.add(PixelItem(centerC + 3, centerR - 4, Color(0xFFF59E0B)))
                    list.add(PixelItem(centerC - 3, centerR + 4, Color(0xFFFDE047)))
                }
            }
            list
        }
        "click_bubble" -> {
            val list = mutableListOf(
                PixelItem(centerC - 1, centerR - 2, Color(0xFF38BDF8)),
                PixelItem(centerC, centerR - 2, Color(0xFF38BDF8)),
                PixelItem(centerC + 1, centerR - 2, Color(0xFF818CF8)),
                PixelItem(centerC - 2, centerR - 1, Color(0xFF38BDF8)),
                PixelItem(centerC + 2, centerR - 1, Color(0xFFF472B6)),
                PixelItem(centerC - 2, centerR, Color(0xFF38BDF8)),
                PixelItem(centerC + 2, centerR, Color(0xFFF472B6)),
                PixelItem(centerC - 2, centerR + 1, Color(0xFF818CF8)),
                PixelItem(centerC + 2, centerR + 1, Color(0xFFF472B6)),
                PixelItem(centerC - 1, centerR + 2, Color(0xFF818CF8)),
                PixelItem(centerC, centerR + 2, Color(0xFFF472B6)),
                PixelItem(centerC + 1, centerR + 2, Color(0xFFF472B6)),
                PixelItem(centerC - 1, centerR - 1, Color(0xFFFFFFFF)),
                PixelItem(centerC, centerR - 1, Color(0xFFE0F2FE)),
                PixelItem(centerC - 1, centerR, Color(0xFFE0F2FE)),
                PixelItem(centerC, centerR, Color(0x66BAE6FD)),
                PixelItem(centerC + 1, centerR, Color(0x66FCE7F3))
            )
            val b1Y = centerR - 3 - f
            list.add(PixelItem(centerC + 3, b1Y, Color(0xFF38BDF8)))
            list.add(PixelItem(centerC + 4, b1Y, Color(0xFFFFFFFF)))
            list.add(PixelItem(centerC + 3, b1Y + 1, Color(0xFFF472B6)))
            val b2Y = centerR + 3 - f
            list.add(PixelItem(centerC - 3, b2Y, Color(0xFF06B6D4)))
            list.add(PixelItem(centerC - 3, b2Y + 1, Color(0xFFFFFFFF)))
            list
        }
        "click_lightning" -> {
            val list = mutableListOf<PixelItem>()
            when (f) {
                0 -> {
                    list.add(PixelItem(centerC - 1, centerR - 4, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 2, centerR - 3, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC - 2, centerR - 2, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 1, centerR - 1, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC, centerR - 1, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 1, centerR, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC - 2, centerR + 1, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 3, centerR + 2, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC - 2, centerR + 3, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 2, centerR - 3, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 3, centerR - 2, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 2, centerR - 1, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 1, centerR, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 2, centerR + 1, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 3, centerR + 2, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC - 4, centerR - 2, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 4, centerR, Color(0xFFFACC15)))
                }
                1 -> {
                    list.add(PixelItem(centerC, centerR - 4, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 1, centerR - 3, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC - 1, centerR - 2, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC, centerR - 1, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC - 1, centerR, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 2, centerR + 1, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC - 1, centerR + 2, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 2, centerR + 3, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC + 1, centerR - 3, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 2, centerR - 2, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 3, centerR - 1, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 2, centerR, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 1, centerR + 1, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 2, centerR + 2, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 3, centerR - 3, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC + 4, centerR - 1, Color(0xFF38BDF8)))
                }
                2 -> {
                    list.add(PixelItem(centerC - 1, centerR - 4, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC, centerR - 3, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 1, centerR - 2, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC - 2, centerR - 1, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 1, centerR, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC, centerR + 1, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 1, centerR + 2, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC, centerR + 3, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 2, centerR - 4, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 1, centerR - 3, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 2, centerR - 2, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 3, centerR - 1, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 2, centerR, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 3, centerR + 1, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC - 4, centerR + 1, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 4, centerR + 3, Color(0xFFFACC15)))
                }
                else -> {
                    list.add(PixelItem(centerC - 2, centerR - 4, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 1, centerR - 3, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC, centerR - 2, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 1, centerR - 1, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC - 1, centerR, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 2, centerR + 1, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC - 3, centerR + 2, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 2, centerR + 3, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC + 3, centerR - 3, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 2, centerR - 2, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 1, centerR - 1, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 2, centerR, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 3, centerR + 1, Color(0xFF38BDF8)))
                    list.add(PixelItem(centerC + 2, centerR + 2, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 3, centerR - 1, Color(0xFFFACC15)))
                    list.add(PixelItem(centerC + 4, centerR - 2, Color(0xFF38BDF8)))
                }
            }
            list
        }
        else -> {
            val list = mutableListOf(
                PixelItem(centerC - 2, centerR - 3, Color(0xFF9F1239)),
                PixelItem(centerC - 1, centerR - 3, Color(0xFF9F1239)),
                PixelItem(centerC + 1, centerR - 3, Color(0xFF9F1239)),
                PixelItem(centerC + 2, centerR - 3, Color(0xFF9F1239)),
                PixelItem(centerC - 3, centerR - 2, Color(0xFF9F1239)),
                PixelItem(centerC + 3, centerR - 2, Color(0xFF9F1239)),
                PixelItem(centerC - 3, centerR - 1, Color(0xFF9F1239)),
                PixelItem(centerC + 3, centerR - 1, Color(0xFF9F1239)),
                PixelItem(centerC - 2, centerR, Color(0xFF9F1239)),
                PixelItem(centerC + 2, centerR, Color(0xFF9F1239)),
                PixelItem(centerC - 1, centerR + 1, Color(0xFF9F1239)),
                PixelItem(centerC + 1, centerR + 1, Color(0xFF9F1239)),
                PixelItem(centerC, centerR + 2, Color(0xFF9F1239)),
                PixelItem(centerC - 2, centerR - 2, Color(0xFFF43F5E)),
                PixelItem(centerC - 1, centerR - 2, Color(0xFFF43F5E)),
                PixelItem(centerC + 1, centerR - 2, Color(0xFFF43F5E)),
                PixelItem(centerC + 2, centerR - 2, Color(0xFFF43F5E)),
                PixelItem(centerC - 2, centerR - 1, Color(0xFFF43F5E)),
                PixelItem(centerC - 1, centerR - 1, Color(0xFFF43F5E)),
                PixelItem(centerC, centerR - 1, Color(0xFFF43F5E)),
                PixelItem(centerC + 1, centerR - 1, Color(0xFFF43F5E)),
                PixelItem(centerC + 2, centerR - 1, Color(0xFFF43F5E)),
                PixelItem(centerC - 1, centerR, Color(0xFFF43F5E)),
                PixelItem(centerC, centerR, Color(0xFFF43F5E)),
                PixelItem(centerC + 1, centerR, Color(0xFFF43F5E)),
                PixelItem(centerC, centerR + 1, Color(0xFFF43F5E)),
                PixelItem(centerC - 2, centerR - 2, Color(0xFFFFFFFF)),
                PixelItem(centerC - 1, centerR - 2, Color(0xFFFFE4E6)),
                PixelItem(centerC - 2, centerR - 1, Color(0xFFFFE4E6))
            )
            when (f) {
                0 -> {
                    list.add(PixelItem(centerC - 4, centerR - 2, Color(0xFFFDA4AF)))
                    list.add(PixelItem(centerC + 4, centerR - 3, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 5, centerR - 2, Color(0xFFFDA4AF)))
                }
                1 -> {
                    list.add(PixelItem(centerC - 4, centerR - 3, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 4, centerR - 4, Color(0xFFFDA4AF)))
                    list.add(PixelItem(centerC + 5, centerR - 3, Color(0xFFFFFFFF)))
                }
                2 -> {
                    list.add(PixelItem(centerC - 5, centerR - 4, Color(0xFFFDA4AF)))
                    list.add(PixelItem(centerC + 4, centerR - 5, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC - 3, centerR + 2, Color(0xFFFDA4AF)))
                }
                else -> {
                    list.add(PixelItem(centerC - 4, centerR - 5, Color(0xFFFFFFFF)))
                    list.add(PixelItem(centerC + 5, centerR - 4, Color(0xFFFDA4AF)))
                    list.add(PixelItem(centerC - 3, centerR + 1, Color(0xFFFFFFFF)))
                }
            }
            list
        }
    }
}

internal fun DrawScope.drawPixelClickEffect(
    effectId: String,
    pixelSize: Float,
    animFrame: Int,
    originX: Float = 0f,
    originY: Float = 0f
) {
    val items = getPixelClickEffectItems(effectId, animFrame, centerC = 6, centerR = 6)
    for (p in items) {
        drawRect(
            color = p.color,
            topLeft = Offset(originX + p.c * pixelSize, originY + p.r * pixelSize),
            size = Size(pixelSize, pixelSize)
        )
    }
}

internal fun DrawScope.drawPixelClickEffectAboveFox(
    effectId: String,
    pixelSize: Float,
    animFrame: Int,
    headOffset: Int = 0,
    popProgress: Float = 0f,
    isPopping: Boolean = true,
    offsetX: Float = 0f
) {
    val progress = popProgress.coerceIn(0f, 1f)

    val popScale = if (isPopping) {
        when {
            progress < 0.18f -> 0.35f + (1.30f - 0.35f) * (progress / 0.18f)
            progress < 0.36f -> 1.30f - (1.30f - 0.95f) * ((progress - 0.18f) / 0.18f)
            progress < 0.50f -> 0.95f + (1.00f - 0.95f) * ((progress - 0.36f) / 0.14f)
            else -> 1.0f - (1.0f - 0.20f) * ((progress - 0.50f) / 0.50f)
        }
    } else {
        1.0f + 0.05f * sin(animFrame * Math.PI / 2.0).toFloat()
    }

    val popAlpha = if (isPopping) {
        if (progress > 0.45f) ((1.0f - progress) / 0.55f).coerceIn(0f, 1f) else 1.0f
    } else {
        1.0f
    }
    if (popAlpha <= 0.01f) return

    val verticalRise = if (isPopping) {
        if (progress < 0.25f) {
            val t = progress / 0.25f
            -3.0f * (1f - (1f - t) * (1f - t))
        } else {
            val t = (progress - 0.25f) / 0.75f
            -3.0f - 3.2f * t
        }
    } else {
        sin(animFrame * Math.PI / 2.0).toFloat() * 0.8f
    }

    val horizontalSway = if (isPopping) {
        sin(progress * Math.PI * 2.0).toFloat() * 0.75f
    } else 0f

    val centerCol = 8f + horizontalSway + offsetX
    val centerRow = -1.8f + headOffset + verticalRise

    val (scaleX, scaleY) = if (effectId == "click_bubble" && isPopping && progress < 0.42f) {
        if (progress < 0.18f) {
            Pair(popScale * 1.25f, popScale * 0.80f)
        } else {
            Pair(popScale * 0.86f, popScale * 1.18f)
        }
    } else {
        Pair(popScale, popScale)
    }

    scale(
        scaleX = scaleX,
        scaleY = scaleY,
        pivot = Offset(centerCol * pixelSize, centerRow * pixelSize)
    ) {
        val items = getPixelClickEffectItems(
            effectId = effectId,
            animFrame = animFrame,
            centerC = centerCol.toInt(),
            centerR = centerRow.toInt()
        )
        for (p in items) {
            drawRect(
                color = p.color.copy(alpha = p.color.alpha * popAlpha),
                topLeft = Offset(p.c * pixelSize, p.r * pixelSize),
                size = Size(pixelSize, pixelSize)
            )
        }

        if (isPopping && progress in 0.04f..0.75f) {
            drawDynamicBurstParticles(
                effectId = effectId,
                centerCol = centerCol,
                centerRow = centerRow,
                pixelSize = pixelSize,
                progress = progress,
                alpha = popAlpha
            )
        }
    }
}

private fun DrawScope.drawDynamicBurstParticles(
    effectId: String,
    centerCol: Float,
    centerRow: Float,
    pixelSize: Float,
    progress: Float,
    alpha: Float
) {
    val dist = progress * 4.5f
    val f = ((progress * 10).toInt()) % 2

    when (effectId) {
        "click_heart" -> {
            val pink = Color(0xFFF472B6).copy(alpha = alpha)
            val rose = Color(0xFFFDA4AF).copy(alpha = alpha)
            val white = Color(0xFFFFFFFF).copy(alpha = alpha)

            drawRect(color = pink, topLeft = Offset((centerCol - 3f - dist * 0.9f) * pixelSize, (centerRow - 2f - dist * 1.2f) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = white, topLeft = Offset((centerCol - 4f - dist * 0.9f) * pixelSize, (centerRow - 3f - dist * 1.2f) * pixelSize), size = Size(pixelSize, pixelSize))

            drawRect(color = rose, topLeft = Offset((centerCol + 3f + dist * 0.9f) * pixelSize, (centerRow - 3f - dist * 1.3f) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = white, topLeft = Offset((centerCol + 4f + dist * 0.9f) * pixelSize, (centerRow - 4f - dist * 1.3f) * pixelSize), size = Size(pixelSize, pixelSize))

            drawRect(color = pink, topLeft = Offset((centerCol - 2f - dist * 0.5f) * pixelSize, (centerRow + 2f - dist * 0.4f) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = rose, topLeft = Offset((centerCol + 2f + dist * 0.5f) * pixelSize, (centerRow + 2f - dist * 0.4f) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "click_star" -> {
            val gold = Color(0xFFFBBF24).copy(alpha = alpha)
            val lightGold = Color(0xFFFEF08A).copy(alpha = alpha)
            val white = Color(0xFFFFFFFF).copy(alpha = alpha)

            val d1 = dist * 1.3f
            drawRect(color = lightGold, topLeft = Offset((centerCol - 3f - d1) * pixelSize, (centerRow - 3f - d1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = white, topLeft = Offset((centerCol - 4f - d1) * pixelSize, (centerRow - 3f - d1) * pixelSize), size = Size(pixelSize, pixelSize))

            drawRect(color = lightGold, topLeft = Offset((centerCol + 3f + d1) * pixelSize, (centerRow - 3f - d1) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = white, topLeft = Offset((centerCol + 4f + d1) * pixelSize, (centerRow - 3f - d1) * pixelSize), size = Size(pixelSize, pixelSize))

            drawRect(color = gold, topLeft = Offset((centerCol - 3f - d1) * pixelSize, (centerRow + 3f + d1 * 0.7f) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = gold, topLeft = Offset((centerCol + 3f + d1) * pixelSize, (centerRow + 3f + d1 * 0.7f) * pixelSize), size = Size(pixelSize, pixelSize))

            drawRect(color = white, topLeft = Offset(centerCol * pixelSize, (centerRow - 4f - d1 * 1.2f) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "click_spark" -> {
            val cyan = Color(0xFF22D3EE).copy(alpha = alpha)
            val purple = Color(0xFFA855F7).copy(alpha = alpha)
            val magenta = Color(0xFFF472B6).copy(alpha = alpha)
            val gold = Color(0xFFFDE047).copy(alpha = alpha)
            val white = Color(0xFFFFFFFF).copy(alpha = alpha)

            val d = dist * 1.4f
            drawRect(color = cyan, topLeft = Offset((centerCol - 3f - d) * pixelSize, (centerRow - 2f - d * 0.8f) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = gold, topLeft = Offset((centerCol + 3f + d) * pixelSize, (centerRow - 2f - d * 0.8f) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = magenta, topLeft = Offset((centerCol - 2f - d * 0.7f) * pixelSize, (centerRow + 2f + d * 0.6f) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = cyan, topLeft = Offset((centerCol + 2f + d * 0.7f) * pixelSize, (centerRow + 2f + d * 0.6f) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = white, topLeft = Offset(centerCol * pixelSize, (centerRow - 4f - d * 1.3f) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = purple, topLeft = Offset(centerCol * pixelSize, (centerRow + 3f + d * 0.9f) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "click_bubble" -> {
            val blue = Color(0xFF38BDF8).copy(alpha = alpha)
            val pink = Color(0xFFF472B6).copy(alpha = alpha)
            val white = Color(0xFFFFFFFF).copy(alpha = alpha)

            val d = dist * 1.1f
            val b1Y = centerRow - 3f - d * 1.2f
            drawRect(color = blue, topLeft = Offset((centerCol + 3f + d * 0.7f) * pixelSize, b1Y * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = white, topLeft = Offset((centerCol + 4f + d * 0.7f) * pixelSize, (b1Y - 0.5f) * pixelSize), size = Size(pixelSize * 0.8f, pixelSize * 0.8f))

            val b2Y = centerRow - 2f - d * 0.9f
            drawRect(color = pink, topLeft = Offset((centerCol - 3f - d * 0.8f) * pixelSize, b2Y * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = white, topLeft = Offset((centerCol - 3f - d * 0.8f) * pixelSize, (b2Y - 0.5f) * pixelSize), size = Size(pixelSize * 0.8f, pixelSize * 0.8f))

            drawRect(color = blue, topLeft = Offset((centerCol - 1f - d * 0.3f) * pixelSize, (centerRow - 5f - d * 1.5f) * pixelSize), size = Size(pixelSize, pixelSize))
        }
        "click_lightning" -> {
            val yellow = Color(0xFFFDE047).copy(alpha = alpha)
            val cyan = Color(0xFF38BDF8).copy(alpha = alpha)
            val white = Color(0xFFFFFFFF).copy(alpha = alpha)

            val zap = if (f == 0) 1f else -1f
            val d = dist * 1.2f
            drawRect(color = yellow, topLeft = Offset((centerCol - 4f - d * 0.8f) * pixelSize, (centerRow - 2f + zap) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = white, topLeft = Offset((centerCol - 3f - d * 0.8f) * pixelSize, (centerRow - 3f + zap) * pixelSize), size = Size(pixelSize, pixelSize))

            drawRect(color = cyan, topLeft = Offset((centerCol + 4f + d * 0.8f) * pixelSize, (centerRow - 1f - zap) * pixelSize), size = Size(pixelSize, pixelSize))
            drawRect(color = white, topLeft = Offset((centerCol + 3f + d * 0.8f) * pixelSize, (centerRow - 2f - zap) * pixelSize), size = Size(pixelSize, pixelSize))

            drawRect(color = yellow, topLeft = Offset((centerCol + zap * 2f) * pixelSize, (centerRow - 4f - d * 1.1f) * pixelSize), size = Size(pixelSize, pixelSize))
        }
    }
}

internal fun DrawScope.drawPixelPet(
    petId: String,
    pixelSize: Float,
    petFrame: Int,
    originX: Float = 0f,
    originY: Float = 0f
) {
    val isFlap = (petFrame % 2 == 1)
    val petPixels = when (petId) {
        "pet_dragon" -> {
            val wingRow = if (isFlap) 2 else 3
            val fireColor = if (isFlap) Color(0xFFEA580C) else Color(0xFFFDE047)
            listOf(
                PixelItem(2, 0, Color(0xFFFBBF24)), PixelItem(4, 0, Color(0xFFFBBF24)),
                PixelItem(1, 1, Color(0xFFD97706)), PixelItem(2, 1, Color(0xFFF59E0B)), PixelItem(3, 1, Color(0xFFF59E0B)), PixelItem(4, 1, Color(0xFFF59E0B)),
                PixelItem(1, 2, Color(0xFFF59E0B)), PixelItem(2, 2, Color(0xFF10B981)), PixelItem(3, 2, Color(0xFFF59E0B)), PixelItem(4, 2, Color(0xFFF59E0B)), PixelItem(5, 2, Color(0xFFF59E0B)),
                PixelItem(0, wingRow, Color(0xFFFDE047)), PixelItem(1, wingRow, Color(0xFFFBBF24)),
                PixelItem(2, 3, Color(0xFFEF4444)), PixelItem(3, 3, Color(0xFFF59E0B)), PixelItem(4, 3, Color(0xFFF59E0B)),
                PixelItem(2, 4, Color(0xFFEF4444)), PixelItem(3, 4, Color(0xFFF59E0B)), PixelItem(6, 4, fireColor),
                PixelItem(3, 5, Color(0xFFD97706)), PixelItem(4, 5, Color(0xFFF59E0B)),
                PixelItem(5, 6, Color(0xFFF59E0B)), PixelItem(6, 6, Color(0xFFFBBF24))
            )
        }
        "pet_fairy" -> {
            val wingY = if (isFlap) 2 else 3
            val wandSpark = if (isFlap) Color(0xFFFEF08A) else Color(0xFFFDE047)
            val hair = Color(0xFFFDE047)
            val skin = Color(0xFFFFEDD5)
            val dress = Color(0xFF34D399)
            val wing = Color(0xFFBAE6FD)
            listOf(
                // Golden hair + face
                PixelItem(3, 0, hair), PixelItem(4, 0, hair),
                PixelItem(3, 1, skin), PixelItem(4, 1, skin),
                // Translucent fluttering fairy wings
                PixelItem(0, 1, wing), PixelItem(1, 1, Color.White), PixelItem(6, 1, Color.White), PixelItem(7, 1, wing),
                PixelItem(0, wingY, wing), PixelItem(1, wingY, wing), PixelItem(6, wingY, wing), PixelItem(7, wingY, wing),
                // Leaf-green fairy dress
                PixelItem(2, 2, Color(0xFF10B981)), PixelItem(3, 2, dress), PixelItem(4, 2, dress), PixelItem(5, 2, Color(0xFF10B981)),
                PixelItem(2, 3, dress), PixelItem(3, 3, Color(0xFF6EE7B7)), PixelItem(4, 3, Color(0xFF6EE7B7)), PixelItem(5, 3, dress),
                PixelItem(3, 4, Color(0xFF059669)), PixelItem(4, 4, Color(0xFF059669)),
                // Star wand sparkle
                PixelItem(7, if (isFlap) 3 else 4, wandSpark), PixelItem(1, 5, Color(0xFFFEF08A))
            )
        }
        "pet_bluebird" -> {
            val wingShift = if (isFlap) -1 else 0
            listOf(
                PixelItem(4, 0, Color(0xFF047857)), PixelItem(5, 0, Color(0xFF047857)),
                PixelItem(3, 1, Color(0xFF34D399)), PixelItem(4, 1, Color(0xFF047857)), PixelItem(5, 1, Color(0xFF0F172A)), PixelItem(6, 1, Color(0xFF34D399)),
                PixelItem(2, 2, Color(0xFF34D399)), PixelItem(3, 2, Color(0xFF34D399)), PixelItem(4, 2, Color(0xFF34D399)), PixelItem(7, 2, Color(0xFFF59E0B)),
                PixelItem(1 + wingShift, 3, Color(0xFF047857)), PixelItem(2, 3, Color(0xFFFFFFFF)), PixelItem(3, 3, Color(0xFFFFFFFF)), PixelItem(4, 3, Color(0xFF34D399)),
                PixelItem(1 + wingShift, 4, Color(0xFF047857)), PixelItem(2, 4, Color(0xFF34D399)), PixelItem(3, 4, Color(0xFF34D399)),
                PixelItem(0, 5, Color(0xFF047857)), PixelItem(1, 5, Color(0xFF34D399))
            )
        }
        "pet_ghost" -> {
            val waveShift = if (isFlap) 1 else 0
            listOf(
                PixelItem(2, 0, Color(0xFFF8FAFC)), PixelItem(3, 0, Color(0xFFF8FAFC)), PixelItem(4, 0, Color(0xFFF8FAFC)),
                PixelItem(1, 1, Color(0xFFF8FAFC)), PixelItem(2, 1, Color(0xFFFFFFFF)), PixelItem(3, 1, Color(0xFFFFFFFF)), PixelItem(4, 1, Color(0xFFFFFFFF)), PixelItem(5, 1, Color(0xFFF8FAFC)),
                PixelItem(1, 2, Color(0xFFF8FAFC)), PixelItem(2, 2, Color(0xFF0F172A)), PixelItem(3, 2, Color(0xFFFFFFFF)), PixelItem(4, 2, Color(0xFF0F172A)), PixelItem(5, 2, Color(0xFFF8FAFC)),
                PixelItem(1, 3, Color(0xFFFDA4AF)), PixelItem(2, 3, Color(0xFFFFFFFF)), PixelItem(3, 3, Color(0xFFFFFFFF)), PixelItem(4, 3, Color(0xFFFFFFFF)), PixelItem(5, 3, Color(0xFFFDA4AF)),
                PixelItem(1, 4, Color(0xFFF8FAFC)), PixelItem(2, 4, Color(0xFFF8FAFC)), PixelItem(3, 4, Color(0xFFF8FAFC)), PixelItem(4, 4, Color(0xFFF8FAFC)), PixelItem(5, 4, Color(0xFFF8FAFC)),
                PixelItem(1, 5, Color(0xFFE2E8F0)), PixelItem(2, 5, Color(0xFFF8FAFC)), PixelItem(3, 5, Color(0xFFE2E8F0)), PixelItem(4, 5, Color(0xFFF8FAFC)), PixelItem(5, 5, Color(0xFFE2E8F0)),
                PixelItem(1 + waveShift, 6, Color(0xFFE2E8F0)), PixelItem(3 + waveShift, 6, Color(0xFFE2E8F0)), PixelItem(5 - waveShift, 6, Color(0xFFE2E8F0))
            )
        }
        "pet_ufo" -> {
            val lightRed = if (isFlap) Color(0xFFEF4444) else Color(0xFFFDE047)
            val lightGreen = if (isFlap) Color(0xFF22C55E) else Color(0xFF38BDF8)
            val lightBlue = if (isFlap) Color(0xFF38BDF8) else Color(0xFFEF4444)
            listOf(
                PixelItem(3, 0, Color(0xFF38BDF8)), PixelItem(4, 0, Color(0xFFBAE6FD)),
                PixelItem(2, 1, Color(0xFF38BDF8)), PixelItem(3, 1, Color(0xFFFFFFFF)), PixelItem(4, 1, Color(0xFF38BDF8)), PixelItem(5, 1, Color(0xFF38BDF8)),
                PixelItem(1, 2, Color(0xFF94A3B8)), PixelItem(2, 2, Color(0xFFCBD5E1)), PixelItem(3, 2, Color(0xFFCBD5E1)), PixelItem(4, 2, Color(0xFFCBD5E1)), PixelItem(5, 2, Color(0xFFCBD5E1)), PixelItem(6, 2, Color(0xFF94A3B8)),
                PixelItem(0, 3, lightRed), PixelItem(2, 3, lightGreen), PixelItem(4, 3, Color(0xFFFDE047)), PixelItem(6, 3, lightBlue),
                PixelItem(1, 4, Color(0xFF64748B)), PixelItem(2, 4, Color(0xFF64748B)), PixelItem(3, 4, Color(0xFF64748B)), PixelItem(4, 4, Color(0xFF64748B)), PixelItem(5, 4, Color(0xFF64748B)),
                PixelItem(3, 5, Color(0xFFFEF08A)), PixelItem(4, 5, Color(0xFFFEF08A)),
                PixelItem(2, 6, Color(0xFFFEF9C3)), PixelItem(5, 6, Color(0xFFFEF9C3))
            )
        }
        "pet_phoenix" -> {
            val wingRow = if (isFlap) 1 else 2
            val sparkCol = if (isFlap) 7 else 0
            val flameColor = if (isFlap) Color(0xFFFDE047) else Color(0xFFF97316)
            listOf(
                PixelItem(3, 0, Color(0xFFFDE047)), PixelItem(4, 0, Color(0xFFFBBF24)),
                PixelItem(3, 1, Color(0xFFEA580C)), PixelItem(4, 1, Color(0xFFEA580C)), PixelItem(5, 1, Color(0xFFFACC15)),
                PixelItem(0 + wingRow, wingRow, Color(0xFFEF4444)), PixelItem(1 + wingRow, wingRow, Color(0xFFF97316)), PixelItem(6 - wingRow, wingRow, Color(0xFFF97316)), PixelItem(7 - wingRow, wingRow, Color(0xFFEF4444)),
                PixelItem(2, 2, Color(0xFFDC2626)), PixelItem(3, 2, Color(0xFFEF4444)), PixelItem(4, 2, Color(0xFFEF4444)), PixelItem(5, 2, Color(0xFFDC2626)),
                PixelItem(3, 3, Color(0xFFF59E0B)), PixelItem(4, 3, Color(0xFFF59E0B)),
                PixelItem(2, 4, Color(0xFFEA580C)), PixelItem(5, 4, Color(0xFFEA580C)),
                PixelItem(1, 5, flameColor), PixelItem(3, 5, Color(0xFFEA580C)), PixelItem(4, 5, Color(0xFFEA580C)), PixelItem(6, 5, flameColor),
                PixelItem(sparkCol, 6, Color(0xFFFEF08A)), PixelItem(2, 6, flameColor), PixelItem(5, 6, flameColor)
            )
        }
        "pet_cat_angel" -> {
            val wingY = if (isFlap) 1 else 2
            listOf(
                PixelItem(3, 0, Color(0xFFFDE047)), PixelItem(4, 0, Color(0xFFFDE047)),
                PixelItem(2, 1, Color(0xFFFDA4AF)), PixelItem(5, 1, Color(0xFFFDA4AF)),
                PixelItem(2, 2, Color(0xFFFFFFFF)), PixelItem(3, 2, Color(0xFF0F172A)), PixelItem(4, 2, Color(0xFF0F172A)), PixelItem(5, 2, Color(0xFFFFFFFF)),
                PixelItem(0, wingY, Color(0xFFE0F2FE)), PixelItem(1, wingY, Color(0xFFBAE6FD)), PixelItem(6, wingY, Color(0xFFBAE6FD)), PixelItem(7, wingY, Color(0xFFE0F2FE)),
                PixelItem(2, 3, Color(0xFFFFFFFF)), PixelItem(3, 3, Color(0xFFFDA4AF)), PixelItem(4, 3, Color(0xFFFDA4AF)), PixelItem(5, 3, Color(0xFFFFFFFF)),
                PixelItem(3, 4, Color(0xFFFFFFFF)), PixelItem(4, 4, Color(0xFFFFFFFF)),
                PixelItem(6, 4, Color(0xFFE2E8F0)), PixelItem(7, 3, Color(0xFFE2E8F0))
            )
        }
        "pet_shiba_cloud" -> {
            val puff = if (isFlap) 1 else 0
            val shiba = Color(0xFFEA580C)
            val shibaLight = Color(0xFFFB923C)
            val cream = Color(0xFFFEF3C7)
            val nose = Color(0xFF0F172A)
            listOf(
                // Pointy Shiba ears
                PixelItem(2, 0, shiba), PixelItem(5, 0, shiba),
                // Head + eyes
                PixelItem(2, 1, shibaLight), PixelItem(3, 1, nose), PixelItem(4, 1, shibaLight), PixelItem(5, 1, nose),
                // Cute white cheeks & nose + curled tail on right
                PixelItem(2, 2, cream), PixelItem(3, 2, cream), PixelItem(4, 2, nose), PixelItem(5, 2, cream), PixelItem(6, 2, shiba),
                // Cozy Shiba paws & body sitting on cloud
                PixelItem(2, 3, shiba), PixelItem(3, 3, cream), PixelItem(4, 3, cream), PixelItem(5, 3, shiba), PixelItem(6, 3, cream),
                // Fluffy pillowy cloud underneath
                PixelItem(1, 4, Color.White), PixelItem(2, 4, Color.White), PixelItem(3, 4, Color.White), PixelItem(4, 4, Color.White), PixelItem(5, 4, Color.White), PixelItem(6, 4, Color.White),
                PixelItem(0 + puff, 5, Color(0xFFE0F2FE)), PixelItem(1, 5, Color.White), PixelItem(2, 5, Color(0xFFBAE6FD)), PixelItem(3, 5, Color.White), PixelItem(4, 5, Color(0xFFBAE6FD)), PixelItem(5, 5, Color.White), PixelItem(6, 5, Color(0xFFE0F2FE))
            )
        }
        "pet_slime" -> {
            val topR = if (isFlap) 0 else 1
            val squishW = if (isFlap) 1 else 0
            listOf(
                PixelItem(3, topR, Color(0xFF5EEAD4)), PixelItem(4, topR, Color(0xFFFFFFFF)),
                PixelItem(2, 1 + topR, Color(0xFF2DD4BF)), PixelItem(3, 1 + topR, Color(0xFF2DD4BF)), PixelItem(4, 1 + topR, Color(0xFF5EEAD4)), PixelItem(5, 1 + topR, Color(0xFF2DD4BF)),
                PixelItem(1 - squishW, 2 + topR, Color(0xFF14B8A6)), PixelItem(2, 2 + topR, Color(0xFF0F172A)), PixelItem(3, 2 + topR, Color(0xFFF472B6)), PixelItem(4, 2 + topR, Color(0xFF0F172A)), PixelItem(5, 2 + topR, Color(0xFFF472B6)), PixelItem(6 + squishW, 2 + topR, Color(0xFF14B8A6)),
                PixelItem(1 - squishW, 3 + topR, Color(0xFF14B8A6)), PixelItem(2, 3 + topR, Color(0xFF2DD4BF)), PixelItem(3, 3 + topR, Color(0xFF2DD4BF)), PixelItem(4, 3 + topR, Color(0xFF2DD4BF)), PixelItem(5, 3 + topR, Color(0xFF2DD4BF)), PixelItem(6 + squishW, 3 + topR, Color(0xFF14B8A6)),
                PixelItem(2, 4 + topR, Color(0xFF0D9488)), PixelItem(3, 4 + topR, Color(0xFF0D9488)), PixelItem(4, 4 + topR, Color(0xFF0D9488)), PixelItem(5, 4 + topR, Color(0xFF0D9488))
            )
        }
        "pet_bat" -> {
            val wingRow = if (isFlap) 1 else 2
            listOf(
                PixelItem(2, 0, Color(0xFF581C87)), PixelItem(5, 0, Color(0xFF581C87)),
                PixelItem(2, 1, Color(0xFF6B21A8)), PixelItem(3, 1, Color(0xFFFDE047)), PixelItem(4, 1, Color(0xFFFDE047)), PixelItem(5, 1, Color(0xFF6B21A8)),
                PixelItem(3, 2, Color(0xFFFFFFFF)), PixelItem(4, 2, Color(0xFFFFFFFF)),
                PixelItem(0, wingRow, Color(0xFF3B0764)), PixelItem(1, wingRow, Color(0xFF581C87)), PixelItem(6, wingRow, Color(0xFF581C87)), PixelItem(7, wingRow, Color(0xFF3B0764)),
                PixelItem(3, 3, Color(0xFFEF4444)), PixelItem(4, 3, Color(0xFFEF4444)),
                PixelItem(2, 4, Color(0xFF581C87)), PixelItem(3, 4, Color(0xFF6B21A8)), PixelItem(4, 4, Color(0xFF6B21A8)), PixelItem(5, 4, Color(0xFF581C87))
            )
        }
        "pet_moon_rabbit" -> {
            val moonSparkle = if (isFlap) Color(0xFFFEF08A) else Color(0xFFFACC15)
            listOf(
                PixelItem(3, 0, Color(0xFFF472B6)), PixelItem(4, 0, Color(0xFFF472B6)),
                PixelItem(3, 1, Color(0xFFFFFFFF)), PixelItem(4, 1, Color(0xFFFFFFFF)),
                PixelItem(2, 2, Color(0xFFFFFFFF)), PixelItem(3, 2, Color(0xFF0F172A)), PixelItem(4, 2, Color(0xFF0F172A)), PixelItem(5, 2, Color(0xFFFFFFFF)),
                PixelItem(6, 2, moonSparkle),
                PixelItem(1, 3, Color(0xFFFDE047)), PixelItem(2, 3, Color(0xFFFFFFFF)), PixelItem(3, 3, Color(0xFFFFFFFF)), PixelItem(4, 3, Color(0xFFFFFFFF)), PixelItem(5, 3, Color(0xFFFDE047)),
                PixelItem(0, 4, Color(0xFFFACC15)), PixelItem(1, 4, Color(0xFFFDE047)), PixelItem(5, 4, Color(0xFFFDE047)), PixelItem(6, 4, Color(0xFFFACC15)),
                PixelItem(1, 5, Color(0xFFEAB308)), PixelItem(2, 5, Color(0xFFFACC15)), PixelItem(3, 5, Color(0xFFFACC15)), PixelItem(4, 5, Color(0xFFFACC15)), PixelItem(5, 5, Color(0xFFEAB308))
            )
        }
        "pet_owl" -> {
            val wingRow = if (isFlap) 2 else 3
            val indigo = Color(0xFF312E81)
            val slate = Color(0xFF4338CA)
            val cream = Color(0xFFFEF3C7)
            val gold = Color(0xFFFACC15)
            listOf(
                PixelItem(1, 0, gold), PixelItem(6, 0, gold),
                PixelItem(2, 1, indigo), PixelItem(3, 1, slate), PixelItem(4, 1, slate), PixelItem(5, 1, indigo),
                PixelItem(1, 2, indigo), PixelItem(2, 2, gold), PixelItem(3, 2, Color(0xFF0F172A)), PixelItem(4, 2, gold), PixelItem(5, 2, Color(0xFF0F172A)), PixelItem(6, 2, indigo),
                PixelItem(0, wingRow, slate), PixelItem(7, wingRow, slate),
                PixelItem(2, 3, indigo), PixelItem(3, 3, Color(0xFFF59E0B)), PixelItem(4, 3, Color(0xFFF59E0B)), PixelItem(5, 3, indigo),
                PixelItem(2, 4, indigo), PixelItem(3, 4, cream), PixelItem(4, 4, cream), PixelItem(5, 4, indigo),
                PixelItem(2, 5, slate), PixelItem(3, 5, cream), PixelItem(4, 5, cream), PixelItem(5, 5, slate),
                PixelItem(2, 6, gold), PixelItem(5, 6, gold)
            )
        }
        "pet_koi_lantern" -> {
            val finShift = if (isFlap) 0 else 1
            val red = Color(0xFFEF4444)
            val white = Color(0xFFFFFBEB)
            val gold = Color(0xFFFDE047)
            listOf(
                PixelItem(3, 0, Color(0xFFF59E0B)),
                PixelItem(2, 1, red), PixelItem(3, 1, gold), PixelItem(4, 1, red),
                PixelItem(1, 2, white), PixelItem(2, 2, red), PixelItem(3, 2, white), PixelItem(4, 2, Color(0xFF0F172A)), PixelItem(5, 2, red),
                PixelItem(0, 3 + finShift, gold), PixelItem(1, 3, red), PixelItem(2, 3, white), PixelItem(3, 3, gold), PixelItem(4, 3, white), PixelItem(5, 3, red),
                PixelItem(0, 4 - finShift, red), PixelItem(2, 4, red), PixelItem(3, 4, white), PixelItem(4, 4, red),
                PixelItem(3, 5, gold), PixelItem(3, 6, red)
            )
        }
        "pet_sakura_butterfly" -> {
            val spread = if (isFlap) 0 else 1
            val pink = Color(0xFFF472B6)
            val pale = Color(0xFFFDF2F8)
            val deep = Color(0xFFDB2777)
            val body = Color(0xFF4C1D95)
            listOf(
                PixelItem(2, 0, deep), PixelItem(5, 0, deep),
                PixelItem(0 + spread, 1, pink), PixelItem(1 + spread, 1, pale), PixelItem(3, 1, body), PixelItem(4, 1, body), PixelItem(6 - spread, 1, pale), PixelItem(7 - spread, 1, pink),
                PixelItem(0 + spread, 2, pink), PixelItem(1 + spread, 2, deep), PixelItem(2, 2, pink), PixelItem(3, 2, body), PixelItem(4, 2, body), PixelItem(5, 2, pink), PixelItem(6 - spread, 2, deep), PixelItem(7 - spread, 2, pink),
                PixelItem(1 + spread, 3, pink), PixelItem(2, 3, pale), PixelItem(3, 3, body), PixelItem(4, 3, body), PixelItem(5, 3, pale), PixelItem(6 - spread, 3, pink),
                PixelItem(1 + spread, 4, deep), PixelItem(2, 4, pink), PixelItem(3, 4, body), PixelItem(4, 4, body), PixelItem(5, 4, pink), PixelItem(6 - spread, 4, deep),
                PixelItem(3, 5, Color(0xFFFDE047)), PixelItem(4, 5, Color(0xFFFDE047))
            )
        }
        "pet_astronaut_duck" -> {
            val flameColor = if (isFlap) Color(0xFFF97316) else Color(0xFF38BDF8)
            val glass = Color(0xFFBAE6FD)
            val yellow = Color(0xFFFACC15)
            val orange = Color(0xFFEA580C)
            val white = Color(0xFFF8FAFC)
            listOf(
                PixelItem(2, 0, glass), PixelItem(3, 0, glass), PixelItem(4, 0, glass), PixelItem(5, 0, glass),
                PixelItem(1, 1, glass), PixelItem(2, 1, yellow), PixelItem(3, 1, yellow), PixelItem(4, 1, yellow), PixelItem(5, 1, glass),
                PixelItem(1, 2, glass), PixelItem(2, 2, Color(0xFF0F172A)), PixelItem(3, 2, yellow), PixelItem(4, 2, orange), PixelItem(5, 2, orange), PixelItem(6, 2, glass),
                PixelItem(2, 3, Color(0xFF94A3B8)), PixelItem(3, 3, white), PixelItem(4, 3, white), PixelItem(5, 3, Color(0xFF94A3B8)),
                PixelItem(1, 4, Color(0xFF64748B)), PixelItem(2, 4, white), PixelItem(3, 4, Color(0xFF38BDF8)), PixelItem(4, 4, white), PixelItem(5, 4, white),
                PixelItem(1, 5, flameColor), PixelItem(2, 5, orange), PixelItem(4, 5, orange)
            )
        }
        "pet_kitsune_spirit" -> {
            val glow = if (isFlap) Color(0xFF67E8F9) else Color(0xFFFDA4AF)
            val white = Color(0xFFFFFFFF)
            val crimson = Color(0xFFEF4444)
            listOf(
                PixelItem(2, 0, white), PixelItem(5, 0, white),
                PixelItem(2, 1, crimson), PixelItem(3, 1, white), PixelItem(4, 1, white), PixelItem(5, 1, crimson),
                PixelItem(2, 2, white), PixelItem(3, 2, Color(0xFF0284C7)), PixelItem(4, 2, Color(0xFF0284C7)), PixelItem(5, 2, white),
                PixelItem(3, 3, white), PixelItem(4, 3, crimson),
                PixelItem(1, 4, glow), PixelItem(2, 4, white), PixelItem(3, 4, white), PixelItem(4, 4, white), PixelItem(5, 4, white), PixelItem(6, 4, glow),
                PixelItem(0, 5, white), PixelItem(2, 5, glow), PixelItem(5, 5, glow), PixelItem(7, 5, white),
                PixelItem(1, 6, glow), PixelItem(6, 6, glow)
            )
        }
        "pet_celestial_whale" -> {
            val spout = if (isFlap) 0 else 1
            val deepBlue = Color(0xFF1D4ED8)
            val ocean = Color(0xFF3B82F6)
            val belly = Color(0xFFE0F2FE)
            val star = Color(0xFFFDE047)
            listOf(
                PixelItem(3, spout, Color(0xFF67E8F9)), PixelItem(4, spout, Color(0xFFFFFFFF)),
                PixelItem(2, 2, deepBlue), PixelItem(3, 2, ocean), PixelItem(4, 2, ocean), PixelItem(5, 2, deepBlue),
                PixelItem(0, 2 + spout, deepBlue), PixelItem(1, 3, ocean), PixelItem(2, 3, star), PixelItem(3, 3, ocean), PixelItem(4, 3, Color(0xFF0F172A)), PixelItem(5, 3, ocean), PixelItem(6, 3, deepBlue),
                PixelItem(0, 4 - spout, deepBlue), PixelItem(1, 4, belly), PixelItem(2, 4, belly), PixelItem(3, 4, belly), PixelItem(4, 4, belly), PixelItem(5, 4, belly), PixelItem(6, 4, ocean),
                PixelItem(2, 5, star), PixelItem(3, 5, belly), PixelItem(4, 5, belly), PixelItem(5, 5, Color(0xFF67E8F9))
            )
        }
        else -> emptyList()
    }

    for (p in petPixels) {
        drawRect(
            color = p.color,
            topLeft = Offset(originX + p.c * pixelSize, originY + p.r * pixelSize),
            size = Size(pixelSize, pixelSize)
        )
    }
}

internal fun DrawScope.drawCompanionPets(
    equippedPets: Set<String>,
    equippedPet: String?,
    pixelSize: Float,
    petFrame: Int,
    petSideFactor: Float = 1f
) {
    val petsToDraw = if (equippedPets.isNotEmpty()) equippedPets else (equippedPet?.let { setOf(it) } ?: emptySet())
    if (petsToDraw.isEmpty()) return

    petsToDraw.toList().forEachIndexed { index, petId ->
        val phase = (petFrame * 90 + index * 75) * Math.PI / 180.0
        val hoverBob = sin(phase).toFloat() * 1.5f
        val (posRight, posLeft, baseY) = when (index) {
            0 -> Triple(-5.0f, 13.0f, -4.5f)
            1 -> Triple(13.0f, -5.0f, -4.5f)
            2 -> Triple(3.5f, 4.5f, -7.5f)
            3 -> Triple(-5.5f, 13.5f, 1.5f)
            4 -> Triple(13.5f, -5.5f, 1.5f)
            5 -> Triple(-4.0f, 12.0f, -9.0f)
            6 -> Triple(12.0f, -4.0f, -9.0f)
            else -> Triple(-5.0f - (index - 7) * 2.5f, 13.0f + (index - 7) * 2.5f, -4.5f - (index % 3) * 2f)
        }

        val t = (1.0f - petSideFactor.coerceIn(-1f, 1f)) / 2.0f
        val currentX = posRight + (posLeft - posRight) * t

        val petScaledSize = pixelSize * 0.95f
        val px = currentX * pixelSize
        val py = (baseY + hoverBob) * pixelSize

        val scaleX = if (t < 0.5f) 1.0f else -1.0f
        val petWidthPx = 8f * petScaledSize
        val petHeightPx = 8f * petScaledSize

        scale(
            scaleX = scaleX,
            scaleY = 1f,
            pivot = Offset(px + petWidthPx / 2f, py + petHeightPx / 2f)
        ) {
            drawPixelPet(
                petId = petId,
                pixelSize = petScaledSize,
                petFrame = petFrame + index,
                originX = px,
                originY = py
            )
        }
    }
}

internal fun DrawScope.drawSnowDiveSplash(
    pixelSize: Float,
    progress: Float
) {
    val p = progress.coerceIn(0f, 1f)
    val alpha = (1f - p).coerceIn(0f, 1f)
    if (alpha <= 0.01f) return

    val arcLift = sin(p * Math.PI).toFloat() * 2.6f
    val spread = p * 3.2f
    val snowWhite = Color.White.copy(alpha = alpha)
    val snowShadow = Color(0xFFE2E8F0).copy(alpha = alpha * 0.9f)

    val chips = listOf(
        Triple(3.5f - spread, 10.5f - arcLift, snowWhite),
        Triple(2.0f - spread * 1.15f, 11.5f - arcLift * 0.7f, snowShadow),
        Triple(4.5f - spread * 0.75f, 9.5f - arcLift * 1.2f, snowWhite),
        Triple(11.5f + spread, 10.5f - arcLift, snowWhite),
        Triple(13.0f + spread * 1.15f, 11.5f - arcLift * 0.7f, snowShadow),
        Triple(10.5f + spread * 0.75f, 9.5f - arcLift * 1.2f, snowWhite)
    )

    for ((c, r, color) in chips) {
        drawRect(
            color = color,
            topLeft = Offset(c * pixelSize, r * pixelSize),
            size = Size(pixelSize, pixelSize)
        )
    }
}

