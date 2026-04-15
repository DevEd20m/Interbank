package com.example.interbank.feature.auth.data.di

import com.example.interbank.feature.auth.data.AuthDataSource
import com.example.interbank.feature.auth.data.FakeAuthDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthDataModule {

    @Binds
    @Singleton
    abstract fun bindAuthDataSource(
        fakeAuthDataSource: FakeAuthDataSource
    ): AuthDataSource
}
