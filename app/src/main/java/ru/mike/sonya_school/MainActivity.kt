package ru.mike.sonya_school

import android.content.Context
import android.graphics.Color.TRANSPARENT
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import ru.mike.sonya_school.ui.theme.IslandEdge
import ru.mike.sonya_school.ui.theme.IslandFoam
import ru.mike.sonya_school.ui.theme.IslandGold
import ru.mike.sonya_school.ui.theme.IslandGoldDepth
import ru.mike.sonya_school.ui.theme.IslandGoldInk
import ru.mike.sonya_school.ui.theme.IslandInk
import ru.mike.sonya_school.ui.theme.IslandMuted
import ru.mike.sonya_school.ui.theme.IslandPaper
import ru.mike.sonya_school.ui.theme.IslandTeal
import ru.mike.sonya_school.ui.theme.IslandTealDepth
import ru.mike.sonya_school.ui.theme.Sonya_schoolTheme
import kotlin.random.Random

private val QuestionsByLetter = SpellingWords.groupBy(SpellingQuestion::letter).toSortedMap()
private val AllLetters = QuestionsByLetter.keys.joinToString("")
private val AnswerShape = RoundedCornerShape(16.dp)

private const val TextSizePreference = "text_size"
private const val CorrectAnswerPauseMillis = 1100L
private const val WrongAnswerPauseMillis = 3100L

private enum class TextSize(val label: String, val multiplier: Float) {
    Normal("Обычный", 1f),
    Large("Крупный", 1.18f),
    ExtraLarge("Очень крупный", 1.34f),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(TRANSPARENT, TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(TRANSPARENT, TRANSPARENT),
        )
        val preferences = getPreferences(Context.MODE_PRIVATE)
        val savedSize = TextSize.entries.getOrElse(preferences.getInt(TextSizePreference, 0)) { TextSize.Normal }
        setContent {
            var textSize by remember { mutableStateOf(savedSize) }
            WordGameApp(textSize) { size ->
                textSize = size
                preferences.edit().putInt(TextSizePreference, size.ordinal).apply()
            }
        }
    }
}

@Composable
private fun WordGameApp(textSize: TextSize, onTextSizeChange: (TextSize) -> Unit) {
    var showTextSizes by rememberSaveable { mutableStateOf(false) }
    Sonya_schoolTheme(textScale = textSize.multiplier) {
        Scaffold(modifier = Modifier.fillMaxSize()) { insets ->
            SpellingGame(
                modifier = Modifier.padding(insets),
                textSizesOpen = showTextSizes,
                onTextSize = { showTextSizes = true },
            )
        }

        if (showTextSizes) {
            AlertDialog(
                onDismissRequest = { showTextSizes = false },
                title = { Text("Размер текста") },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        TextSize.entries.forEach { size ->
                            Row(
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    .selectable(
                                        selected = textSize == size,
                                        role = Role.RadioButton,
                                        onClick = {
                                            showTextSizes = false
                                            onTextSizeChange(size)
                                        },
                                    ),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(selected = textSize == size, onClick = null)
                                Text(size.label, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showTextSizes = false }) { Text("Готово") } },
            )
        }
    }
}

private val SpellingRoundSaver = mapSaver(
    save = { round: SpellingRound ->
        mapOf(
            "passWords" to round.passWords.toIntArray(),
            "missedWords" to round.missedWords.toIntArray(),
            "position" to round.position,
            "pass" to round.pass,
            "turn" to round.turn,
            "selected" to round.selected,
            "firstPassCorrect" to round.firstPassCorrect,
        )
    },
    restore = {
        SpellingRound(
            passWords = (it.getValue("passWords") as IntArray).toList(),
            missedWords = (it.getValue("missedWords") as IntArray).toList(),
            position = it.getValue("position") as Int,
            pass = it.getValue("pass") as Int,
            turn = it.getValue("turn") as Int,
            selected = it["selected"] as? Int,
            firstPassCorrect = it.getValue("firstPassCorrect") as Int,
        )
    },
)

