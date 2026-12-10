package ru.mike.sonya_school

internal const val CorrectPoints = 3
internal const val IncorrectPoints = -1
internal const val RoundStarLimit = 5

internal data class RoundStats(val correctAnswers: Int, val errors: Int) {
    val score: Int get() = correctAnswers * CorrectPoints + errors * IncorrectPoints

    val stars: Int
        get() {
            val attempts = correctAnswers.toLong() + errors
            if (attempts == 0L) return 0
            return (RoundStarLimit.toLong() * correctAnswers / attempts).toInt().coerceIn(1, RoundStarLimit)
        }
}

internal data class SpellingRound(
    val passWords: List<Int> = emptyList(),
    val missedWords: List<Int> = emptyList(),
    val position: Int = 0,
    val pass: Int = 0,
    val turn: Int = 0,
    val selected: Int? = null,
    val firstPassCorrect: Int = 0,
) {
    val currentWord: Int? get() = passWords.getOrNull(position)
    val remainingWords: Int
        get() = passWords.size - position - (if (selected == null) 0 else 1) + missedWords.size

    fun stats(totalWords: Int): RoundStats {
        if (passWords.isEmpty()) return RoundStats(0, 0)
        val correctAnswers = totalWords - remainingWords
        val attempts = turn + if (selected == null) 0 else 1
        return RoundStats(correctAnswers, errors = attempts - correctAnswers)
    }

    fun answer(choice: Int, correct: Boolean): SpellingRound {
        val word = currentWord ?: return this
        if (selected != null) return this

        return copy(
            missedWords = if (correct) missedWords else missedWords + word,
            selected = choice,
            firstPassCorrect = firstPassCorrect + if (pass == 0 && correct) 1 else 0,
        )
    }

    fun advance(): SpellingRound {
        if (selected == null) return this

        val next = copy(position = position + 1, turn = turn + 1, selected = null)
        return if (next.currentWord == null && missedWords.isNotEmpty()) {
            next.copy(passWords = missedWords, missedWords = emptyList(), position = 0, pass = pass + 1)
        } else {
            next
        }
    }
}
