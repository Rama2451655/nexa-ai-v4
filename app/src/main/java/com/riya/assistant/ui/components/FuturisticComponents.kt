package com.riya.assistant.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.riya.assistant.R
import com.riya.assistant.core.model.AssistantState
import com.riya.assistant.ui.theme.AmoledVoid
import com.riya.assistant.ui.theme.NeonBlue
import com.riya.assistant.ui.theme.NeonCyan
import com.riya.assistant.ui.theme.NeonPurple
import com.riya.assistant.ui.theme.NeonViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FuturisticBackdrop(
    reducedMotion: Boolean,
    lowPerformance: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "backdrop")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    Box(modifier = modifier.fillMaxSize().background(AmoledVoid)) {
        if (!lowPerformance) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val shift = if (reducedMotion) 0.5f else drift
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * (0.22f + 0.14f * shift), size.height * 0.16f),
                        radius = size.minDimension * 0.68f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonViolet.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * (0.82f - 0.14f * shift), size.height * 0.72f),
                        radius = size.minDimension * 0.74f
                    )
                )
                val particleCount = if (reducedMotion) 10 else 30
                for (i in 0 until particleCount) {
                    val angle = (i * 2.39996) + (if (reducedMotion) 0.0 else shift * PI)
                    val radiusFactor = ((i % 7) + 1) / 8f
                    val px = size.width * 0.5f + cos(angle).toFloat() * size.width * 0.45f * radiusFactor
                    val py = size.height * 0.5f + sin(angle).toFloat() * size.height * 0.45f * radiusFactor
                    drawCircle(
                        color = if (i % 2 == 0) NeonCyan.copy(alpha = 0.36f) else NeonPurple.copy(alpha = 0.32f),
                        radius = if (i % 3 == 0) 3.5f else 2.0f,
                        center = Offset(px, py)
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color = NeonCyan.copy(alpha = 0.65f),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0B1122).copy(alpha = 0.94f),
        border = BorderStroke(
            width = 2.dp,
            brush = Brush.linearGradient(
                listOf(accentColor, NeonViolet.copy(alpha = 0.55f), NeonCyan.copy(alpha = 0.40f))
            )
        ),
        shadowElevation = 18.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun RiyaAnimatedOrb(
    state: AssistantState,
    reducedMotion: Boolean,
    size: Dp = 320.dp,
    onClick: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "nexa_3d_orb_stage")
    val orbitDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (state) {
                    AssistantState.THINKING -> 4200
                    AssistantState.LISTENING -> 6200
                    AssistantState.SPEAKING -> 5200
                    else -> 9500
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_orbit_deg"
    )
    val flapPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 420, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_flap_phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )

    val coreColor = when (state) {
        AssistantState.IDLE -> NeonCyan
        AssistantState.LISTENING -> Color(0xFF00FFA3)
        AssistantState.THINKING -> NeonViolet
        AssistantState.SPEAKING -> NeonPurple
    }

    Box(
        modifier = Modifier
            .size(size)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Outer volumetric glow backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val rad = this.size.minDimension * 0.46f * (if (reducedMotion) 1f else pulse)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        coreColor.copy(alpha = 0.48f),
                        NeonViolet.copy(alpha = 0.32f),
                        NeonBlue.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = rad
                ),
                radius = rad,
                center = c
            )
        }

        // Central sculpted 3D orb image
        val orbDp = size * 0.50f
        Image(
            painter = painterResource(id = R.drawable.nexa_orb_3d),
            contentDescription = "Nexa 3D Orb",
            modifier = Modifier
                .size(orbDp)
                .graphicsLayer {
                    val s = if (reducedMotion) 1f else pulse
                    scaleX = s
                    scaleY = s
                    rotationZ = if (reducedMotion) 0f else orbitDeg * 0.25f
                }
        )

        // Orbiting 3D winged parrots around the central orb
        val parrotCount = if (size >= 160.dp) 6 else 4
        val orbitRadiusDp = size * 0.34f
        val birdSizeDp = if (size >= 160.dp) 74.dp else 28.dp

        for (i in 0 until parrotCount) {
            val baseAngleDeg = i * (360f / parrotCount)
            val curAngleDeg = if (reducedMotion) baseAngleDeg else (baseAngleDeg + orbitDeg) % 360f
            val rad = curAngleDeg * (PI.toFloat() / 180f)
            val dx = orbitRadiusDp * cos(rad)
            val dy = orbitRadiusDp * sin(rad) * 0.86f
            val flapWave = if (reducedMotion) 0f else sin(flapPhase + i * 1.15f)
            val wingScaleY = 0.82f + 0.28f * flapWave
            val wingTilt = flapWave * 24f

            Image(
                painter = painterResource(id = R.drawable.nexa_parrot_3d),
                contentDescription = null,
                modifier = Modifier
                    .size(birdSizeDp)
                    .graphicsLayer {
                        translationX = dx.toPx()
                        translationY = dy.toPx()
                        scaleX = 1f
                        scaleY = wingScaleY
                        rotationZ = curAngleDeg + 90f + wingTilt
                        alpha = if (i % 2 == 0) 1f else 0.94f
                    }
            )
        }

        if (size >= 140.dp) {
            Text(
                text = when (state) {
                    AssistantState.IDLE -> "NEXA"
                    AssistantState.LISTENING -> "LISTEN"
                    AssistantState.THINKING -> "THINK"
                    AssistantState.SPEAKING -> "SPEAK"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFEFFFFF)
            )
        }
    }
}

