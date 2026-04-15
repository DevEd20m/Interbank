package com.example.interbank.core.common.session.di

import com.example.interbank.core.common.session.Clock
import com.example.interbank.core.common.session.SystemClock
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SessionModule {

    @Provides
    @Singleton
    fun provideClock(): Clock = SystemClock()
}
