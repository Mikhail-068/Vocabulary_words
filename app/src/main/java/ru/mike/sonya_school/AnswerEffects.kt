package ru.mike.sonya_school

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ConfettiColors = listOf(
    Color(0xFF42A976),
    Color(0xFFFFC246),
    Color(0xFF875EE1),
    Color(0xFFF06C94),
    Color(0xFF40A7C6),
)

@Composable
internal fun AnswerConfetti(modifier: Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 980, easing = LinearEasing))
    }

    Canvas(modifier) {
        val elapsed = progress.value
        val opacity = ((1f - elapsed) * 2.5f).coerceIn(0f, 0.9f)
        if (opacity == 0f) return@Canvas

        val spread = 1f - (1f - elapsed) * (1f - elapsed)
        repeat(38) { piece ->
            val angle = (piece * 137.5) * PI / 180
            val radius = 0.55f + (piece % 7) * 0.075f
            val center = Offset(
                x = size.width * 0.5f + cos(angle).toFloat() * size.width * radius * spread * 0.55f,
                y = size.height * 0.26f + sin(angle).toFloat() * size.height * radius * spread * 0.22f +
                    size.height * elapsed * elapsed * 0.29f,
            )
            val width = (4 + piece % 3).dp.toPx()
            val height = width * if (piece % 4 == 0) 1f else 2f
            rotate(piece * 23f + elapsed * 290f, pivot = center) {
                drawRoundRect(
                    color = ConfettiColors[piece % ConfettiColors.size].copy(alpha = opacity),
                    topLeft = Offset(center.x - width / 2, center.y - height / 2),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(width / 4),
                )
            }
        }
    }
}

@Composable
internal fun Modifier.shakeOnWrongAnswer(wrong: Boolean): Modifier {
    if (!wrong) return this
    val offset = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        offset.animateTo(
            targetValue = 0f,
            animationSpec = keyframes {
                durationMillis = 400
                -9f at 45
                9f at 100
                -7f at 155
                5f at 215
                -3f at 275
                1f at 330
            },
        )
    }
    return graphicsLayer { translationX = offset.value.dp.toPx() }
}

@Composable
internal fun Modifier.dropOnWrongChoice(wrong: Boolean): Modifier {
    if (!wrong) return this
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 360, delayMillis = 100))
    }
    return graphicsLayer {
        translationY = 8.dp.toPx() * progress.value
        rotationZ = -2.5f * progress.value
        scaleX = 1f - 0.035f * progress.value
        scaleY = 1f - 0.10f * progress.value
    }
}
