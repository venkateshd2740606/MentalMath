package com.mentalmath.engine

import com.mentalmath.domain.model.MentalMathLevel
import com.mentalmath.domain.model.Difficulty
import com.mentalmath.domain.model.GenerationProfile
import com.mentalmath.domain.model.MathTopic

object MentalMathGenerator {

    fun generate(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        generationProfile: GenerationProfile = GenerationProfile()
    ): MentalMathLevel {
        val lessonIndex = resolveLessonIndex(levelNumber, generationProfile)
        return buildLevel(seed, levelNumber, difficulty, lessonIndex, isEndless = difficulty == Difficulty.ENDLESS)
    }

    fun generateForChallenge(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty
    ): MentalMathLevel = generate(seed, levelNumber, difficulty)

    fun seedFromLevelNumber(levelNumber: Int, difficulty: Difficulty): Long {
        val difficultyOffset = difficulty.ordinal * 100_000L
        return levelNumber.toLong() * 9973L + difficultyOffset + 42L
    }

    fun formatShareText(seed: Long, levelNumber: Int, difficulty: Difficulty): String =
        "Mental Math Level\nSeed: $seed\nLevel: $levelNumber\nDifficulty: ${difficulty.name}"

    fun buildLevel(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        lessonIndex: Int,
        isTutorial: Boolean = false,
        isEndless: Boolean = false,
        isReview: Boolean = false,
        timedChallenge: Boolean = false
    ): MentalMathLevel {
        val template = MentalMathBank.byIndex(lessonIndex)
        return MentalMathLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            topic = MathTopic.WORD_PROBLEM,
            questions = template.questions,
            timedChallenge = timedChallenge,
            isTutorial = isTutorial,
            isEndless = isEndless,
            isReview = isReview
        )
    }

    private fun resolveLessonIndex(levelNumber: Int, profile: GenerationProfile): Int {
        val base = (levelNumber - 1).coerceAtLeast(0) % MentalMathBank.all.size
        return (base + profile.lessonOffsetModifier).coerceIn(0, MentalMathBank.all.lastIndex)
    }
}
