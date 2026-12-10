package ru.mike.sonya_school

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpellingRoundTest {
    @Test
    fun overallProgressOnlyAdvancesOnCorrectAnswers() {
        var round = SpellingRound(passWords = listOf(4, 8))
        assertEquals(2, round.remainingWords)
        round = round.answer(1, correct = false)
        assertEquals(2, round.remainingWords)
        round = round.advance().answer(2, correct = true)
        assertEquals(1, round.remainingWords)
        round = round.advance()
        assertEquals(1, round.pass)
        assertEquals(1, round.remainingWords)
        round = round.answer(1, correct = false).advance()
        assertEquals(1, round.remainingWords)
        round = round.answer(3, correct = true)
        assertEquals(0, round.remainingWords)
        assertEquals(0, round.advance().remainingWords)
    }

    @Test
    fun onlyMissedWordsReturnAfterEachPass() {
        var round = SpellingRound(passWords = listOf(4, 8, 2))

        round = round.answer(1, correct = false).advance()
        assertEquals(8, round.currentWord)
        assertEquals(0, round.pass)

        round = round.answer(2, correct = true).advance()
        assertEquals(2, round.currentWord)

        round = round.answer(0, correct = false).advance()
        assertEquals(listOf(4, 2), round.passWords)
        assertEquals(1, round.pass)

        round = round.answer(3, correct = false).advance()
        assertEquals(2, round.currentWord)

        round = round.answer(2, correct = true).advance()
        assertEquals(listOf(4), round.passWords)
        assertEquals(2, round.pass)

        round = round.answer(0, correct = true).advance()
        assertNull(round.currentWord)
        assertEquals(1, round.firstPassCorrect)
        assertEquals(RoundStats(correctAnswers = 3, errors = 3), round.stats(totalWords = 3))
        assertEquals(6, round.stats(totalWords = 3).score)
        assertEquals(6, round.turn)
    }

    @Test
    fun correctFirstPassEndsWithoutReview() {
        val round = SpellingRound(passWords = listOf(7)).answer(1, correct = true).advance()
        assertNull(round.currentWord)
        assertEquals(0, round.pass)
        assertEquals(3, round.stats(totalWords = 1).score)
        assertEquals(5, round.stats(totalWords = 1).stars)
    }

    @Test
    fun duplicateAnswerAndAdvanceAreIgnored() {
        val unanswered = SpellingRound(passWords = listOf(5))
        assertEquals(unanswered, unanswered.advance())
        val answered = unanswered.answer(0, correct = false)
        assertEquals(answered, answered.answer(1, correct = true))
        val review = answered.advance()
        assertEquals(review, review.advance())
        assertEquals(listOf(5), review.passWords)
        assertEquals(-1, review.stats(totalWords = 1).score)
    }

    @Test
    fun feedbackAndSavedProgressUseTheSameScoring() {
        val initial = SpellingRound(passWords = listOf(4, 9)).answer(1, correct = false)
        assertEquals(RoundStats(correctAnswers = 0, errors = 1), initial.stats(totalWords = 2))
        assertEquals(-1, initial.stats(totalWords = 2).score)

        val onReview = initial.advance().answer(0, correct = true).advance()
        assertEquals(RoundStats(correctAnswers = 1, errors = 1), onReview.stats(totalWords = 2))
        assertEquals(2, onReview.stats(totalWords = 2).score)

        val corrected = onReview.answer(3, correct = true)
        assertEquals(RoundStats(correctAnswers = 2, errors = 1), corrected.stats(totalWords = 2))
        assertEquals(corrected.stats(totalWords = 2), corrected.advance().stats(totalWords = 2))
    }

    @Test
    fun starsUseAllAttemptsIncludingRepeatedMistakes() {
        assertEquals(5, RoundStats(5, 0).stars)
        assertEquals(4, RoundStats(5, 1).stars)
        assertEquals(14, RoundStats(5, 1).score)
        assertEquals(3, RoundStats(5, 2).stars)
        assertEquals(2, RoundStats(5, 5).stars)
        assertEquals(1, RoundStats(1, 4).stars)
        assertEquals(-1, RoundStats(1, 4).score)
    }
}
