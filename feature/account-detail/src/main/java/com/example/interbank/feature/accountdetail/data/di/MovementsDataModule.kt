package com.example.interbank.feature.accountdetail.data.di

import com.example.interbank.feature.accountdetail.data.FakeMovementsDataSource
import com.example.interbank.feature.accountdetail.data.MovementsDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MovementsDataModule {

    @Binds
    @Singleton
    abstract fun bindMovementsDataSource(
        fakeMovementsDataSource: FakeMovementsDataSource
    ): MovementsDataSource
}
