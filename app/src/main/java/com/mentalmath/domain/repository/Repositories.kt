package com.mentalmath.domain.repository

import com.mentalmath.domain.model.Achievement
import com.mentalmath.domain.model.ChallengeRecord
import com.mentalmath.domain.model.ChallengeType
import com.mentalmath.domain.model.MentalMathGame
import com.mentalmath.domain.model.MentalMathLevel
import com.mentalmath.domain.model.Difficulty
import com.mentalmath.domain.model.EconomyState
import com.mentalmath.domain.model.PuzzleProfile
import com.mentalmath.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): MentalMathGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): MentalMathGame
    suspend fun createTutorialGame(tutorialIndex: Int): MentalMathGame?
    suspend fun createEndlessGame(wave: Int): MentalMathGame
    suspend fun saveGame(game: MentalMathGame): Long
    suspend fun getGame(gameId: Long): MentalMathGame?
    suspend fun getInProgressGame(): MentalMathGame?
    fun observeInProgressGame(): Flow<MentalMathGame?>
    suspend fun completeGame(game: MentalMathGame): MentalMathGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): MentalMathLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): MentalMathGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: MentalMathGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: MentalMathGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.mentalmath.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.mentalmath.domain.model.UserPreferences) -> com.mentalmath.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
