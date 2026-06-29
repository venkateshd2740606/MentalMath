package com.mentalmath.data.mapper

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mentalmath.data.local.database.entity.AchievementEntity
import com.mentalmath.data.local.database.entity.ChallengeEntity
import com.mentalmath.data.local.database.entity.EconomyEntity
import com.mentalmath.data.local.database.entity.GameEntity
import com.mentalmath.data.local.database.entity.ProfileEntity
import com.mentalmath.data.local.database.entity.StatsEntity
import com.mentalmath.domain.model.Achievement
import com.mentalmath.domain.model.ChallengeRecord
import com.mentalmath.domain.model.ChallengeType
import com.mentalmath.domain.model.MentalMathGame
import com.mentalmath.domain.model.MentalMathLevel
import com.mentalmath.domain.model.Difficulty
import com.mentalmath.domain.model.EconomyState
import com.mentalmath.domain.model.GameStatus
import com.mentalmath.domain.model.MathQuestion
import com.mentalmath.domain.model.MathStepMode
import com.mentalmath.domain.model.MathTopic
import com.mentalmath.domain.model.PuzzleArchetype
import com.mentalmath.domain.model.PuzzleProfile
import com.mentalmath.domain.model.PuzzleProfileMetrics
import com.mentalmath.domain.model.SkillCategory
import com.mentalmath.domain.model.UserStats

object DataMappers {
    private val gson = Gson()
    private val stepModeListType = object : TypeToken<List<MathStepMode>>() {}.type
    private val questionListType = object : TypeToken<List<MathQuestion>>() {}.type
    private val intNullableListType = object : TypeToken<List<Int?>>() {}.type
    private val intSetListType = object : TypeToken<List<Set<Int>>>() {}.type

    fun toEntity(game: MentalMathGame): GameEntity {
        val gameState = GameStateJson(
            currentStepIndex = game.currentStepIndex,
            visualQuestionIndex = game.visualQuestionIndex,
            currentQuestionIndex = game.currentQuestionIndex,
            practiceAnswers = game.practiceAnswers,
            challengeAnswers = game.challengeAnswers,
            eliminatedPracticeOptions = game.eliminatedPracticeOptions.map { it.toList() },
            eliminatedChallengeOptions = game.eliminatedChallengeOptions.map { it.toList() },
            viewedVisualQuestions = game.viewedVisualQuestions.toList(),
            score = game.score,
            streak = game.streak,
            bestStreak = game.bestStreak,
            awaitingAdvance = game.awaitingAdvance,
            lastAnswerCorrect = game.lastAnswerCorrect
        )
        return GameEntity(
            id = game.id,
            seed = game.level.seed,
            levelNumber = game.level.levelNumber,
            difficulty = game.level.difficulty.name,
            status = game.status.name,
            tubeStateJson = gson.toJson(gameState),
            selectedTubeId = game.currentStepIndex,
            moves = game.moves,
            hintsUsed = game.hintsUsed,
            elapsedSeconds = game.elapsedSeconds,
            createdAt = game.createdAt,
            lastPlayedAt = game.lastPlayedAt,
            completedAt = game.completedAt,
            isTutorial = game.level.isTutorial,
            isEndless = game.level.isEndless,
            challengeType = game.level.challengeType?.name,
            challengeKey = game.level.challengeKey,
            levelJson = gson.toJson(toLevelJson(game.level)),
            coinsEarned = game.coinsEarned,
            xpEarned = game.xpEarned
        )
    }

    fun fromEntity(entity: GameEntity): MentalMathGame {
        val levelJson = gson.fromJson(entity.levelJson, LevelJson::class.java)
        val gameState = runCatching {
            gson.fromJson(entity.tubeStateJson, GameStateJson::class.java)
        }.getOrNull()
        val level = fromLevelJson(entity, levelJson)

        return if (gameState != null) {
            MentalMathGame(
                id = entity.id,
                level = level,
                status = GameStatus.valueOf(entity.status),
                currentStepIndex = gameState.currentStepIndex,
                visualQuestionIndex = gameState.visualQuestionIndex,
                currentQuestionIndex = gameState.currentQuestionIndex,
                practiceAnswers = gameState.practiceAnswers,
                challengeAnswers = gameState.challengeAnswers,
                eliminatedPracticeOptions = gameState.eliminatedPracticeOptions.map { it.toSet() },
                eliminatedChallengeOptions = gameState.eliminatedChallengeOptions.map { it.toSet() },
                viewedVisualQuestions = gameState.viewedVisualQuestions.toSet(),
                score = gameState.score,
                streak = gameState.streak,
                bestStreak = gameState.bestStreak,
                awaitingAdvance = gameState.awaitingAdvance,
                lastAnswerCorrect = gameState.lastAnswerCorrect,
                hintsUsed = entity.hintsUsed,
                moves = entity.moves,
                elapsedSeconds = entity.elapsedSeconds,
                createdAt = entity.createdAt,
                lastPlayedAt = entity.lastPlayedAt,
                completedAt = entity.completedAt,
                coinsEarned = entity.coinsEarned,
                xpEarned = entity.xpEarned
            )
        } else {
            MentalMathGame(
                id = entity.id,
                level = level,
                status = GameStatus.valueOf(entity.status),
                currentStepIndex = entity.selectedTubeId.coerceAtLeast(0),
                hintsUsed = entity.hintsUsed,
                moves = entity.moves,
                elapsedSeconds = entity.elapsedSeconds,
                createdAt = entity.createdAt,
                lastPlayedAt = entity.lastPlayedAt,
                completedAt = entity.completedAt,
                coinsEarned = entity.coinsEarned,
                xpEarned = entity.xpEarned
            )
        }
    }

