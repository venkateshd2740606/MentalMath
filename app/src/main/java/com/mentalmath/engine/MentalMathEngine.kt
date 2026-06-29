package com.mentalmath.engine

import com.mentalmath.domain.model.MentalMathGame
import com.mentalmath.domain.model.MentalMathLevel
import com.mentalmath.domain.model.GameStatus
import com.mentalmath.domain.model.MathStepMode

object MentalMathEngine {

    fun createInitialGame(level: MentalMathLevel): MentalMathGame {
        val size = level.questions.size
        return MentalMathGame(
            level = level,
            practiceAnswers = List(size) { null },
            challengeAnswers = List(size) { null },
            eliminatedPracticeOptions = List(size) { emptySet() },
            eliminatedChallengeOptions = List(size) { emptySet() }
        )
    }

    fun validateLevel(level: MentalMathLevel): Boolean {
        if (level.questions.isEmpty()) return false
        return level.questions.all { q ->
            q.options.size == MentalMathLevel.OPTIONS_PER_QUESTION &&
                q.correctIndex in 0 until MentalMathLevel.OPTIONS_PER_QUESTION
        }
    }

    fun currentStep(game: MentalMathGame): MathStepMode? = game.currentStep

    fun currentQuestion(game: MentalMathGame) = game.currentQuestion

    // --- VISUAL ---

    fun canNextVisual(game: MentalMathGame): Boolean =
        !game.isCompleted &&
            game.currentStep == MathStepMode.VISUAL &&
            game.visualQuestionIndex < game.level.questions.lastIndex

    fun canAdvanceFromVisual(game: MentalMathGame): Boolean =
        !game.isCompleted &&
            game.currentStep == MathStepMode.VISUAL &&
            game.visualQuestionIndex >= game.level.questions.lastIndex

