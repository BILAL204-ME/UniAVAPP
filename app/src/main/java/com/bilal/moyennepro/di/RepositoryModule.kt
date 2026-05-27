package com.bilal.moyennepro.di

import com.bilal.moyennepro.data.repository.GradesRepositoryImpl
import com.bilal.moyennepro.domain.repository.GradesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindGradesRepository(impl: GradesRepositoryImpl): GradesRepository
}

