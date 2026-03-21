package com.example.jesusquoteapp1.di

import com.example.jesusquoteapp1.data.repository.VerseRepositoryImpl
import com.example.jesusquoteapp1.domain.repository.VerseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindVerseRepository(
        impl: VerseRepositoryImpl
    ): VerseRepository
}