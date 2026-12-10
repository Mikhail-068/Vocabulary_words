package ru.mike.sonya_school

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.mike.sonya_school.ui.theme.IslandEdge
import ru.mike.sonya_school.ui.theme.IslandFoam
import ru.mike.sonya_school.ui.theme.IslandGold
import ru.mike.sonya_school.ui.theme.IslandGoldDepth
import ru.mike.sonya_school.ui.theme.IslandGoldInk
import ru.mike.sonya_school.ui.theme.IslandInk
import ru.mike.sonya_school.ui.theme.IslandMuted
import ru.mike.sonya_school.ui.theme.IslandPaper
import ru.mike.sonya_school.ui.theme.IslandShore
import ru.mike.sonya_school.ui.theme.IslandTeal
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun IslandToolbar(modifier: Modifier, onTextSize: () -> Unit) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Словарные слова",
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
        )
        IslandTextSizeButton(onTextSize)
    }
}

@Composable
internal fun IslandTextSizeButton(onClick: () -> Unit) {
    IslandSoftButton(
        text = "Аа",
        modifier = Modifier.semantics { contentDescription = "Размер текста" },
        onClick = onClick,
    )
}

@Composable
internal fun IslandSoftButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(
        modifier = modifier.heightIn(min = 46.dp),
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        colors = ButtonDefaults.textButtonColors(containerColor = IslandFoam, contentColor = IslandInk),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
internal fun RaisedIslandTile(
    modifier: Modifier,
    color: Color,
    depthColor: Color,
    ink: Color,
    radius: Dp,
    borderColor: Color? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Box(modifier.background(depthColor, shape).padding(bottom = 3.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = color,
            contentColor = ink,
            border = borderColor?.let { BorderStroke(1.dp, it) },
            content = content,
        )
    }
}

@Composable
internal fun IslandHero() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = IslandShore,
        contentColor = IslandInk,
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val showWideArt = maxWidth >= 280.dp
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 126.dp)
                    .padding(start = 16.dp, end = 5.dp, top = 14.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Острова слов", style = MaterialTheme.typography.displaySmall)
                    Text(
                        "Выбери буквы для раунда",
                        color = IslandMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                IslandIllustration(Modifier.width(if (showWideArt) 120.dp else 84.dp))
            }
        }
    }
}

@Composable
private fun IslandIllustration(modifier: Modifier) {
    Box(modifier.height(94.dp).clearAndSetSemantics {}) {
        Canvas(Modifier.matchParentSize()) {
            val land = Size(size.width * .94f, size.height * .45f)
            val origin = Offset(size.width * .01f, size.height * .48f)
            rotate(-13f, pivot = Offset(center.x, size.height * .72f)) {
                drawOval(
                    Color(0xFF91DFCD),
                    origin - Offset(size.width * .035f, -size.height * .10f),
                    Size(size.width, land.height * 1.15f),
                )
                drawOval(Color(0xFF319A86), origin + Offset(0f, size.height * .071f), land)
                drawOval(Color(0xFF73D4AD), origin, land)
                drawOval(
                    Color(0xFFACEAD3),
                    origin + Offset(3.dp.toPx(), 2.dp.toPx()),
                    Size((land.width - 6.dp.toPx()).coerceAtLeast(1f), land.height - 4.dp.toPx()),
                    style = Stroke(1.dp.toPx()),
                )
            }
        }
        LetterBlock(
            letter = "А",
            modifier = Modifier.align(Alignment.TopEnd).offset(x = (-9).dp, y = 8.dp).rotate(12f),
            blockSize = 53.dp,
            color = IslandGold,
            depth = IslandGoldDepth,
            ink = IslandGoldInk,
        )
        LetterBlock(
            letter = "Я",
            modifier = Modifier.align(Alignment.BottomStart).offset(x = 8.dp, y = (-21).dp).rotate(-13f),
            blockSize = 32.dp,
            color = IslandPaper,
            depth = IslandEdge,
            ink = IslandTeal,
        )
    }
}

