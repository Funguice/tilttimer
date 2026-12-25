package com.example.ui.pet

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.random.Random

internal fun resolveInteractiveFoxPose(foxState: FoxState, equippedPose: String?): String? =
    when (foxState) {
        FoxState.IDLE, FoxState.WALKING -> null
        FoxState.TRANSITION, FoxState.SLEEPING -> equippedPose
    }

internal fun resolveFoxScaleX(foxState: FoxState, isFacingRight: Boolean): Float =
    when (foxState) {
        FoxState.WALKING, FoxState.IDLE -> if (isFacingRight) -1f else 1f
        FoxState.TRANSITION, FoxState.SLEEPING -> 1f
    }

/**
 * Interactive Pixel Art Fox anchored at the bottom bar.
 */
@Composable
fun BottomWalkingFox(
    equippedHeadwear: String? = null,
    equippedAccessory: String? = null,
    equippedPose: String? = null,
    equippedFur: String = "default",
    equippedLegendary: String? = null,
    equippedPet: String? = null,
    equippedPets: Set<String> = emptySet(),
    equippedClickEffect: String = "click_heart",
    barHeight: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    var foxState by remember { mutableStateOf(FoxState.SLEEPING) }
    var isFacingRight by remember { mutableStateOf(true) }
    var currentXFraction by remember { mutableFloatStateOf(0.5f) }
    var walkFrame by remember { mutableIntStateOf(0) }
    var poseFrame by remember { mutableIntStateOf(0) }
    var flameFrame by remember { mutableIntStateOf(0) }
    var petFrame by remember { mutableIntStateOf(0) }
    var effectFrame by remember { mutableIntStateOf(0) }
    var lastTapTime by remember { mutableLongStateOf(0L) }
    var sleepStartTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val jumpAnim = remember { Animatable(0f) }
    val transitionHopAnim = remember { Animatable(0f) }
    val transitionSquashY = remember { Animatable(1f) }
    val transitionRotateDeg = remember { Animatable(0f) }
    val facingAnim = remember { Animatable(1f) }
    val petSideAnim = remember { Animatable(1f) }
    val mainActivePops = remember { mutableStateListOf<ActiveClickPop>() }
    val snowSplashParticles = remember { mutableStateListOf<SnowSplashParticle>() }
    var snowAnimTimeMs by remember { mutableLongStateOf(0L) }
    var transitionPhase by remember { mutableFloatStateOf(1f) }
    val coroutineScope = rememberCoroutineScope()
    val latestEquippedPose by rememberUpdatedState(equippedPose)

    val effectivePets = if (equippedPets.isNotEmpty()) equippedPets else (equippedPet?.let { setOf(it) } ?: emptySet())

    // Smooth continuous pose animation loop (500ms per frame = 2fps)
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(500)
            poseFrame = (poseFrame + 1) % 2
        }
    }

    // Dynamic animation ticker (130ms per frame) for legendary aura / wings / matrix / bloom / crown / tails / orbit
    LaunchedEffect(equippedLegendary) {
        if (equippedLegendary != null) {
            while (isActive) {
                delay(130)
                flameFrame = (flameFrame + 1) % 3
            }
        }
    }

    // Flying pet flap/glow ticker (180ms per frame)
    LaunchedEffect(effectivePets) {
        if (effectivePets.isNotEmpty()) {
            while (isActive) {
                delay(180)
                petFrame = (petFrame + 1) % 4
            }
        }
    }

    // Click effect animation ticker (240ms per frame for readable retro pixel frames)
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(240)
            effectFrame = (effectFrame + 1) % 4
        }
    }

    // Smooth 60fps rise and cleanup of expired pops for main screen fox
    LaunchedEffect(mainActivePops.size) {
        while (mainActivePops.isNotEmpty()) {
            delay(16)
            val now = System.currentTimeMillis()
            mainActivePops.removeAll { now - it.startTime >= 800L }
        }
    }

    // Smooth 60fps outward scatter & cleanup of pixel snow splash chunks
    LaunchedEffect(snowSplashParticles.isNotEmpty()) {
        while (snowSplashParticles.isNotEmpty()) {
            val now = System.currentTimeMillis()
            snowAnimTimeMs = now
            snowSplashParticles.removeAll { now - it.startTimeMs >= SNOW_SPLASH_DURATION_MS }
            delay(16)
        }
    }

    // Match walking facing direction when tapped (IDLE); settle forward when transitioning/sleeping
    LaunchedEffect(isFacingRight, foxState) {
        val target = resolveFoxScaleX(foxState, isFacingRight)
        if (foxState == FoxState.WALKING) {
            if (facingAnim.value != target) {
                transitionSquashY.animateTo(0.86f, tween(40))
                facingAnim.snapTo(target)
                transitionSquashY.animateTo(1.0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            }
        } else {
            facingAnim.snapTo(target)
        }
    }

    // Gentle companion pets float across fox when turning around
    LaunchedEffect(isFacingRight, foxState) {
        val target = if ((foxState == FoxState.WALKING || foxState == FoxState.IDLE) && !isFacingRight) -1f else 1f
        petSideAnim.animateTo(
            targetValue = target,
            animationSpec = tween(durationMillis = 2500, easing = FastOutSlowInEasing)
        )
    }

    // Track sleep start time whenever fox transitions to SLEEPING
    LaunchedEffect(foxState) {
        if (foxState == FoxState.SLEEPING) {
            sleepStartTime = System.currentTimeMillis()
        }
    }

    // Fast 140ms 4-frame walking trot cycle
    LaunchedEffect(foxState) {
        if (foxState == FoxState.WALKING) {
            while (isActive) {
                walkFrame = (walkFrame + 1) % 4
                delay(140)
            }
        } else {
            walkFrame = 0
        }
    }

    // Main Fox Behavior State Machine (Tap -> Idle -> Walk -> Transition -> Rest Pose/Sleep)
    LaunchedEffect(lastTapTime) {
        transitionHopAnim.snapTo(0f)
        transitionRotateDeg.snapTo(0f)
        transitionPhase = 1f

        if (lastTapTime == 0L) {
            foxState = FoxState.SLEEPING
            return@LaunchedEffect
        }

        val tapTime = lastTapTime
        val endTime = tapTime + 10000L

        // 0s .. 1s: IDLE with heart/click bubble
        foxState = FoxState.IDLE
        delay(1000L)

        // 1s .. 10s: Walk around
        if (System.currentTimeMillis() < endTime) {
            foxState = FoxState.WALKING
            while (isActive && System.currentTimeMillis() < endTime) {
                val nextFraction = Random.nextFloat().coerceIn(0.15f, 0.85f)
                val distance = abs(nextFraction - currentXFraction)

                if (distance >= 0.10f) {
                    isFacingRight = nextFraction > currentXFraction

                    val walkDurationMs = (distance * 9000).toLong().coerceIn(2000L, 4000L)
                    val startFraction = currentXFraction
                    val startTime = System.currentTimeMillis()

                    while (isActive) {
                        val now = System.currentTimeMillis()
                        if (now >= endTime) break

                        val elapsed = now - startTime
                        val fraction = (elapsed.toFloat() / walkDurationMs).coerceIn(0f, 1f)
                        val smoothFraction = (1f - cos(fraction * Math.PI.toFloat())) / 2f
                        currentXFraction = startFraction + (nextFraction - startFraction) * smoothFraction

                        if (fraction >= 1f) break
                        delay(25)
                    }
                }
                delay(400)
            }
        }

        // Smooth Multi-Phase Settle Transition back to equipped pose / sleep
        foxState = FoxState.TRANSITION
        transitionPhase = 0f
        transitionRotateDeg.snapTo(0f)
        facingAnim.snapTo(1f)

        when (latestEquippedPose) {
            "pose_dive_snow" -> {
                // 1. Crouch anticipation on ground
                transitionSquashY.animateTo(0.84f, tween(90, easing = FastOutSlowInEasing))
                transitionPhase = 0.5f

                // 2. Leap upward and rotate forward head-first (normal fox sprite, no floating snowbank)
                val stretchJob = launch {
                    transitionSquashY.animateTo(1.08f, tween(130, easing = FastOutSlowInEasing))
                }
                val rotateUpJob = launch {
                    transitionRotateDeg.animateTo(155f, tween(180, easing = FastOutSlowInEasing))
                }
                transitionHopAnim.animateTo(-10f, tween(180, easing = FastOutSlowInEasing))
                stretchJob.join()
                rotateUpJob.join()

                // 3. Plunge head-first down toward snow surface
                val rotateDiveJob = launch {
                    transitionRotateDeg.animateTo(180f, tween(110, easing = FastOutSlowInEasing))
                }
                val settleScaleJob = launch {
                    transitionSquashY.animateTo(1.0f, tween(80))
                }
                transitionHopAnim.animateTo(0f, tween(130, easing = FastOutSlowInEasing))
                rotateDiveJob.join()
                settleScaleJob.join()

                // 4. Touchdown into grounded snow mound with crisp impact bounce & white snow splash
                transitionRotateDeg.snapTo(0f)
                transitionPhase = 1f
                val burstNow = System.currentTimeMillis()
                snowAnimTimeMs = burstNow
                if (snowSplashParticles.size > 16) {
                    snowSplashParticles.removeRange(0, snowSplashParticles.size - 16)
                }
                snowSplashParticles.addAll(createSnowSplashBurst(burstNow))
                transitionSquashY.animateTo(0.82f, tween(65, easing = FastOutSlowInEasing))
                transitionSquashY.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            }
            "pose_belly_rub" -> {
                // Playful little hop + roll onto back before settling belly-up
                transitionSquashY.animateTo(0.86f, tween(80, easing = FastOutSlowInEasing))
                transitionPhase = 0.5f
                val rollJob = launch {
                    transitionRotateDeg.animateTo(180f, tween(180, easing = FastOutSlowInEasing))
                }
                transitionHopAnim.animateTo(-5.5f, tween(110, easing = FastOutSlowInEasing))
                transitionHopAnim.animateTo(0f, tween(90, easing = FastOutSlowInEasing))
                rollJob.join()

                transitionRotateDeg.snapTo(0f)
                transitionPhase = 1f
                transitionSquashY.animateTo(0.84f, tween(70, easing = FastOutSlowInEasing))
                transitionSquashY.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            }
            "pose_stretch" -> {
                transitionSquashY.animateTo(0.88f, tween(90, easing = FastOutSlowInEasing))
                transitionPhase = 0.5f
                transitionHopAnim.animateTo(-2.5f, tween(90, easing = FastOutSlowInEasing))
                transitionPhase = 1f
                transitionHopAnim.animateTo(0f, tween(90, easing = FastOutSlowInEasing))
                transitionSquashY.animateTo(0.86f, tween(90, easing = FastOutSlowInEasing))
                transitionSquashY.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy))
            }
            "pose_loaf", "pose_kotatsu", "pose_onsen" -> {
                transitionSquashY.animateTo(0.9f, tween(70))
                transitionPhase = 0.5f
                transitionHopAnim.animateTo(-3.5f, tween(90, easing = FastOutSlowInEasing))
                transitionHopAnim.animateTo(0f, tween(90, easing = FastOutSlowInEasing))
                transitionPhase = 1f
                transitionSquashY.animateTo(0.88f, tween(80))
                transitionSquashY.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            }
            else -> {
                delay(90)
                transitionPhase = 0.5f
                transitionHopAnim.animateTo(-3f, tween(90, easing = FastOutSlowInEasing))
                transitionHopAnim.animateTo(0f, tween(90, easing = FastOutSlowInEasing))
                transitionPhase = 1f
                transitionSquashY.animateTo(0.92f, tween(90))
                transitionSquashY.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy))
            }
        }

        foxState = FoxState.SLEEPING
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .testTag("tamagotchi_fox_container")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                val now = System.currentTimeMillis()
                if (equippedPose == "pose_dive_snow" && foxState == FoxState.SLEEPING) {
                    snowAnimTimeMs = now
                    if (snowSplashParticles.size > 16) {
                        snowSplashParticles.removeRange(0, snowSplashParticles.size - 16)
                    }
                    snowSplashParticles.addAll(createSnowSplashBurst(now))
                }
                lastTapTime = now
                val offsetOptions = floatArrayOf(0f, -1.8f, 1.8f, -3.0f, 3.0f, -1.0f, 1.0f)
                val offset = offsetOptions[mainActivePops.size % offsetOptions.size]
                if (mainActivePops.size >= 12) {
                    mainActivePops.removeAt(0)
                }
                mainActivePops.add(ActiveClickPop(id = now, startTime = now, offsetX = offset))

                coroutineScope.launch {
                    launch {
                        transitionSquashY.snapTo(0.82f)
                        transitionSquashY.animateTo(1.12f, tween(150, easing = FastOutSlowInEasing))
                        transitionSquashY.animateTo(0.92f, tween(150, easing = FastOutSlowInEasing))
                        transitionSquashY.animateTo(1.0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                    }
                    launch {
                        jumpAnim.snapTo(0f)
                        jumpAnim.animateTo(
                            targetValue = -9.5f,
                            animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                        )
                        jumpAnim.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        )
                    }
                }
            }
    ) {
        val totalWidth = constraints.maxWidth.toFloat()
        val startX = totalWidth * 0.12f
        val endX = totalWidth * 0.88f
        val currentX = startX + (endX - startX) * currentXFraction

        val showHeartBubble = mainActivePops.isNotEmpty()
        val isContinuousSleeping5Min = foxState == FoxState.SLEEPING && (System.currentTimeMillis() - sleepStartTime) >= 300_000L
        val showDeepSleepBlanket = (equippedPose == "pose_deepsleep") && (foxState == FoxState.SLEEPING || isContinuousSleeping5Min)

        Canvas(modifier = Modifier.matchParentSize()) {
            val defaultPixelSizePx = 5.0f.dp.toPx()
            val fitPixelSizePx = ((size.height - 6f.dp.toPx()) / 16f).coerceAtLeast(2.5f.dp.toPx())
            val pixelSizePx = minOf(defaultPixelSizePx, fitPixelSizePx)
            val scaleFactor = pixelSizePx / defaultPixelSizePx
            val groundY = size.height - 6f * scaleFactor

            val jumpOffsetPx = (jumpAnim.value + transitionHopAnim.value).dp.toPx() * scaleFactor
            val foxWidthPx = 16 * pixelSizePx
            val foxHeightPx = 16 * pixelSizePx
            val topLeftX = currentX - (foxWidthPx / 2f)
            val topLeftY = groundY - foxHeightPx + jumpOffsetPx

            translate(left = topLeftX, top = topLeftY) {
                val currentScaleX = if (foxState == FoxState.WALKING) facingAnim.value else facingAnim.value.coerceIn(-1f, 1f)
                val currentSquashY = transitionSquashY.value
                scale(
                    scaleX = currentScaleX,
                    scaleY = currentSquashY,
                    pivot = Offset(foxWidthPx / 2f, foxHeightPx)
                ) {
                    rotate(
                        degrees = transitionRotateDeg.value,
                        pivot = Offset(foxWidthPx / 2f, foxHeightPx * 0.56f)
                    ) {
                        drawTamagotchiExactPixelFox(
                            foxState = foxState,
                            walkFrame = walkFrame,
                            pixelSize = pixelSizePx,
                            showHeartBubble = showHeartBubble,
                            showDeepSleepBlanket = showDeepSleepBlanket,
                            equippedHeadwear = equippedHeadwear,
                            equippedAccessory = equippedAccessory,
                            equippedFur = equippedFur,
                            equippedLegendary = equippedLegendary,
                            equippedPose = resolveInteractiveFoxPose(foxState, equippedPose),
                            equippedPets = effectivePets,
                            equippedPet = effectivePets.firstOrNull(),
                            equippedClickEffect = equippedClickEffect,
                            effectFrame = effectFrame,
                            activePops = mainActivePops.toList(),
                            poseFrame = poseFrame,
                            flameFrame = flameFrame,
                            petFrame = petFrame,
                            transitionPhase = transitionPhase,
                            drawPets = false
                        )
                    }
                }

                drawCompanionPets(
                    equippedPets = effectivePets,
                    equippedPet = effectivePets.firstOrNull(),
                    pixelSize = pixelSizePx,
                    petFrame = petFrame,
                    petSideFactor = petSideAnim.value
                )
            }

            val activeSnowParticles = snowSplashParticles.toList()
            if (activeSnowParticles.isNotEmpty()) {
                drawSnowSplashParticles(
                    particles = activeSnowParticles,
                    pixelSize = pixelSizePx,
                    originX = topLeftX,
                    originY = groundY - foxHeightPx,
                    nowMs = snowAnimTimeMs
                )
            }
        }
    }
}
