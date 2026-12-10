package ru.mike.sonya_school

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ProgressPurple = Color(0xFF6450D8)
private val ProgressBlue = Color(0xFF487DD1)
private val ProgressMint = Color(0xFF279775)
private val StarGold = Color(0xFFFFCF57)
private val StarHalo = Color(0xFFFFF0BE)

@Composable
internal fun RoundProgress(completed: Int, total: Int, modifier: Modifier = Modifier) {
    val progress by animateFloatAsState(
        targetValue = completed.toFloat() / total,
        animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
        label = "Пройденные слова",
    )
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier,
        color = colors.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 5.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProgressCount("Пройдено", completed, Modifier.weight(1f), TextAlign.Start, colors.primary)
                ProgressCount("Осталось", total - completed, Modifier.weight(1f), TextAlign.End, colors.onSurface)
            }
            Canvas(
                Modifier.fillMaxWidth().height(32.dp).semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(completed.toFloat(), 0f..total.toFloat())
                },
            ) {
                val inset = 13.dp.toPx()
                val height = 13.dp.toPx()
                val trackWidth = (size.width - 2 * inset).coerceAtLeast(0f)
                if (trackWidth == 0f) return@Canvas

                val corner = CornerRadius(height / 2)
                val rail = Offset(inset, center.y - height / 2)
                val fillWidth = trackWidth * progress
                drawRoundRect(colors.secondaryContainer, rail, Size(trackWidth, height), corner)
                if (fillWidth > 0f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(ProgressPurple, ProgressBlue, ProgressMint),
                            startX = inset,
                            endX = inset + trackWidth,
                        ),
                        topLeft = rail,
                        size = Size(fillWidth, height),
                        cornerRadius = corner,
                    )
                }

                val starCenter = Offset(inset + fillWidth, center.y)
                drawCircle(StarHalo, radius = 12.dp.toPx(), center = starCenter)
                val radius = 9.dp.toPx()
                val star = Path().apply {
                    repeat(10) { vertex ->
                        val angle = vertex * PI / 5 - PI / 2
                        val arm = if (vertex % 2 == 0) radius else radius * .48f
                        val x = starCenter.x + arm * cos(angle).toFloat()
                        val y = starCenter.y + arm * sin(angle).toFloat()
                        if (vertex == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }
                drawPath(star, StarGold)
            }
        }
    }
}

@Composable
private fun ProgressCount(label: String, count: Int, modifier: Modifier, alignment: TextAlign, ink: Color) {
    Column(modifier = modifier) {
        Text(
            text = label,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = alignment,
        )
        Text(
            text = "$count ${wordEnding(count)}",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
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