    fun nextVisualQuestion(game: MentalMathGame): MentalMathGame {
        if (!canNextVisual(game)) return game
        val newViewed = game.viewedVisualQuestions + game.visualQuestionIndex
        return game.copy(
            visualQuestionIndex = game.visualQuestionIndex + 1,
            viewedVisualQuestions = newViewed,
            moves = game.moves + 1,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    fun nextStep(game: MentalMathGame): MentalMathGame {
        if (game.isCompleted || game.awaitingAdvance) return game
        val step = game.currentStep ?: return game
        if (step == MathStepMode.VISUAL && !canAdvanceFromVisual(game)) return game

        val now = System.currentTimeMillis()
        val nextIndex = game.currentStepIndex + 1
        if (nextIndex >= game.level.steps.size) {
            return game.copy(
                status = GameStatus.COMPLETED,
                completedAt = now,
                lastPlayedAt = now,
                moves = game.moves + 1
            )
        }
        return game.copy(
            currentStepIndex = nextIndex,
            currentQuestionIndex = 0,
            visualQuestionIndex = 0,
            awaitingAdvance = false,
            lastAnswerCorrect = null,
            moves = game.moves + 1,
            lastPlayedAt = now
        )
    }

    // --- PRACTICE / CHALLENGE ---

    private fun answerMode(step: MathStepMode?): MathStepMode? =
        if (step == MathStepMode.PRACTICE || step == MathStepMode.CHALLENGE) step else null

    fun canAnswer(game: MentalMathGame): Boolean {
        val mode = answerMode(game.currentStep) ?: return false
        if (game.isCompleted || game.awaitingAdvance) return false
        val answers = answersForMode(game, mode)
        return game.currentQuestionIndex < game.level.questions.size &&
            answers.getOrNull(game.currentQuestionIndex) == null
    }

    fun submitAnswer(game: MentalMathGame, optionIndex: Int): MentalMathGame {
        if (!canAnswer(game)) return game
        val mode = answerMode(game.currentStep) ?: return game
        if (optionIndex !in 0 until MentalMathLevel.OPTIONS_PER_QUESTION) return game

        val qIndex = game.currentQuestionIndex
        val eliminated = eliminatedForMode(game, mode)[qIndex]
        if (optionIndex in eliminated) return game

        val question = game.level.questions[qIndex]
        val correct = optionIndex == question.correctIndex
        val newScore = game.score + if (correct) 1 else 0
        val newStreak = if (correct) game.streak + 1 else 0
        val newBestStreak = maxOf(game.bestStreak, newStreak)
        val now = System.currentTimeMillis()

        val newAnswers = answersForMode(game, mode).toMutableList()
        newAnswers[qIndex] = optionIndex
        val allAnswered = newAnswers.all { it != null }
        val isLastQuestion = qIndex >= game.level.questions.lastIndex

        val updated = when (mode) {
            MathStepMode.PRACTICE -> game.copy(practiceAnswers = newAnswers)
            MathStepMode.CHALLENGE -> game.copy(challengeAnswers = newAnswers)
            else -> return game
        }

        return updated.copy(
            score = newScore,
            streak = newStreak,
            bestStreak = newBestStreak,
            moves = updated.moves + 1,
            awaitingAdvance = true,
            lastAnswerCorrect = correct,
            lastPlayedAt = now,
            status = if (mode == MathStepMode.CHALLENGE && allAnswered && isLastQuestion) {
                GameStatus.COMPLETED
            } else {
                updated.status
            },
            completedAt = if (mode == MathStepMode.CHALLENGE && allAnswered && isLastQuestion) now else updated.completedAt
        )
    }

    fun advanceAfterAnswer(game: MentalMathGame): MentalMathGame {
        if (!game.awaitingAdvance) return game
        val mode = answerMode(game.currentStep) ?: return game
        if (game.lastAnswerCorrect == false) {
            return game.copy(
                awaitingAdvance = false,
                lastAnswerCorrect = null,
                lastPlayedAt = System.currentTimeMillis()
            )
        }
        val nextIndex = game.currentQuestionIndex + 1
        val allDone = nextIndex >= game.level.questions.size
        val now = System.currentTimeMillis()
        return if (allDone && mode == MathStepMode.PRACTICE) {
            nextStep(game.copy(awaitingAdvance = false, lastAnswerCorrect = null))
        } else if (allDone && mode == MathStepMode.CHALLENGE) {
            game.copy(
                awaitingAdvance = false,
                lastAnswerCorrect = null,
                status = GameStatus.COMPLETED,
                completedAt = now,
                lastPlayedAt = now
            )
        } else {
            game.copy(
                currentQuestionIndex = nextIndex,
                awaitingAdvance = false,
                lastAnswerCorrect = null,
                lastPlayedAt = now
            )
        }
    }

    fun isWon(game: MentalMathGame): Boolean = game.isCompleted

    fun optimalScore(game: MentalMathGame): Int = game.level.questions.size * 2

    fun canApplyHint(game: MentalMathGame): Boolean {
        val mode = answerMode(game.currentStep) ?: return false
        if (!canAnswer(game)) return false
        val qIndex = game.currentQuestionIndex
        val question = game.level.questions.getOrNull(qIndex) ?: return false
        val eliminated = eliminatedForMode(game, mode)[qIndex]
        val wrong = (0 until MentalMathLevel.OPTIONS_PER_QUESTION)
            .filter { it != question.correctIndex && it !in eliminated }
        return wrong.isNotEmpty()
    }

    fun applyHint(game: MentalMathGame): MentalMathGame {
        if (!canApplyHint(game)) return game
        val mode = answerMode(game.currentStep) ?: return game
        val qIndex = game.currentQuestionIndex
        val question = game.level.questions[qIndex]
        val eliminated = eliminatedForMode(game, mode)[qIndex]
        val wrongToEliminate = (0 until MentalMathLevel.OPTIONS_PER_QUESTION)
            .first { it != question.correctIndex && it !in eliminated }
        val newEliminated = eliminatedForMode(game, mode).toMutableList()
        newEliminated[qIndex] = eliminated + wrongToEliminate
        return when (mode) {
            MathStepMode.PRACTICE -> game.copy(
                eliminatedPracticeOptions = newEliminated,
                hintsUsed = game.hintsUsed + 1,
                lastPlayedAt = System.currentTimeMillis()
            )
            MathStepMode.CHALLENGE -> game.copy(
                eliminatedChallengeOptions = newEliminated,
                hintsUsed = game.hintsUsed + 1,
                lastPlayedAt = System.currentTimeMillis()
            )
            else -> game
        }
    }

    private fun answersForMode(game: MentalMathGame, mode: MathStepMode): List<Int?> = when (mode) {
        MathStepMode.PRACTICE -> game.practiceAnswers
        MathStepMode.CHALLENGE -> game.challengeAnswers
        else -> emptyList()
    }

    private fun eliminatedForMode(game: MentalMathGame, mode: MathStepMode): List<Set<Int>> = when (mode) {
        MathStepMode.PRACTICE -> game.eliminatedPracticeOptions
        MathStepMode.CHALLENGE -> game.eliminatedChallengeOptions
        else -> emptyList()
    }

    fun formatP2PMove(action: String, payload: String = ""): String =
        if (payload.isEmpty()) action else "$action:$payload"

    fun parseP2PMove(payload: String): Pair<String, String>? {
        val parts = payload.split(":", limit = 2)
        return when (parts.size) {
            1 -> parts[0] to ""
            2 -> parts[0] to parts[1]
            else -> null
        }
    }

    fun applyRemoteMove(game: MentalMathGame, payload: String): MentalMathGame {
        val (action, data) = parseP2PMove(payload) ?: return game
        return when (action) {
            "visual" -> nextVisualQuestion(game)
            "next" -> nextStep(game)
            "answer" -> {
                val index = data.toIntOrNull() ?: return game
                submitAnswer(game, index)
            }
            else -> game
        }
    }

    fun botAnswer(game: MentalMathGame, accuracy: Float = 0.75f): Int? {
        if (!canAnswer(game)) return null
        val mode = answerMode(game.currentStep) ?: return null
        val qIndex = game.currentQuestionIndex
        val question = game.level.questions[qIndex]
        val eliminated = eliminatedForMode(game, mode)[qIndex]
        val available = (0 until MentalMathLevel.OPTIONS_PER_QUESTION).filter { it !in eliminated }
        if (available.isEmpty()) return null
        return if (kotlin.random.Random.nextFloat() < accuracy) {
            question.correctIndex
        } else {
            available.filter { it != question.correctIndex }.randomOrNull() ?: question.correctIndex
        }
    }
}
