package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.ui.theme.Amber
import com.example.ui.theme.Lavender
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay

enum class MascotExpression {
    SMUG,
    UNIMPRESSED,
    CURIOUS,
    HORRIFIED,
    DELIGHTED,
    SLEEPY,
    CONFUSED,
    PROUD,
    DRAMATICALLY_OFFENDED,
    SECRETLY_HAPPY,
}

enum class MascotDisplayMode {
    EYES_ONLY,
    PEEKING,
    FULL,
}

/**
 * Unnamed living shadow creature with two distinct eyes:
 * left eye = luminous golden amber (#FFC16D), right eye = electric lavender (#BAA1FA).
 * Purely visual & silent (zero audio/voice).
 */
@Composable
fun ShadowCreatureMascot(
    expression: MascotExpression = MascotExpression.CURIOUS,
    displayMode: MascotDisplayMode = MascotDisplayMode.FULL,
    reducedMotion: Boolean = false,
    gazeX: Float = 0f,
    gazeY: Float = 0f,
    hideFraction: Float = 0f,
    isCelebrating: Boolean = false,
    eyelidMaskColor: Color = Color(0xFF18171D),
    modifier: Modifier = Modifier,
) {
    var leftBlink by remember { mutableFloatStateOf(0f) }
    var rightBlink by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(reducedMotion, expression) {
        if (reducedMotion || displayMode == MascotDisplayMode.FULL && expression == MascotExpression.HORRIFIED) {
            leftBlink = 0f
            rightBlink = 0f
            return@LaunchedEffect
        }
        var tick = 0
        while (true) {
            delay(if (tick % 3 == 0) 2600L else 1900L)
            tick += 1
            // Independent occasional blinking
            if (tick % 4 == 0) {
                leftBlink = 1f
                delay(110L)
                leftBlink = 0f
                delay(90L)
                rightBlink = 1f
                delay(110L)
                rightBlink = 0f
            } else if (tick % 2 == 0) {
                leftBlink = 1f
                rightBlink = 1f
                delay(130L)
                leftBlink = 0f
                rightBlink = 0f
            } else {
                rightBlink = 1f
                delay(100L)
                rightBlink = 0f
            }
        }
    }

    val phase = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "shadow_creature_life")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "phase",
        )
        p
    }

    val desc = when (expression) {
        MascotExpression.SMUG -> "Shadow creature looking smug"
        MascotExpression.UNIMPRESSED -> "Shadow creature looking unimpressed"
        MascotExpression.CURIOUS -> "Shadow creature peeking curiously"
        MascotExpression.HORRIFIED -> "Shadow creature looking horrified"
        MascotExpression.DELIGHTED -> "Shadow creature looking delighted"
        MascotExpression.SLEEPY -> "Shadow creature looking sleepy"
        MascotExpression.CONFUSED -> "Shadow creature looking confused"
        MascotExpression.PROUD -> "Shadow creature looking proud"
        MascotExpression.DRAMATICALLY_OFFENDED -> "Shadow creature looking dramatically offended"
        MascotExpression.SECRETLY_HAPPY -> "Shadow creature looking secretly happy"
    }

    Canvas(
        modifier = modifier.semantics {
            contentDescription = desc
        },
    ) {
        val w = size.width
        val h = size.height
        val floatY = if (reducedMotion) 0f else sin(phase) * h * 0.032f
        val squashX = if (reducedMotion) 1f else 1f + sin(phase * 2f) * 0.024f
        val stretchY = if (reducedMotion) 1f else 1f - sin(phase * 2f) * 0.022f

        val cx = w / 2f
        val hideShift = hideFraction.coerceIn(0f, 1f) * h * 0.62f
        val bodyBaseCy = when (displayMode) {
            MascotDisplayMode.FULL -> h * 0.54f + floatY + hideShift
            MascotDisplayMode.PEEKING -> h * 0.72f + floatY * 0.6f + hideShift
            MascotDisplayMode.EYES_ONLY -> h * 0.50f + hideShift * 0.35f
        }

        val bodyRx = w * 0.34f * squashX
        val bodyRy = h * 0.32f * stretchY

        // Soft smoky shadow aura + body (hidden in EYES_ONLY mode)
        if (displayMode != MascotDisplayMode.EYES_ONLY) {
            // Trailing ambient shadow glow
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0A090E).copy(alpha = 0.68f),
                        Color(0xFF2B213A).copy(alpha = 0.25f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, bodyBaseCy + h * 0.04f),
                    radius = bodyRx * 1.48f,
                ),
                topLeft = Offset(cx - bodyRx * 1.45f, bodyBaseCy - bodyRy * 1.35f),
                size = Size(bodyRx * 2.9f, bodyRy * 2.7f),
            )

            // Morphing horns / ears / wisps
            val wispLift = when (expression) {
                MascotExpression.HORRIFIED -> 0.42f
                MascotExpression.DELIGHTED, MascotExpression.PROUD -> 0.36f
                MascotExpression.SLEEPY -> 0.14f
                MascotExpression.DRAMATICALLY_OFFENDED -> 0.40f
                else -> 0.28f
            }
            val wispSway = if (reducedMotion) 0f else sin(phase + 0.8f) * w * 0.028f

            val bodyPath = Path().apply {
                // Bottom fluffy / smoky asymmetrical curve
                val bottomY = bodyBaseCy + bodyRy * 0.92f
                val topY = bodyBaseCy - bodyRy * 0.96f

                moveTo(cx - bodyRx * 0.96f, bodyBaseCy + bodyRy * 0.12f)
                // Left ear/horn wisp
                cubicTo(
                    cx - bodyRx * 1.08f, bodyBaseCy - bodyRy * 0.65f,
                    cx - bodyRx * 0.72f + wispSway, topY - bodyRy * wispLift,
                    cx - bodyRx * 0.38f + wispSway * 0.5f, topY - bodyRy * 0.04f,
                )
                // Soft crown puff
                cubicTo(
                    cx - bodyRx * 0.12f, topY - bodyRy * 0.28f,
                    cx + bodyRx * 0.18f, topY - bodyRy * 0.22f,
                    cx + bodyRx * 0.42f - wispSway * 0.4f, topY - bodyRy * 0.06f,
                )
                // Right horn/wisp (slightly asymmetrical)
                cubicTo(
                    cx + bodyRx * 0.76f - wispSway, topY - bodyRy * (wispLift * 1.12f),
                    cx + bodyRx * 1.12f, bodyBaseCy - bodyRy * 0.55f,
                    cx + bodyRx * 0.98f, bodyBaseCy + bodyRy * 0.16f,
                )
                // Right smoky cheek -> bottom wisps
                cubicTo(
                    cx + bodyRx * 1.04f, bottomY * 0.94f,
                    cx + bodyRx * 0.58f, bottomY + bodyRy * 0.12f,
                    cx + bodyRx * 0.26f + wispSway * 0.4f, bottomY - bodyRy * 0.08f,
                )
                cubicTo(
                    cx + bodyRx * 0.04f, bottomY + bodyRy * 0.22f,
                    cx - bodyRx * 0.24f, bottomY + bodyRy * 0.16f,
                    cx - bodyRx * 0.44f - wispSway * 0.5f, bottomY - bodyRy * 0.06f,
                )
                cubicTo(
                    cx - bodyRx * 0.78f, bottomY + bodyRy * 0.14f,
                    cx - bodyRx * 1.05f, bottomY * 0.92f,
                    cx - bodyRx * 0.96f, bodyBaseCy + bodyRy * 0.12f,
                )
                close()
            }

            drawPath(
                path = bodyPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0E0D13),
                        Color(0xFF1D1926),
                        Color(0xFF121018),
                    ),
                    startY = bodyBaseCy - bodyRy * 1.2f,
                    endY = bodyBaseCy + bodyRy * 1.1f,
                ),
            )

            // Subtle smoky rim highlight
            drawPath(
                path = bodyPath,
                color = Color(0xFF3E3552).copy(alpha = 0.5f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.015f),
            )

            // Floating mini smoke particles
            val puffAlpha = if (expression == MascotExpression.DELIGHTED) 0.55f else 0.35f
            drawCircle(
                color = Color(0xFF282235).copy(alpha = puffAlpha),
                radius = w * 0.045f,
                center = Offset(cx - bodyRx * 0.95f - wispSway * 0.8f, bodyBaseCy - bodyRy * 0.72f + floatY * 0.5f),
            )
            drawCircle(
                color = Color(0xFF282235).copy(alpha = puffAlpha),
                radius = w * 0.032f,
                center = Offset(cx + bodyRx * 1.05f + wispSway * 0.6f, bodyBaseCy - bodyRy * 0.54f - floatY * 0.4f),
            )
            // Celebratory floating amber/lavender sparkles when reacting to milestones or taps
            if (isCelebrating) {
                val sparkLift = if (reducedMotion) 0f else sin(phase * 2.5f) * h * 0.04f
                val sparkPositions = listOf(
                    Triple(cx - bodyRx * 1.08f, bodyBaseCy - bodyRy * 0.92f + sparkLift, Amber),
                    Triple(cx + bodyRx * 1.12f, bodyBaseCy - bodyRy * 0.85f - sparkLift, Lavender),
                    Triple(cx + bodyRx * 0.05f, bodyBaseCy - bodyRy * 1.38f + sparkLift * 0.7f, Color(0xFFC2EB76)),
                )
                sparkPositions.forEach { (sx, sy, sColor) ->
                    val r = w * 0.048f
                    val spark = Path().apply {
                        moveTo(sx, sy - r)
                        quadraticTo(sx, sy, sx + r, sy)
                        quadraticTo(sx, sy, sx, sy + r)
                        quadraticTo(sx, sy, sx - r, sy)
                        quadraticTo(sx, sy, sx, sy - r)
                        close()
                    }
                    drawPath(spark, color = sColor.copy(alpha = 0.95f))
                }
            }
        }

        // Expressive eyes (Left = Golden Amber, Right = Electric Lavender)
        val eyeY = when (displayMode) {
            MascotDisplayMode.FULL -> bodyBaseCy - bodyRy * 0.08f
            MascotDisplayMode.PEEKING -> bodyBaseCy - bodyRy * 0.24f
            MascotDisplayMode.EYES_ONLY -> h * 0.50f
        }
        val eyeSpacing = when (displayMode) {
            MascotDisplayMode.EYES_ONLY -> w * 0.21f
            else -> bodyRx * 0.42f
        }
        val baseEyeRadius = when (displayMode) {
            MascotDisplayMode.EYES_ONLY -> w * 0.115f
            else -> bodyRx * 0.22f
        }

        val leftSizeMult = when (expression) {
            MascotExpression.HORRIFIED -> 1.28f
            MascotExpression.CONFUSED -> 1.20f
            MascotExpression.SMUG -> 0.95f
            MascotExpression.SLEEPY -> 0.90f
            else -> 1.0f
        }
        val rightSizeMult = when (expression) {
            MascotExpression.HORRIFIED -> 1.22f
            MascotExpression.CONFUSED -> 0.82f
            MascotExpression.PROUD -> 1.04f
            MascotExpression.SLEEPY -> 0.90f
            else -> 1.0f
        }

        val leftLidTop = when (expression) {
            MascotExpression.SMUG -> 0.36f
            MascotExpression.UNIMPRESSED -> 0.46f
            MascotExpression.SLEEPY -> 0.58f
            MascotExpression.SECRETLY_HAPPY -> 0.22f
            MascotExpression.DRAMATICALLY_OFFENDED -> 0.34f
            else -> 0f
        }.coerceAtLeast(leftBlink)

        val rightLidTop = when (expression) {
            MascotExpression.SMUG -> 0.26f
            MascotExpression.UNIMPRESSED -> 0.46f
            MascotExpression.SLEEPY -> 0.62f
            MascotExpression.SECRETLY_HAPPY -> 0.22f
            MascotExpression.DRAMATICALLY_OFFENDED -> 0.26f
            else -> 0f
        }.coerceAtLeast(rightBlink)

        val leftLidBottom = when (expression) {
            MascotExpression.DELIGHTED -> 0.32f
            MascotExpression.SECRETLY_HAPPY -> 0.36f
            MascotExpression.PROUD -> 0.28f
            else -> 0f
        }
        val rightLidBottom = leftLidBottom

        val leftCenter = Offset(cx - eyeSpacing, eyeY)
        val rightCenter = Offset(cx + eyeSpacing, eyeY)

        // Draw luminous eye halos
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Amber.copy(alpha = 0.42f), Color.Transparent),
                center = leftCenter,
                radius = baseEyeRadius * leftSizeMult * 2.1f,
            ),
            radius = baseEyeRadius * leftSizeMult * 2.1f,
            center = leftCenter,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Lavender.copy(alpha = 0.44f), Color.Transparent),
                center = rightCenter,
                radius = baseEyeRadius * rightSizeMult * 2.1f,
            ),
            radius = baseEyeRadius * rightSizeMult * 2.1f,
            center = rightCenter,
        )

        val lookX = gazeX.coerceIn(-1f, 1f) * baseEyeRadius * 0.28f
        val lookY = gazeY.coerceIn(-1f, 1f) * baseEyeRadius * 0.22f
        val pupilMult = when (expression) {
            MascotExpression.HORRIFIED -> 0.26f
            MascotExpression.DELIGHTED -> 0.46f
            MascotExpression.CURIOUS -> 0.44f
            else -> 0.38f
        }

        fun drawMascotEye(
            center: Offset,
            radius: Float,
            irisColor: Color,
            topLidFraction: Float,
            bottomLidFraction: Float,
            lidTilt: Float,
            extraGazeX: Float = 0f,
        ) {
            val eyePath = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        center.x - radius,
                        center.y - radius * 1.08f,
                        center.x + radius,
                        center.y + radius * 1.08f,
                    )
                )
            }
            clipPath(eyePath) {
                drawCircle(color = irisColor, radius = radius * 1.08f, center = center)
                // Inner bright gleam
                drawCircle(
                    color = Color.White.copy(alpha = 0.32f),
                    radius = radius * 0.65f,
                    center = Offset(center.x - radius * 0.22f, center.y - radius * 0.28f),
                )
                // Pupil
                val pupilCenter = Offset(center.x + lookX + extraGazeX, center.y + lookY)
                drawCircle(
                    color = Color(0xFF0E0C14),
                    radius = radius * pupilMult,
                    center = pupilCenter,
                )
                // Tiny specular catchlight
                drawCircle(
                    color = Color.White.copy(alpha = 0.90f),
                    radius = radius * 0.16f,
                    center = Offset(pupilCenter.x - radius * 0.14f, pupilCenter.y - radius * 0.16f),
                )

                // Eyelid overlays for expression & blinking
                val maskColor = if (displayMode == MascotDisplayMode.EYES_ONLY) eyelidMaskColor else Color(0xFF121018)
                if (topLidFraction > 0.01f) {
                    val lidBottomY = center.y - radius * 1.12f + (radius * 2.24f * topLidFraction)
                    val lidPath = Path().apply {
                        moveTo(center.x - radius * 1.4f, center.y - radius * 1.6f)
                        lineTo(center.x + radius * 1.4f, center.y - radius * 1.6f)
                        lineTo(center.x + radius * 1.4f, lidBottomY + lidTilt * radius)
                        lineTo(center.x - radius * 1.4f, lidBottomY - lidTilt * radius)
                        close()
                    }
                    drawPath(lidPath, color = maskColor)
                }
                if (bottomLidFraction > 0.01f) {
                    val lidTopY = center.y + radius * 1.12f - (radius * 2.24f * bottomLidFraction)
                    drawRect(
                        color = maskColor,
                        topLeft = Offset(center.x - radius * 1.4f, lidTopY),
                        size = Size(radius * 2.8f, radius * 1.8f),
                    )
                }
            }
        }

        val leftTilt = when (expression) {
            MascotExpression.DRAMATICALLY_OFFENDED -> 0.28f
            MascotExpression.SMUG -> 0.14f
            else -> 0f
        }
        val rightTilt = when (expression) {
            MascotExpression.DRAMATICALLY_OFFENDED -> -0.28f
            MascotExpression.SMUG -> -0.10f
            else -> 0f
        }

        drawMascotEye(
            center = leftCenter,
            radius = baseEyeRadius * leftSizeMult,
            irisColor = Amber,
            topLidFraction = leftLidTop,
            bottomLidFraction = leftLidBottom,
            lidTilt = leftTilt,
        )
        drawMascotEye(
            center = rightCenter,
            radius = baseEyeRadius * rightSizeMult,
            irisColor = Lavender,
            topLidFraction = rightLidTop,
            bottomLidFraction = rightLidBottom,
            lidTilt = rightTilt,
            extraGazeX = if (expression == MascotExpression.CONFUSED) -baseEyeRadius * 0.12f else 0f,
        )

        // Subtle expressive mouth only in FULL mode (and not horrified blink-only)
        if (displayMode == MascotDisplayMode.FULL) {
            val mouthY = eyeY + baseEyeRadius * 1.55f
            val mouthColor = Color(0xFFF3EBDD).copy(alpha = 0.72f)
            val mouthPath = Path().apply {
                when (expression) {
                    MascotExpression.SMUG, MascotExpression.PROUD -> {
                        moveTo(cx - baseEyeRadius * 0.55f, mouthY + 2f)
                        quadraticTo(cx + baseEyeRadius * 0.1f, mouthY + baseEyeRadius * 0.42f, cx + baseEyeRadius * 0.65f, mouthY - baseEyeRadius * 0.18f)
                    }
                    MascotExpression.DELIGHTED, MascotExpression.SECRETLY_HAPPY -> {
                        moveTo(cx - baseEyeRadius * 0.52f, mouthY - 2f)
                        quadraticTo(cx, mouthY + baseEyeRadius * 0.52f, cx + baseEyeRadius * 0.52f, mouthY - 2f)
                    }
                    MascotExpression.UNIMPRESSED, MascotExpression.SLEEPY -> {
                        moveTo(cx - baseEyeRadius * 0.42f, mouthY)
                        lineTo(cx + baseEyeRadius * 0.42f, mouthY)
                    }
                    MascotExpression.DRAMATICALLY_OFFENDED -> {
                        moveTo(cx - baseEyeRadius * 0.48f, mouthY + baseEyeRadius * 0.22f)
                        quadraticTo(cx, mouthY - baseEyeRadius * 0.26f, cx + baseEyeRadius * 0.48f, mouthY + baseEyeRadius * 0.22f)
                    }
                    MascotExpression.HORRIFIED -> {
                        drawRoundRect(
                            color = mouthColor,
                            topLeft = Offset(cx - baseEyeRadius * 0.24f, mouthY - baseEyeRadius * 0.22f),
                            size = Size(baseEyeRadius * 0.48f, baseEyeRadius * 0.58f),
                            cornerRadius = CornerRadius(baseEyeRadius * 0.24f),
                        )
                    }
                    MascotExpression.CONFUSED -> {
                        moveTo(cx - baseEyeRadius * 0.46f, mouthY + 2f)
                        cubicTo(
                            cx - baseEyeRadius * 0.15f, mouthY - baseEyeRadius * 0.22f,
                            cx + baseEyeRadius * 0.15f, mouthY + baseEyeRadius * 0.26f,
                            cx + baseEyeRadius * 0.46f, mouthY - 2f,
                        )
                    }
                    MascotExpression.CURIOUS -> {
                        moveTo(cx - baseEyeRadius * 0.30f, mouthY)
                        quadraticTo(cx, mouthY + baseEyeRadius * 0.18f, cx + baseEyeRadius * 0.30f, mouthY - 2f)
                    }
                }
            }
            if (expression != MascotExpression.HORRIFIED) {
                drawPath(
                    path = mouthPath,
                    color = mouthColor,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = (w * 0.018f).coerceAtLeast(2f),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    ),
                )
            }
        }
    }
}
