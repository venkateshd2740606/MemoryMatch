package com.memorymatch.di

import android.content.Context
import androidx.room.Room
import com.memorymatch.data.local.database.MemoryMatchDatabase
import com.memorymatch.data.local.database.dao.AchievementDao
import com.memorymatch.data.local.database.dao.ChallengeDao
import com.memorymatch.data.local.database.dao.EconomyDao
import com.memorymatch.data.local.database.dao.GameDao
import com.memorymatch.data.local.database.dao.ProfileDao
import com.memorymatch.data.local.database.dao.StatsDao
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
    fun provideDatabase(@ApplicationContext context: Context): MemoryMatchDatabase =
        Room.databaseBuilder(context, MemoryMatchDatabase::class.java, "memorymatch.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: MemoryMatchDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: MemoryMatchDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: MemoryMatchDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: MemoryMatchDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: MemoryMatchDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: MemoryMatchDatabase): ProfileDao = db.profileDao()
}