private sealed interface GameScreen {
    data object Letters : GameScreen
    data object Finished : GameScreen
    data class Word(
        val turn: Int,
        val question: SpellingQuestion,
        val selected: Int?,
    ) : GameScreen
}

@Composable
private fun SpellingGame(modifier: Modifier, textSizesOpen: Boolean, onTextSize: () -> Unit) {
    var letters by rememberSaveable { mutableStateOf("") }
    var seed by rememberSaveable { mutableIntStateOf(0) }
    var round by rememberSaveable(stateSaver = SpellingRoundSaver) { mutableStateOf(SpellingRound()) }
    var askingToLeave by rememberSaveable { mutableStateOf(false) }

    val questions = remember(letters, seed) { createRound(letters, seed) }
    val hareFrames = rememberHareFrames()
    val stats = round.stats(questions.size)
    val playing = round.passWords.isNotEmpty()
    val wordIndex = round.currentWord
    val question = wordIndex?.let { index ->
        val word = questions[index]
        if (round.pass == 0) word
        else word.copy(options = word.options.shuffled(Random(seed + 31 * round.pass + index)))
    }
    val selectedChoice = round.selected
    val canAdvance = !askingToLeave && !textSizesOpen
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(round.turn, selectedChoice, canAdvance, lifecycle) {
        if (!canAdvance || question == null || selectedChoice == null) return@LaunchedEffect

        val answeredTurn = round.turn
        val pause = if (question.options[selectedChoice] == question.correct) {
            CorrectAnswerPauseMillis
        } else {
            WrongAnswerPauseMillis
        }
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            delay(pause)
            if (round.turn == answeredTurn && !askingToLeave) round = round.advance()
        }
    }

    fun startRound() {
        seed = Random.nextInt()
        val wordCount = letters.sumOf { QuestionsByLetter.getValue(it).size }
        round = SpellingRound(passWords = List(wordCount) { it })
    }

    fun returnToLetters() {
        askingToLeave = false
        round = SpellingRound()
    }

    fun requestExit() {
        if (question != null && (round.turn > 0 || round.selected != null)) {
            askingToLeave = true
        } else {
            returnToLetters()
        }
    }

    BackHandler(enabled = playing, onBack = ::requestExit)

    val screen = when {
        !playing -> GameScreen.Letters
        question == null -> GameScreen.Finished
        else -> GameScreen.Word(
            turn = round.turn,
            question = question,
            selected = selectedChoice,
        )
    }
    Column(modifier.fillMaxSize()) {
        val header = Modifier.align(Alignment.CenterHorizontally)
            .widthIn(max = 520.dp).fillMaxWidth()
            .padding(start = 22.dp, end = 22.dp, top = 10.dp, bottom = 4.dp)
        if (screen is GameScreen.Word) {
            RoundHeader(
                modifier = header,
                score = stats.score,
                completed = stats.correctAnswers,
                total = questions.size,
                reviewLabel = if (round.pass > 0) {
                    "Повтор ошибок · ${round.position + 1} из ${round.passWords.size}"
                } else null,
                onLetters = ::requestExit,
                onTextSize = onTextSize,
            )
        } else {
            IslandToolbar(header, onTextSize)
        }
        AnimatedContent(
            targetState = screen,
            contentKey = {
                when (it) {
                    is GameScreen.Word -> it.turn
                    GameScreen.Letters -> -1
                    GameScreen.Finished -> -2
                }
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
            transitionSpec = {
                val direction = if (targetState == GameScreen.Letters || initialState == GameScreen.Finished) -1 else 1
                (fadeIn(tween(190, delayMillis = 35)) +
                    slideInHorizontally(tween(250)) { width -> direction * width / 7 }) togetherWith
                    (fadeOut(tween(140)) +
                        slideOutHorizontally(tween(220)) { width -> -direction * width / 9 })
            },
            label = "Переход между экранами",
        ) { page ->
            val pageModifier = Modifier.widthIn(max = 520.dp).fillMaxSize().padding(horizontal = 22.dp)
            when (page) {
                GameScreen.Letters -> LetterPicker(
                    modifier = pageModifier,
                    letters = letters,
                    onToggleLetter = { letter ->
                        if (round.passWords.isEmpty()) {
                            letters = if (letter in letters) letters.replace(letter.toString(), "") else letters + letter
                        }
                    },
                    onToggleAll = {
                        if (round.passWords.isEmpty()) {
                            letters = if (letters.length == AllLetters.length) "" else AllLetters
                        }
                    },
                    onStart = { if (round.passWords.isEmpty()) startRound() },
                )

                GameScreen.Finished -> Results(
                    modifier = pageModifier,
                    stats = stats,
                    firstPassCorrect = round.firstPassCorrect,
                    total = questions.size,
                    onReplay = { if (round.currentWord == null) startRound() },
                    onLetters = { if (round.currentWord == null) returnToLetters() },
                )

                is GameScreen.Word -> QuestionScreen(
                    modifier = pageModifier,
                    question = page.question,
                    selected = page.selected,
                    hareFrames = hareFrames,
                    onChoose = { choice ->
                        if (round.turn == page.turn) {
                            round = round.answer(choice, page.question.options[choice] == page.question.correct)
                        }
                    },
                )
            }
        }

    }

    if (askingToLeave) {
        AlertDialog(
            onDismissRequest = { askingToLeave = false },
            title = { Text("Выйти из игры?") },
            text = { Text("Текущий результат сбросится.") },
            confirmButton = { TextButton(onClick = ::returnToLetters) { Text("К буквам") } },
            dismissButton = { TextButton(onClick = { askingToLeave = false }) { Text("Продолжить игру") } },
        )
    }
}

