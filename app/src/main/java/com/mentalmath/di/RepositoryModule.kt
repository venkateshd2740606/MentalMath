package com.mentalmath.di

import com.mentalmath.data.repository.ChallengeRepositoryImpl
import com.mentalmath.data.repository.GameRepositoryImpl
import com.mentalmath.data.repository.PreferencesRepositoryImpl
import com.mentalmath.data.repository.ProgressionRepositoryImpl
import com.mentalmath.domain.repository.ChallengeRepository
import com.mentalmath.domain.repository.GameRepository
import com.mentalmath.domain.repository.PreferencesRepository
import com.mentalmath.domain.repository.ProgressionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository
    @Binds @Singleton abstract fun bindChallengeRepository(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds @Singleton abstract fun bindProgressionRepository(impl: ProgressionRepositoryImpl): ProgressionRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
