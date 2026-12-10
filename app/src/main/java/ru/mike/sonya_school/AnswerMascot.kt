package ru.mike.sonya_school

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun AnswerMascot(correct: Boolean, hareFrames: Map<HarePose, ImageBitmap>, modifier: Modifier) {
    if (correct) {
        WolfReaction(modifier)
    } else {
        HareReaction(hareFrames, modifier)
    }
}

@Composable
private fun WolfReaction(modifier: Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) {
            progress.snapTo(.38f)
        } else {
            progress.animateTo(1f, tween(durationMillis = 420, easing = LinearEasing))
        }
    }

    Image(
        painter = painterResource(R.drawable.feedback_wolf),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.clipToBounds().graphicsLayer {
            val time = progress.value
            val entrance = (time / .68f).coerceIn(0f, 1f)
            val bounce = sin(time * PI).toFloat() * .10f
            scaleX = .72f + .28f * entrance + bounce
            scaleY = scaleX
            rotationZ = -8f * (1f - time)
            translationY = 13.dp.toPx() * (1f - entrance)
            alpha = (time * 4f).coerceAtMost(1f)
        },
    )
}