    private fun toLevelJson(level: MentalMathLevel): LevelJson = LevelJson(
        topic = level.topic,
        questions = level.questions,
        steps = level.steps,
        timedChallenge = level.timedChallenge,
        isReview = level.isReview
    )

    private fun fromLevelJson(entity: GameEntity, levelJson: LevelJson?): MentalMathLevel {
        if (levelJson == null) {
            return com.mentalmath.engine.MentalMathGenerator.generate(
                entity.seed,
                entity.levelNumber,
                Difficulty.valueOf(entity.difficulty)
            )
        }
        return MentalMathLevel(
            id = entity.id,
            seed = entity.seed,
            levelNumber = entity.levelNumber,
            difficulty = Difficulty.valueOf(entity.difficulty),
            topic = levelJson.topic,
            questions = levelJson.questions,
            steps = levelJson.steps,
            timedChallenge = levelJson.timedChallenge,
            isTutorial = entity.isTutorial,
            isEndless = entity.isEndless,
            isReview = levelJson.isReview,
            challengeType = entity.challengeType?.let { ChallengeType.valueOf(it) },
            challengeKey = entity.challengeKey
        )
    }

    fun toStatsEntity(stats: UserStats): StatsEntity = StatsEntity(
        gamesPlayed = stats.gamesPlayed,
        gamesWon = stats.gamesWon,
        gamesAbandoned = stats.gamesAbandoned,
        totalPlayTimeSeconds = stats.totalPlayTimeSeconds,
        fastestTimeBeginner = stats.fastestTimeBeginner,
        fastestTimeEasy = stats.fastestTimeEasy,
        fastestTimeMedium = stats.fastestTimeMedium,
        fastestTimeHard = stats.fastestTimeHard,
        fastestTimeExpert = stats.fastestTimeExpert,
        fastestTimeMaster = stats.fastestTimeMaster,
        currentStreak = stats.currentStreak,
        longestStreak = stats.longestStreak,
        lastPlayedDate = stats.lastPlayedDate,
        xpPoints = stats.xpPoints,
        level = stats.level,
        hintsUsedTotal = stats.hintsUsedTotal,
        perfectGames = stats.perfectGames,
        poursTotal = stats.poursTotal,
        endlessHighScore = stats.endlessHighScore
    )

    fun fromStatsEntity(entity: StatsEntity?): UserStats {
        if (entity == null) return UserStats()
        return UserStats(
            gamesPlayed = entity.gamesPlayed,
            gamesWon = entity.gamesWon,
            gamesAbandoned = entity.gamesAbandoned,
            totalPlayTimeSeconds = entity.totalPlayTimeSeconds,
            fastestTimeBeginner = entity.fastestTimeBeginner,
            fastestTimeEasy = entity.fastestTimeEasy,
            fastestTimeMedium = entity.fastestTimeMedium,
            fastestTimeHard = entity.fastestTimeHard,
            fastestTimeExpert = entity.fastestTimeExpert,
            fastestTimeMaster = entity.fastestTimeMaster,
            currentStreak = entity.currentStreak,
            longestStreak = entity.longestStreak,
            lastPlayedDate = entity.lastPlayedDate,
            xpPoints = entity.xpPoints,
            level = entity.level,
            hintsUsedTotal = entity.hintsUsedTotal,
            perfectGames = entity.perfectGames,
            poursTotal = entity.poursTotal,
            endlessHighScore = entity.endlessHighScore
        )
    }

    fun toChallengeEntity(record: ChallengeRecord): ChallengeEntity = ChallengeEntity(
        key = record.key,
        type = record.type.name,
        seed = record.seed,
        difficulty = record.difficulty.name,
        isCompleted = record.isCompleted,
        completionTime = record.completionTime,
        moves = record.moves,
        rewardCoins = record.rewardCoins,
        rewardXp = record.rewardXp,
        streakDay = record.streakDay
    )

