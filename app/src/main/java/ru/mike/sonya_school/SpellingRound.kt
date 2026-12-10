package ru.mike.sonya_school

internal data class SpellingRound(
    val passWords: List<Int> = emptyList(),
    val missedWords: List<Int> = emptyList(),
    val position: Int = 0,
    val pass: Int = 0,
    val turn: Int = 0,
    val selected: Int? = null,
    val score: Int = 0,
    val firstPassCorrect: Int = 0,
) {
    val currentWord: Int? get() = passWords.getOrNull(position)
    val remainingWords: Int
        get() = passWords.size - position - (if (selected == null) 0 else 1) + missedWords.size

    fun answer(choice: Int, correct: Boolean): SpellingRound {
        val word = currentWord ?: return this
        if (selected != null) return this

        return copy(
            missedWords = if (correct) missedWords else missedWords + word,
            selected = choice,
            score = score + if (correct) CorrectPoints else IncorrectPoints,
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
