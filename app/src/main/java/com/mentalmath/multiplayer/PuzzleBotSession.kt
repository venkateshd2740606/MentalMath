package com.mentalmath.multiplayer

import com.mentalmath.domain.model.MentalMathGame
import com.mentalmath.domain.model.Difficulty
import com.mentalmath.domain.model.MathStepMode
import com.mentalmath.domain.model.MultiplayerMode
import com.mentalmath.domain.model.MultiplayerSession
import com.mentalmath.engine.MentalMathEngine
import com.mentalmath.engine.MentalMathGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: MentalMathGame? = null
    private var botGame: MentalMathGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = MentalMathGenerator.generate(seed, 1, difficulty)
        val game = MentalMathEngine.createInitialGame(level)
        playerGame = game
        botGame = game
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerName,
            remotePlayerName = botName,
            activePlayerName = playerName,
            isActive = true,
            seed = seed,
            difficulty = difficulty
        )
    }

    fun getPlayerGame(): MentalMathGame? = playerGame

    fun applyPlayerAction(game: MentalMathGame, action: (MentalMathGame) -> MentalMathGame): MentalMathGame? {
        val current = playerGame ?: return null
        if (current != game) return null
        val updated = action(current)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyBotMove(): MentalMathGame? {
        var game = botGame ?: return null
        game = when (game.currentStep) {
            MathStepMode.VISUAL -> {
                if (MentalMathEngine.canNextVisual(game)) {
                    MentalMathEngine.nextVisualQuestion(game)
                } else {
                    MentalMathEngine.nextStep(game)
                }
            }
            MathStepMode.PRACTICE, MathStepMode.CHALLENGE -> {
                val answer = MentalMathEngine.botAnswer(game) ?: return game
                val answered = MentalMathEngine.submitAnswer(game, answer)
                MentalMathEngine.advanceAfterAnswer(answered)
            }
            null -> game
        }
        playerGame = game
        botGame = game
        val session = _session.value
        if (session != null && game.isCompleted) {
            _session.value = session.copy(
                remoteScore = session.remoteScore + 1,
                activePlayerName = playerName
            )
        }
        return game
    }

    fun onPlayerWon() {
        val session = _session.value ?: return
        _session.value = session.copy(localScore = session.localScore + 1, activePlayerName = playerName)
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(remoteScore = session.remoteScore + 1, activePlayerName = playerName)
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = MentalMathGenerator.generate(newSeed, session.localScore + session.remoteScore + 1, session.difficulty)
        val game = MentalMathEngine.createInitialGame(level)
        playerGame = game
        botGame = game
    }

    fun end() {
        _session.value = null
        playerGame = null
        botGame = null
    }
}