@Composable
private fun LetterBlock(letter: String, modifier: Modifier, blockSize: Dp, color: Color, depth: Color, ink: Color) {
    val shape = RoundedCornerShape(blockSize * .2f)
    Box(modifier.size(blockSize).clip(shape).background(depth).padding(bottom = 4.dp)) {
        Box(
            modifier = Modifier.matchParentSize().background(color, shape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = letter,
                color = ink,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = (blockSize.value * .62f).sp,
                    lineHeight = (blockSize.value * .68f).sp,
                ),
                fontWeight = FontWeight.Black,
            )
        }
    }
}

@Composable
internal fun IslandResultBanner(score: Int, stars: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = IslandShore,
        contentColor = IslandInk,
    ) {
        Box {
            Canvas(Modifier.matchParentSize().clearAndSetSemantics {}) {
                drawCircle(IslandFoam.copy(alpha = .8f), size.width * .32f, Offset(size.width * .95f, 0f))
                drawCircle(IslandFoam.copy(alpha = .8f), size.width * .24f, Offset(0f, size.height))
                drawCircle(IslandGold.copy(alpha = .85f), 5.dp.toPx(), Offset(size.width * .14f, size.height * .44f))
                drawCircle(IslandGold.copy(alpha = .85f), 4.dp.toPx(), Offset(size.width * .85f, size.height * .55f))
                drawCircle(IslandPaper, 3.dp.toPx(), Offset(size.width * .18f, size.height * .53f))
                drawCircle(IslandPaper, 3.dp.toPx(), Offset(size.width * .81f, size.height * .44f))
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text("Раунд пройден", style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
                Text(
                    "Твой счёт",
                    color = IslandMuted,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                )
                ValuedMedal(score)
                RoundStars(stars)
                Text(
                    "$stars из $RoundStarLimit звёзд",
                    color = IslandTeal,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Black,
                )
            }
        }
    }
}

@Composable
private fun ValuedMedal(score: Int) {
    val shape = RoundedCornerShape(37.dp)
    Box(
        modifier = Modifier.widthIn(min = 132.dp).heightIn(min = 113.dp)
            .background(IslandGoldDepth, shape).padding(bottom = 6.dp),
    ) {
        Surface(modifier = Modifier.matchParentSize(), shape = shape, color = IslandGold) {}
        Box(
            modifier = Modifier.widthIn(min = 132.dp).heightIn(min = 107.dp).padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = score.toString(),
                color = IslandGoldInk,
                style = MaterialTheme.typography.displayLarge,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Black,
            )
        }
    }
}

@Composable
private fun RoundStars(stars: Int) {
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(stars) {
        reveal.snapTo(0f)
        reveal.animateTo(stars.toFloat(), tween(durationMillis = 740))
    }

    Canvas(Modifier.fillMaxWidth().height(43.dp).clearAndSetSemantics {}) {
        val step = (size.width / RoundStarLimit).coerceAtMost(46.dp.toPx())
        val radius = (step * .38f).coerceAtMost(18.dp.toPx())
        val left = center.x - step * (RoundStarLimit - 1) / 2f
        repeat(RoundStarLimit) { index ->
            val at = Offset(left + index * step, center.y)
            val earned = (reveal.value - index).coerceIn(0f, 1f)
            drawPath(starPath(at, radius), IslandEdge)
            if (earned > 0f) {
                val growing = radius * (.86f + .14f * earned)
                drawPath(starPath(at + Offset(0f, 2.dp.toPx()), growing), IslandGoldDepth.copy(alpha = earned))
                drawPath(starPath(at, growing), IslandGold.copy(alpha = earned))
            }
        }
    }
}

private fun starPath(at: Offset, radius: Float): Path = Path().apply {
    repeat(10) { point ->
        val angle = point * PI / 5 - PI / 2
        val arm = if (point % 2 == 0) radius else radius * .48f
        val x = at.x + arm * cos(angle).toFloat()
        val y = at.y + arm * sin(angle).toFloat()
        if (point == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}
