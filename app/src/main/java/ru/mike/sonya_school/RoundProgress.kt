package ru.mike.sonya_school

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.mike.sonya_school.ui.theme.IslandInk
import ru.mike.sonya_school.ui.theme.IslandMuted
import ru.mike.sonya_school.ui.theme.IslandTeal
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val RouteSky = Color(0xFFDDF5FF)
private val RouteGrass = Color(0xFFBFEAD0)
private val DistantHill = Color(0xFFCFEDD0)
private val NearHill = Color(0xFFACE1BE)
private val SandEdge = Color(0xFFE0BC87)
private val Sand = Color(0xFFFFE6B9)
private val WalkedSand = Color(0xFFFFC46D)
private val SunRay = Color(0xFFF2AC38)
private val SunFace = Color(0xFFFFD664)
private val SunInk = Color(0xFF5F4315)

@Composable
internal fun RoundProgress(
    completed: Int,
    total: Int,
    pathHeight: Dp,
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(
        targetValue = completed.toFloat() / total.coerceAtLeast(1),
        animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
        label = "Положение солнышка",
    )
    Surface(
        modifier = modifier,
        color = RouteSky,
        contentColor = IslandInk,
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 11.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProgressCount("Пройдено", completed, Modifier.weight(1f), TextAlign.Start, IslandTeal)
                ProgressCount("Осталось", total - completed, Modifier.weight(1f), TextAlign.End, IslandInk)
            }
            Canvas(
                Modifier.fillMaxWidth().height(pathHeight).semantics {
                    contentDescription = "Дорожка раунда"
                    progressBarRangeInfo = ProgressBarRangeInfo(completed.toFloat(), 0f..total.toFloat())
                },
            ) {
                drawLandscape()
                val start = Offset(27.dp.toPx(), size.height * .63f)
                val finish = Offset(size.width - 47.dp.toPx(), size.height * .42f)
                if (finish.x <= start.x) return@Canvas

                val trailWidth = finish.x - start.x
                val route = Path().apply {
                    moveTo(start.x, start.y)
                    cubicTo(
                        start.x + .21f * trailWidth, size.height * .21f,
                        start.x + .29f * trailWidth, size.height * .22f,
                        start.x + .48f * trailWidth, size.height * .57f,
                    )
                    cubicTo(
                        start.x + .68f * trailWidth, size.height * .94f,
                        start.x + .78f * trailWidth, size.height * .48f,
                        finish.x, finish.y,
                    )
                }
                val edgeStroke = Stroke(15.dp.toPx(), cap = StrokeCap.Round)
                val trailStroke = Stroke(11.dp.toPx(), cap = StrokeCap.Round)
                drawPath(route, SandEdge, style = edgeStroke)
                drawPath(route, Sand, style = trailStroke)
                val measure = PathMeasure().apply { setPath(route, false) }
                val walked = measure.length * progress.coerceIn(0f, 1f)
                val completedPath = Path()
                if (measure.getSegment(0f, walked, completedPath, startWithMoveTo = true)) {
                    drawPath(completedPath, WalkedSand, style = trailStroke)
                }

                for (step in 1 until 9) {
                    val distance = measure.length * step / 9f
                    val point = measure.getPosition(distance)
                    drawCircle(Color.White.copy(alpha = .7f), 1.65.dp.toPx(), point)
                }
                drawFinishFlag(finish + Offset(16.dp.toPx(), 2.dp.toPx()))
                drawSun(measure.getPosition(walked))
            }
        }
    }
}

