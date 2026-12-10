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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import ru.mike.sonya_school.ui.theme.Sonya_schoolTheme
import kotlin.random.Random

private val QuestionsByLetter = SpellingWords.groupBy(SpellingQuestion::letter).toSortedMap()
private val AllLetters = QuestionsByLetter.keys.joinToString("")
private val AnswerShape = RoundedCornerShape(16.dp)
private val Marker = Color(0xFFFFE790)
private val RightBackground = Color(0xFFDDF5E8)
private val RightInk = Color(0xFF14543A)
private val WrongBackground = Color(0xFFFFE4E8)
private val WrongInk = Color(0xFF98243A)

private const val TextSizePreference = "text_size"
private const val CorrectAnswerPauseMillis = 1100L
private const val WrongAnswerPauseMillis = 2300L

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
            Column(
                modifier = Modifier.fillMaxSize().padding(insets),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = { showTextSizes = true }) { Text("Размер текста") }
                }
                SpellingGame(Modifier.weight(1f), textSizesOpen = showTextSizes)
            }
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
            "score" to round.score,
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
            score = it.getValue("score") as Int,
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
private fun SpellingGame(modifier: Modifier, textSizesOpen: Boolean) {
    var letters by rememberSaveable { mutableStateOf("") }
    var seed by rememberSaveable { mutableIntStateOf(0) }
    var round by rememberSaveable(stateSaver = SpellingRoundSaver) { mutableStateOf(SpellingRound()) }
    var askingToLeave by rememberSaveable { mutableStateOf(false) }

    val questions = remember(letters, seed) { createRound(letters, seed) }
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
        if (screen is GameScreen.Word) {
            RoundHeader(
                modifier = Modifier.align(Alignment.CenterHorizontally)
                    .widthIn(max = 520.dp).fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 4.dp),
                score = round.score,
                completed = questions.size - round.remainingWords,
                total = questions.size,
                reviewLabel = if (round.pass > 0) {
                    "Повтор ошибок · ${round.position + 1} из ${round.passWords.size}"
                } else null,
                onLetters = ::requestExit,
            )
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
            val pageModifier = Modifier.widthIn(max = 520.dp).fillMaxSize().padding(horizontal = 24.dp)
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
                    score = round.score,
                    correctCount = round.firstPassCorrect,
                    total = questions.size,
                    onReplay = { if (round.currentWord == null) startRound() },
                    onLetters = { if (round.currentWord == null) returnToLetters() },
                )

                is GameScreen.Word -> QuestionScreen(
                    modifier = pageModifier,
                    question = page.question,
                    selected = page.selected,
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
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(top = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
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
        Text(
            text = "Словарные\nслова",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Black,
        )
        Text("Выбери одну или несколько букв.", style = MaterialTheme.typography.bodyLarge)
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
                        Surface(
                            modifier = Modifier.weight(1f).heightIn(min = 50.dp)
                                .selectable(selected, role = Role.Checkbox, onClick = { onToggleLetter(letter) }),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) Marker else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(letter.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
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
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onLetters) { Text("К буквам") }
            Surface(color = Marker, shape = RoundedCornerShape(12.dp)) {
                Text(
                    text = "Счёт $score",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        RoundProgress(completed, total, Modifier.fillMaxWidth())
        if (reviewLabel != null) {
            Text(reviewLabel, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun QuestionScreen(
    modifier: Modifier,
    question: SpellingQuestion,
    selected: Int?,
    onChoose: (Int) -> Unit,
) {
    val correct = selected?.let { question.options[it] == question.correct }
    Box(modifier) {
        GamePage(
            modifier = Modifier.fillMaxSize().shakeOnWrongAnswer(correct == false),
            footer = {
                if (correct != null) {
                    Column(
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = if (correct) "Верно! +3" else "Ошибка. −2",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (correct) RightInk else WrongInk,
                        )
                        if (!correct) {
                            Text("Правильный ответ — ${question.correct}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
        ) {
            Text(
                "Как пишется слово?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                question.options.forEachIndexed { choice, option ->
                    val isRight = selected != null && option == question.correct
                    val isWrong = selected == choice && !isRight
                    val ink = when {
                        isRight -> RightInk
                        isWrong -> WrongInk
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            .dropOnWrongChoice(isWrong)
                            .clickable(enabled = selected == null, role = Role.Button, onClick = { onChoose(choice) }),
                        shape = AnswerShape,
                        color = when {
                            isRight -> RightBackground
                            isWrong -> WrongBackground
                            else -> MaterialTheme.colorScheme.surface
                        },
                        contentColor = ink,
                        border = BorderStroke(
                            1.dp,
                            if (isRight || isWrong) ink else MaterialTheme.colorScheme.outlineVariant,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                option,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (isRight || isWrong) {
                                Text(if (isRight) "✓" else "×", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

        }
        if (correct == true) AnswerConfetti(Modifier.matchParentSize())
    }
}

@Composable
private fun Results(
    modifier: Modifier,
    score: Int,
    correctCount: Int,
    total: Int,
    onReplay: () -> Unit,
    onLetters: () -> Unit,
) {
    GamePage(
        modifier = modifier,
        footer = {
            PrimaryButton(text = "Сыграть ещё раз", onClick = onReplay)
            OutlinedButton(
                onClick = onLetters,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = AnswerShape,
            ) { Text("Выбрать буквы") }
        },
    ) {
        Text("Игра закончена", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Marker,
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("Твой счёт", style = MaterialTheme.typography.titleMedium)
                Text(score.toString(), style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Black)
                Text("С первого раза $correctCount из $total", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
        shape = AnswerShape,
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}
