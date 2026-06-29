package com.mentalmath.engine

import com.mentalmath.domain.model.Difficulty
import com.mentalmath.domain.model.MentalMathLevel
import com.mentalmath.domain.model.MathStepMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MentalMathEngineTest {

    @Test
    fun tutorialLevel_isValid() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertTrue(MentalMathEngine.validateLevel(level))
    }

    @Test
    fun nextVisualQuestion_advancesThroughVisuals() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = MentalMathEngine.createInitialGame(level)
        assertEquals(0, game.visualQuestionIndex)
        game = MentalMathEngine.nextVisualQuestion(game)
        assertEquals(1, game.visualQuestionIndex)
    }

    @Test
    fun nextStep_advancesFromVisualToPractice() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = MentalMathEngine.createInitialGame(level)
        repeat(level.questions.size - 1) { game = MentalMathEngine.nextVisualQuestion(game) }
        game = MentalMathEngine.nextStep(game)
        assertEquals(MathStepMode.PRACTICE, game.currentStep)
    }

    @Test
    fun submitAnswer_correctAdvancesQuestion() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = MentalMathEngine.createInitialGame(level)
        repeat(level.questions.size - 1) { game = MentalMathEngine.nextVisualQuestion(game) }
        game = MentalMathEngine.nextStep(game)
        val q = level.questions[0]
        game = MentalMathEngine.submitAnswer(game, q.correctIndex)
        assertTrue(game.lastAnswerCorrect == true)
        game = MentalMathEngine.advanceAfterAnswer(game)
        assertEquals(1, game.currentQuestionIndex)
    }

    @Test
    fun mathLessonBank_hasAtLeast20Lessons() {
        assertTrue(MentalMathBank.all.size >= 20)
    }

    @Test
    fun generatedLevel_isValid() {
        val level = MentalMathGenerator.generate(12345L, 1, Difficulty.EASY)
        assertTrue(MentalMathEngine.validateLevel(level))
    }

    @Test
    fun campaign_has24Levels() {
        assertEquals(24, MentalMathLevel.CAMPAIGN_LEVELS)
    }

    @Test
    fun applyHint_eliminatesWrongOption() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = MentalMathEngine.createInitialGame(level)
        repeat(level.questions.size - 1) { game = MentalMathEngine.nextVisualQuestion(game) }
        game = MentalMathEngine.nextStep(game)
        assertTrue(MentalMathEngine.canApplyHint(game))
        val hinted = MentalMathEngine.applyHint(game)
        assertTrue(hinted.eliminatedPracticeOptions[0].isNotEmpty())
        assertFalse(hinted.eliminatedPracticeOptions[0].contains(level.questions[0].correctIndex))
    }
}