private fun DrawScope.drawLandscape() {
    val w = size.width
    val h = size.height
    drawRect(
        Brush.verticalGradient(listOf(RouteSky, Color(0xFFE7F9F1), RouteGrass)),
    )
    val farHill = Path().apply {
        moveTo(0f, h * .53f)
        cubicTo(w * .24f, h * .01f, w * .53f, h * .65f, w * .71f, h * .35f)
        quadraticTo(w * .89f, h * .03f, w, h * .23f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(farHill, DistantHill)
    val nearHill = Path().apply {
        moveTo(0f, h * .82f)
        cubicTo(w * .25f, h * .38f, w * .52f, h * .96f, w * .75f, h * .70f)
        quadraticTo(w * .91f, h * .42f, w, h * .64f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(nearHill, NearHill)
    drawCloud(Offset(w * .25f, h * .15f), 6.dp.toPx())
    drawCloud(Offset(w * .66f, h * .11f), 4.7.dp.toPx())
    drawGrass(Offset(w * .15f, h * .85f))
    drawGrass(Offset(w * .56f, h * .86f))
    drawGrass(Offset(w * .81f, h * .75f))
}

private fun DrawScope.drawCloud(at: Offset, radius: Float) {
    val white = Color.White.copy(alpha = .88f)
    drawOval(white, at - Offset(radius * 1.8f, radius * .15f), Size(radius * 3.8f, radius))
    drawCircle(white, radius * .74f, at + Offset(radius * .37f, -radius * .20f))
    drawCircle(white, radius * .57f, at - Offset(radius * .75f, radius * .06f))
}

private fun DrawScope.drawGrass(at: Offset) {
    val grassInk = Color(0xFF6EB393)
    val blade = 5.dp.toPx()
    drawLine(grassInk, at, at - Offset(blade, blade * .8f), 1.4.dp.toPx(), StrokeCap.Round)
    drawLine(grassInk, at, at - Offset(0f, blade), 1.4.dp.toPx(), StrokeCap.Round)
    drawLine(grassInk, at, at + Offset(blade, -blade * .65f), 1.4.dp.toPx(), StrokeCap.Round)
}

private fun DrawScope.drawFinishFlag(at: Offset) {
    val h = 21.dp.toPx()
    val poleTop = at - Offset(0f, h)
    drawOval(
        Color(0xFF71BB9B),
        at - Offset(6.dp.toPx(), 2.dp.toPx()),
        Size(12.dp.toPx(), 5.dp.toPx()),
    )
    drawLine(IslandTeal, at, poleTop, 2.dp.toPx(), StrokeCap.Round)
    val flag = Path().apply {
        moveTo(poleTop.x, poleTop.y)
        quadraticTo(poleTop.x + 7.dp.toPx(), poleTop.y - 2.dp.toPx(),
            poleTop.x + 14.dp.toPx(), poleTop.y + 2.dp.toPx())
        lineTo(poleTop.x, poleTop.y + 10.dp.toPx())
        close()
    }
    drawPath(flag, IslandTeal)
}

private fun DrawScope.drawSun(at: Offset) {
    val radius = 10.dp.toPx()
    drawCircle(Color(0xFFFFF1BC).copy(alpha = .70f), 17.dp.toPx(), at)
    for (ray in 0 until 8) {
        val angle = ray * PI / 4
        val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
        drawLine(
            color = SunRay,
            start = at + direction * 12.dp.toPx(),
            end = at + direction * 15.dp.toPx(),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
    drawCircle(SunRay, radius, at + Offset(0f, 1.8.dp.toPx()))
    drawCircle(SunFace, radius, at)
    val eyeSpacing = 3.2.dp.toPx()
    val eyeHeight = 1.8.dp.toPx()
    drawCircle(SunInk, 1.08.dp.toPx(), at - Offset(eyeSpacing, eyeHeight))
    drawCircle(SunInk, 1.08.dp.toPx(), at + Offset(eyeSpacing, -eyeHeight))
    drawArc(
        color = SunInk,
        startAngle = 22f,
        sweepAngle = 136f,
        useCenter = false,
        topLeft = at - Offset(2.4.dp.toPx(), .2.dp.toPx()),
        size = Size(4.8.dp.toPx(), 4.dp.toPx()),
        style = Stroke(1.05.dp.toPx(), cap = StrokeCap.Round),
    )
}

@Composable
private fun ProgressCount(label: String, count: Int, modifier: Modifier, alignment: TextAlign, ink: Color) {
    Column(modifier = modifier) {
        Text(
            text = label,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelLarge,
            color = IslandMuted,
            textAlign = alignment,
        )
        Text(
            text = "$count ${wordEnding(count)}",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = ink,
            textAlign = alignment,
        )
    }
}

private fun wordEnding(count: Int): String = when {
    count % 100 in 11..14 -> "слов"
    count % 10 == 1 -> "слово"
    count % 10 in 2..4 -> "слова"
    else -> "слов"
}
