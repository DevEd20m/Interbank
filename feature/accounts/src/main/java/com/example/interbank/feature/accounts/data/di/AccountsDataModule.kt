package com.example.interbank.feature.accounts.data.di

import com.example.interbank.feature.accounts.data.AccountsDataSource
import com.example.interbank.feature.accounts.data.FakeAccountsDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AccountsDataModule {

    @Binds
    @Singleton
    abstract fun bindAccountsDataSource(
        fakeAccountsDataSource: FakeAccountsDataSource
    ): AccountsDataSource
}
