package com.mentalmath.engine

import com.mentalmath.domain.model.Difficulty

object TutorialLevels {

    val all = (0 until 5).map { index ->
        MentalMathGenerator.buildLevel(
            seed = index + 1L,
            levelNumber = index + 1,
            difficulty = Difficulty.BEGINNER,
            lessonIndex = index,
            isTutorial = true
        )
    }

    fun getTutorialLevel(index: Int) = all.getOrNull(index)
}
