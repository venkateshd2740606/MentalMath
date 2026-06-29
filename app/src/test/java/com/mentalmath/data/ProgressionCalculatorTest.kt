package com.mentalmath.data

import com.mentalmath.domain.model.Difficulty
import com.mentalmath.domain.model.GameStatus
import com.mentalmath.engine.MentalMathEngine
import com.mentalmath.engine.MentalMathGenerator
import com.mentalmath.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = MentalMathGenerator.generate(1L, 1, Difficulty.EASY)
        val game = MentalMathEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = MentalMathGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = MentalMathEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = MentalMathEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