    fun fromChallengeEntity(entity: ChallengeEntity): ChallengeRecord = ChallengeRecord(
        key = entity.key,
        type = ChallengeType.valueOf(entity.type),
        seed = entity.seed,
        difficulty = Difficulty.valueOf(entity.difficulty),
        isCompleted = entity.isCompleted,
        completionTime = entity.completionTime,
        moves = entity.moves,
        rewardCoins = entity.rewardCoins,
        rewardXp = entity.rewardXp,
        streakDay = entity.streakDay
    )

    fun toEconomyEntity(state: EconomyState): EconomyEntity = EconomyEntity(
        coins = state.coins,
        totalCoinsEarned = state.totalCoinsEarned,
        totalCoinsSpent = state.totalCoinsSpent,
        unlockedThemes = gson.toJson(state.unlockedThemeIds.toList())
    )

    fun fromEconomyEntity(entity: EconomyEntity?): EconomyState {
        if (entity == null) return EconomyState()
        val type = object : TypeToken<List<String>>() {}.type
        val unlocked: List<String> = gson.fromJson(entity.unlockedThemes, type) ?: emptyList()
        return EconomyState(
            coins = entity.coins,
            totalCoinsEarned = entity.totalCoinsEarned,
            totalCoinsSpent = entity.totalCoinsSpent,
            unlockedThemeIds = unlocked.toSet()
        )
    }

    fun mergeAchievement(def: Achievement, entity: AchievementEntity?): Achievement =
        def.copy(
            isUnlocked = entity?.isUnlocked ?: false,
            unlockedAt = entity?.unlockedAt,
            progress = entity?.progress ?: 0
        )

    fun toProfileEntity(profile: PuzzleProfile): ProfileEntity = ProfileEntity(
        gamesAnalyzed = profile.metrics.gamesAnalyzed,
        totalSolveTimeSeconds = profile.metrics.totalSolveTimeSeconds,
        totalMoves = profile.metrics.totalMoves,
        totalOptimalMoves = profile.metrics.totalOptimalMoves,
        totalHintsUsed = profile.metrics.totalHintsUsed,
        fastCompletions = profile.metrics.fastCompletions,
        slowCompletions = profile.metrics.slowCompletions,
        perfectCompletions = profile.metrics.perfectCompletions,
        complexChainWins = profile.metrics.complexChainWins,
        inefficientWins = profile.metrics.inefficientWins,
        hintHeavyWins = profile.metrics.hintHeavyWins,
        archetype = profile.archetype.name,
        strength = profile.strength.name,
        weakness = profile.weakness.name,
        adaptiveColorModifier = profile.adaptiveColorModifier
    )

    fun fromProfileEntity(entity: ProfileEntity?): PuzzleProfile {
        if (entity == null) return PuzzleProfile()
        val metrics = PuzzleProfileMetrics(
            gamesAnalyzed = entity.gamesAnalyzed,
            totalSolveTimeSeconds = entity.totalSolveTimeSeconds,
            totalMoves = entity.totalMoves,
            totalOptimalMoves = entity.totalOptimalMoves,
            totalHintsUsed = entity.totalHintsUsed,
            fastCompletions = entity.fastCompletions,
            slowCompletions = entity.slowCompletions,
            perfectCompletions = entity.perfectCompletions,
            complexChainWins = entity.complexChainWins,
            inefficientWins = entity.inefficientWins,
            hintHeavyWins = entity.hintHeavyWins
        )
        return PuzzleProfile(
            metrics = metrics,
            archetype = runCatching { PuzzleArchetype.valueOf(entity.archetype) }
                .getOrDefault(PuzzleArchetype.EXPLORER),
            strength = runCatching { SkillCategory.valueOf(entity.strength) }
                .getOrDefault(SkillCategory.PATTERN_RECOGNITION),
            weakness = runCatching { SkillCategory.valueOf(entity.weakness) }
                .getOrDefault(SkillCategory.TIME_PRESSURE),
            adaptiveColorModifier = entity.adaptiveColorModifier
        )
    }

    data class LevelJson(
        val topic: MathTopic,
        val questions: List<MathQuestion>,
        val steps: List<MathStepMode>,
        val timedChallenge: Boolean = false,
        val isReview: Boolean = false
    )

    data class GameStateJson(
        val currentStepIndex: Int = 0,
        val visualQuestionIndex: Int = 0,
        val currentQuestionIndex: Int = 0,
        val practiceAnswers: List<Int?> = emptyList(),
        val challengeAnswers: List<Int?> = emptyList(),
        val eliminatedPracticeOptions: List<List<Int>> = emptyList(),
        val eliminatedChallengeOptions: List<List<Int>> = emptyList(),
        val viewedVisualQuestions: List<Int> = emptyList(),
        val score: Int = 0,
        val streak: Int = 0,
        val bestStreak: Int = 0,
        val awaitingAdvance: Boolean = false,
        val lastAnswerCorrect: Boolean? = null
    )
}
