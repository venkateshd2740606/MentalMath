package com.mentalmath.di

import android.content.Context
import androidx.room.Room
import com.mentalmath.data.local.database.MentalMathDatabase
import com.mentalmath.data.local.database.dao.AchievementDao
import com.mentalmath.data.local.database.dao.ChallengeDao
import com.mentalmath.data.local.database.dao.EconomyDao
import com.mentalmath.data.local.database.dao.GameDao
import com.mentalmath.data.local.database.dao.ProfileDao
import com.mentalmath.data.local.database.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MentalMathDatabase =
        Room.databaseBuilder(context, MentalMathDatabase::class.java, "mentalmath.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: MentalMathDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: MentalMathDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: MentalMathDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: MentalMathDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: MentalMathDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: MentalMathDatabase): ProfileDao = db.profileDao()
}
