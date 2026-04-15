package com.example.interbank.feature.accounts.data;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class AccountsRepository_Factory implements Factory<AccountsRepository> {
  private final Provider<AccountsDataSource> dataSourceProvider;

  public AccountsRepository_Factory(Provider<AccountsDataSource> dataSourceProvider) {
    this.dataSourceProvider = dataSourceProvider;
  }

  @Override
  public AccountsRepository get() {
    return newInstance(dataSourceProvider.get());
  }

  public static AccountsRepository_Factory create(Provider<AccountsDataSource> dataSourceProvider) {
    return new AccountsRepository_Factory(dataSourceProvider);
  }

  public static AccountsRepository newInstance(AccountsDataSource dataSource) {
    return new AccountsRepository(dataSource);
  }
}