@Composable
fun AudioVisualizerBars(
    active: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "neon_spiky_wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        val w = size.width
        val h = size.height
        val midY = h / 2f
        val curPhase = if (reducedMotion) 0.6f else phase
        val ampScale = when {
            reducedMotion -> 0.45f
            active -> 1.0f
            else -> 0.65f
        }

        val barCount = 96
        val stepX = w / barCount.toFloat()
        for (i in 0 until barCount) {
            val normX = (i.toFloat() / (barCount - 1)) * 2f - 1f
            val bell = kotlin.math.exp(-(normX * normX) * 3.2f).toFloat()
            val mod = (0.45f + 0.55f * kotlin.math.abs(sin(curPhase * 1.4f + i * 0.42f))).toFloat()
            val halfBar = (h * 0.46f * bell * mod * ampScale).coerceAtLeast(1.5.dp.toPx())
            val x = i * stepX + stepX * 0.5f
            val color = if (normX < 0.25f) NeonCyan else NeonPurple
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.85f), color, Color.White.copy(alpha = 0.85f)),
                    startY = midY - halfBar,
                    endY = midY + halfBar
                ),
                start = Offset(x, midY - halfBar),
                end = Offset(x, midY + halfBar),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        drawLine(
            brush = Brush.horizontalGradient(listOf(NeonCyan, NeonBlue, NeonViolet, NeonPurple)),
            start = Offset(0f, midY),
            end = Offset(w, midY),
            strokeWidth = 1.4.dp.toPx()
        )
    }
}

@Composable
fun RoamingParrotsAroundMic(
    active: Boolean,
    reducedMotion: Boolean,
    lowPerformance: Boolean,
    modifier: Modifier = Modifier
) {
    if (lowPerformance) return

    val transition = rememberInfiniteTransition(label = "mic_3d_parrots")
    val angleDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (active) 3600 else 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mic_orbit_deg"
    )
    val flapPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 380, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mic_flap_phase"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        for (i in 0 until 4) {
            val baseDeg = i * 90f
            val curDeg = if (reducedMotion) baseDeg else (baseDeg + angleDeg) % 360f
            val rad = curDeg * (PI.toFloat() / 180f)
            val flapWave = if (reducedMotion) 0f else sin(flapPhase + i * 1.2f)
            val wingTilt = flapWave * 22f

            Image(
                painter = painterResource(id = R.drawable.nexa_parrot_3d),
                contentDescription = null,
                modifier = Modifier
                    .size(54.dp)
                    .graphicsLayer {
                        translationX = cos(rad) * 52.dp.toPx()
                        translationY = sin(rad) * 32.dp.toPx()
                        scaleY = 0.80f + 0.30f * flapWave
                        rotationZ = curDeg + 90f + wingTilt
                        alpha = if (active) 1f else 0.84f
                    }
            )
        }
    }
}
