package ru.mike.sonya_school

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.mike.sonya_school.ui.theme.IslandEdge
import ru.mike.sonya_school.ui.theme.IslandFoam
import ru.mike.sonya_school.ui.theme.IslandGold
import ru.mike.sonya_school.ui.theme.IslandGoldInk
import ru.mike.sonya_school.ui.theme.IslandInk
import ru.mike.sonya_school.ui.theme.IslandPaper
import ru.mike.sonya_school.ui.theme.IslandTeal

internal val RoundCorrectFill = Color(0xFFD8F6E4)
internal val RoundCorrectInk = Color(0xFF135A3C)
internal val RoundWrongFill = Color(0xFFFFE0E7)
internal val RoundWrongInk = Color(0xFF8F2540)

private data class AnswerColors(val face: Color, val edge: Color)

private val AnswerPalettes = listOf(
    AnswerColors(Color(0xFFF3F8FF), Color(0xFFB9D2EC)),
    AnswerColors(Color(0xFFFFF4E3), Color(0xFFE8C5A3)),
    AnswerColors(Color(0xFFF4EFFF), Color(0xFFD5C4EF)),
    AnswerColors(Color(0xFFFFF6D8), Color(0xFFE3CD91)),
)

@Composable
internal fun RoundToolbar(score: Int, onLetters: () -> Unit, onTextSize: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = IslandPaper,
        border = BorderStroke(1.dp, IslandEdge),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = onLetters,
                modifier = Modifier.heightIn(min = 46.dp),
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 7.dp),
            ) {
                Canvas(Modifier.size(17.dp)) {
                    val width = 2.dp.toPx()
                    val point = Offset(size.width * .31f, center.y)
                    drawLine(IslandTeal, Offset(size.width * .63f, size.height * .23f), point, width, StrokeCap.Round)
                    drawLine(IslandTeal, point, Offset(size.width * .63f, size.height * .77f), width, StrokeCap.Round)
                }
                Text(
                    "К буквам",
                    modifier = Modifier.padding(start = 4.dp),
                    color = IslandInk,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(Modifier.weight(1f))
            Surface(
                modifier = Modifier.clearAndSetSemantics { contentDescription = "Счёт $score" },
                shape = RoundedCornerShape(16.dp),
                color = IslandGold,
                contentColor = IslandGoldInk,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ScoreCoin()
                    Column {
                        Text("Счёт", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text(score.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    }
                }
            }
            TextButton(
                onClick = onTextSize,
                modifier = Modifier.heightIn(min = 46.dp).semantics { contentDescription = "Размер текста" },
                shape = CircleShape,
                colors = ButtonDefaults.textButtonColors(containerColor = IslandFoam, contentColor = IslandInk),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
            ) {
                Text("Аа", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun ScoreCoin() {
    Canvas(Modifier.size(19.dp)) {
        drawCircle(Color(0xFFC88727), radius = size.minDimension * .48f)
        drawCircle(Color(0xFFFFC854), radius = size.minDimension * .38f)
        drawCircle(Color(0xFFFFEAA8), radius = size.minDimension * .19f)
    }
}

@Composable
internal fun RoundAnswerCard(
    word: String,
    choice: Int,
    selected: Int?,
    correctWord: String,
    onChoose: () -> Unit,
) {
    val right = selected != null && word == correctWord
    val wrong = selected == choice && !right
    val normal = AnswerPalettes[choice]
    val face = when {
        right -> RoundCorrectFill
        wrong -> RoundWrongFill
        else -> normal.face
    }
    val ink = when {
        right -> RoundCorrectInk
        wrong -> RoundWrongInk
        else -> IslandInk
    }
    val edge = when {
        right -> Color(0xFF8FCBA7)
        wrong -> Color(0xFFE5A1AE)
        else -> normal.edge
    }

    RaisedIslandTile(
        modifier = Modifier.fillMaxWidth().dropOnWrongChoice(wrong).clip(RoundedCornerShape(22.dp))
            .clickable(enabled = selected == null, role = Role.Button, onClick = onChoose),
        color = face,
        depthColor = edge,
        ink = ink,
        borderColor = edge,
        radius = 22.dp,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().heightIn(min = 77.dp).padding(horizontal = 13.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            val sideSpace = 19.dp
            val baseStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold)
            val textMeasurer = rememberTextMeasurer()
            val available = with(LocalDensity.current) { (maxWidth - sideSpace * 2).roundToPx() }
            val scale = remember(word, baseStyle, available, textMeasurer) {
                val measured = textMeasurer.measure(
                    text = AnnotatedString(word),
                    style = baseStyle,
                    softWrap = false,
                    maxLines = 1,
                ).size.width.coerceAtLeast(1)
                val fit = (available.toFloat() / measured).coerceAtMost(1f)
                if (' ' !in word && fit >= .72f) fit else 1f
            }
            Text(
                text = word,
                modifier = Modifier.fillMaxWidth().padding(horizontal = sideSpace),
                style = baseStyle.copy(
                    fontSize = baseStyle.fontSize * scale,
                    lineHeight = baseStyle.lineHeight * scale,
                ),
                textAlign = TextAlign.Center,
            )
            if (right || wrong) {
                Text(
                    text = if (right) "✓" else "×",
                    modifier = Modifier.align(Alignment.CenterEnd).clearAndSetSemantics {},
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                )
            }
        }
    }
}
