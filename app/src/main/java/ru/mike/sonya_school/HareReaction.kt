package ru.mike.sonya_school

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.mike.sonya_school.ui.theme.IslandGold
import ru.mike.sonya_school.ui.theme.IslandGoldInk
import ru.mike.sonya_school.ui.theme.IslandPaper
import kotlin.math.PI
import kotlin.math.sin

private const val ArriveEnd = 670f
private const val ReachStart = 810f
private const val PointStart = 960f
private const val LaughStart = 1420f
private const val TurnStart = 2010f
private const val LeaveStart = 2160f
private const val SceneEnd = 2810f

internal enum class HarePose(@DrawableRes val resource: Int) {
    Stride(R.drawable.feedback_hare),
    Ready(R.drawable.feedback_hare_ready),
    Reach(R.drawable.feedback_hare_reach),
    Point(R.drawable.feedback_hare_point),
    Laugh(R.drawable.feedback_hare_laugh),
}

@Composable
internal fun rememberHareFrames(): Map<HarePose, ImageBitmap> {
    val resources = LocalContext.current.resources
    val frames by produceState<Map<HarePose, ImageBitmap>>(emptyMap(), resources) {
        value = withContext(Dispatchers.IO) {
            HarePose.entries.associateWith { pose ->
                val options = BitmapFactory.Options().apply { inSampleSize = 4 }
                BitmapFactory.decodeResource(resources, pose.resource, options).asImageBitmap()
            }
        }
    }
    return frames
}

@Composable
internal fun HareReaction(frames: Map<HarePose, ImageBitmap>, modifier: Modifier) {
    val elapsed = remember { Animatable(0f) }
    val pose by remember {
        derivedStateOf {
            when (elapsed.value) {
                in ArriveEnd..<ReachStart, in TurnStart..<LeaveStart -> HarePose.Ready
                in ReachStart..<PointStart -> HarePose.Reach
                in PointStart..<LaughStart -> HarePose.Point
                in LaughStart..<TurnStart -> HarePose.Laugh
                else -> HarePose.Stride
            }
        }
    }
    val showLaugh by remember { derivedStateOf { elapsed.value in LaughStart..<TurnStart } }

    LaunchedEffect(frames) {
        if (frames.isEmpty()) return@LaunchedEffect
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) {
            elapsed.snapTo(PointStart)
        } else {
            elapsed.animateTo(SceneEnd, tween(SceneEnd.toInt(), easing = LinearEasing))
        }
    }

    Box(modifier.clipToBounds().clearAndSetSemantics {}) {
        Canvas(Modifier.matchParentSize()) {
            val time = elapsed.value
            val dust = when {
                time in 540f..<800f -> 1f - (time - 540f) / 260f
                time in 2220f..<2530f -> 1f - (time - 2220f) / 310f
                else -> 0f
            }
            if (dust > 0f) {
                val at = Offset(size.width * .42f, size.height * .92f)
                repeat(3) { puff ->
                    val spread = (1f - dust) * (8 + 5 * puff).dp.toPx()
                    drawCircle(
                        color = IslandPaper.copy(alpha = dust * .8f),
                        radius = (2 + puff).dp.toPx(),
                        center = at + Offset((puff - 1) * 7.dp.toPx() - spread, -spread * .35f),
                    )
                }
            }
        }
        frames[pose]?.let { frame ->
            Image(
                bitmap = frame,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    val time = elapsed.value
                    val arriving = time < ArriveEnd
                    val leaving = time >= LeaveStart
                    val travel = if (arriving) time / ArriveEnd else (time - LeaveStart) / (SceneEnd - LeaveStart)
                    val hop = if (arriving || leaving) {
                        sin((travel * 2f % 1f) * PI).toFloat()
                    } else 0f
                    val laugh = if (time in LaughStart..<TurnStart) {
                        sin((time - LaughStart) / 155f * 2 * PI).toFloat()
                    } else 0f
                    val point = if (time in PointStart..<LaughStart) {
                        val hit = ((time - PointStart) / 160f).coerceIn(0f, 1f)
                        sin(hit * PI).toFloat()
                    } else 0f
                    val landing = if (time in ArriveEnd..<ReachStart) {
                        1f - (time - ArriveEnd) / (ReachStart - ArriveEnd)
                    } else 0f
                    transformOrigin = TransformOrigin(.5f, .9f)
                    val widthScale = .94f - hop * .10f + landing * .08f + point * .07f + laugh * .025f
                    scaleX = if (arriving) -widthScale else widthScale
                    scaleY = .94f + hop * .08f - landing * .10f + point * .035f - laugh * .038f
                    rotationZ = when {
                        arriving -> -7f + hop * 9f
                        leaving -> 7f - hop * 4f
                        else -> laugh * 3f - point * 2f
                    }
                    translationX = when {
                        arriving -> size.width * 1.10f * (1f - travel)
                        leaving -> size.width * 1.16f * travel
                        else -> 0f
                    }
                    translationY = -(hop * 12f + point * 2f + laugh * 2f).dp.toPx()
                },
            )
        }
        if (showLaugh) {
            Surface(
                modifier = Modifier.align(Alignment.TopEnd).graphicsLayer {
                    val time = elapsed.value
                    val fadeIn = ((time - LaughStart) / 110f).coerceIn(0f, 1f)
                    val fadeOut = ((TurnStart - time) / 100f).coerceIn(0f, 1f)
                    alpha = fadeIn * fadeOut
                    rotationZ = 8f + 4f * sin((time - LaughStart) / 120f).toFloat()
                },
                color = IslandGold,
                contentColor = IslandGoldInk,
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = "Ха-ха!",
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}