@Composable
private fun GamePage(
    modifier: Modifier,
    footer: @Composable ColumnScope.() -> Unit,
    contentAlignment: Alignment = Alignment.TopCenter,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = contentAlignment) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content,
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = footer,
        )
    }
}

@Composable
private fun LetterPicker(
    modifier: Modifier,
    letters: String,
    onToggleLetter: (Char) -> Unit,
    onToggleAll: () -> Unit,
    onStart: () -> Unit,
) {
    val wordCount = letters.sumOf { QuestionsByLetter.getValue(it).size }
    GamePage(
        modifier = modifier,
        footer = {
            Text("Выбрано ${letters.length} из ${AllLetters.length} букв", style = MaterialTheme.typography.bodyMedium)
            PrimaryButton(
                text = if (wordCount > 0) "Начать игру ($wordCount)" else "Начать игру",
                enabled = wordCount > 0,
                onClick = onStart,
            )
        },
    ) {
        IslandHero()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Буквы", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            TextButton(onClick = onToggleAll) {
                Text(if (letters.length == AllLetters.length) "Снять выбор" else "Выбрать все")
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AllLetters.chunked(5).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { letter ->
                        val selected = letter in letters
                        RaisedIslandTile(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                                .selectable(selected, role = Role.Checkbox, onClick = { onToggleLetter(letter) }),
                            radius = 14.dp,
                            color = if (selected) IslandGold else IslandPaper,
                            depthColor = if (selected) IslandGoldDepth else IslandEdge,
                            ink = if (selected) IslandGoldInk else IslandInk,
                            borderColor = if (selected) null else IslandEdge,
                        ) {
                            Box(Modifier.heightIn(min = 47.dp).padding(vertical = 5.dp), contentAlignment = Alignment.Center) {
                                Text(letter.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                    repeat(5 - row.length) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun RoundHeader(
    modifier: Modifier,
    score: Int,
    completed: Int,
    total: Int,
    reviewLabel: String?,
    onLetters: () -> Unit,
    onTextSize: () -> Unit,
) {
    val compact = LocalConfiguration.current.screenHeightDp < 490
    Column(modifier, verticalArrangement = Arrangement.spacedBy(9.dp)) {
        RoundToolbar(score, onLetters, onTextSize)
        RoundProgress(
            completed = completed,
            total = total,
            pathHeight = if (compact) 66.dp else 99.dp,
            modifier = Modifier.fillMaxWidth(),
        )
        if (reviewLabel != null) {
            Surface(color = IslandFoam, contentColor = IslandInk, shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = reviewLabel,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun QuestionScreen(
    modifier: Modifier,
    question: SpellingQuestion,
    selected: Int?,
    hareFrames: Map<HarePose, ImageBitmap>,
    onChoose: (Int) -> Unit,
) {
    val correct = selected?.let { question.options[it] == question.correct }
    Box(modifier) {
        GamePage(
            modifier = Modifier.fillMaxSize().shakeOnWrongAnswer(correct == false),
            footer = {
                if (correct != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                        shape = RoundedCornerShape(14.dp),
                        color = if (correct) RoundCorrectFill else RoundWrongFill,
                        contentColor = if (correct) RoundCorrectInk else RoundWrongInk,
                    ) {
                        BoxWithConstraints(Modifier.fillMaxWidth().padding(10.dp)) {
                            val mascotHeight = (maxWidth * .30f).coerceIn(68.dp, 106.dp)
                            val mascotWidth = if (correct) mascotHeight else (maxWidth * .40f).coerceIn(88.dp, 142.dp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f).padding(start = 3.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = if (correct) "Верно! +$CorrectPoints" else "Ошибка. −${-IncorrectPoints}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    if (!correct) {
                                        Text("Правильный ответ — ${question.correct}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                AnswerMascot(
                                    correct = correct,
                                    hareFrames = hareFrames,
                                    modifier = Modifier.width(mascotWidth).height(mascotHeight),
                                )
                            }
                        }
                    }
                }
            },
        ) {
            Text(
                text = "Как пишется слово?",
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                question.options.forEachIndexed { choice, word ->
                    RoundAnswerCard(
                        word = word,
                        choice = choice,
                        selected = selected,
                        correctWord = question.correct,
                        onChoose = { onChoose(choice) },
                    )
                }
            }
        }
        if (correct == true) AnswerConfetti(Modifier.matchParentSize())
    }
}

@Composable
private fun Results(
    modifier: Modifier,
    stats: RoundStats,
    firstPassCorrect: Int,
    total: Int,
    onReplay: () -> Unit,
    onLetters: () -> Unit,
) {
    GamePage(
        modifier = modifier,
        contentAlignment = Alignment.Center,
        footer = {
            PrimaryButton(text = "Сыграть ещё раз", onClick = onReplay)
            IslandSoftButton(text = "Выбрать буквы", onClick = onLetters, modifier = Modifier.fillMaxWidth())
        },
    ) {
        IslandResultBanner(score = stats.score, stars = stats.stars)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ResultDetail("С первого раза", "$firstPassCorrect из $total", Modifier.weight(1f))
            ResultDetail("Ошибок", stats.errors.toString(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun ResultDetail(label: String, value: String, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(17.dp),
        color = IslandPaper,
        contentColor = IslandInk,
        border = BorderStroke(1.dp, IslandEdge),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                color = IslandTeal,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Black,
            )
        }
    }
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    RaisedIslandTile(
        modifier = Modifier.fillMaxWidth().clip(AnswerShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        color = if (enabled) IslandTeal else IslandFoam,
        ink = if (enabled) Color.White else IslandMuted,
        depthColor = if (enabled) IslandTealDepth else IslandEdge,
        radius = 16.dp,
    ) {
        Box(
            modifier = Modifier.heightIn(min = 52.dp).padding(horizontal = 12.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
        }
    }
}
