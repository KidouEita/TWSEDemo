package com.example.twsedemo.di

import com.example.twsedemo.data.repository.SettingsRepository
import com.example.twsedemo.data.repository.SettingsRepositoryImpl
import com.example.twsedemo.data.repository.StocksRepository
import com.example.twsedemo.data.repository.StocksRepositoryImpl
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
    abstract fun bindStocksRepository(impl: StocksRepositoryImpl): StocksRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
