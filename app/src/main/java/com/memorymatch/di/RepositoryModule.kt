package com.memorymatch.di

import com.memorymatch.data.repository.ChallengeRepositoryImpl
import com.memorymatch.data.repository.GameRepositoryImpl
import com.memorymatch.data.repository.PreferencesRepositoryImpl
import com.memorymatch.data.repository.ProgressionRepositoryImpl
import com.memorymatch.domain.repository.ChallengeRepository
import com.memorymatch.domain.repository.GameRepository
import com.memorymatch.domain.repository.PreferencesRepository
import com.memorymatch.domain.repository.ProgressionRepository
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
