package com.example.interbank.feature.accounts.domain;

import com.example.interbank.feature.accounts.data.AccountsRepository;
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
public final class GetAccountsUseCase_Factory implements Factory<GetAccountsUseCase> {
  private final Provider<AccountsRepository> accountsRepositoryProvider;

  public GetAccountsUseCase_Factory(Provider<AccountsRepository> accountsRepositoryProvider) {
    this.accountsRepositoryProvider = accountsRepositoryProvider;
  }

  @Override
  public GetAccountsUseCase get() {
    return newInstance(accountsRepositoryProvider.get());
  }

  public static GetAccountsUseCase_Factory create(
      Provider<AccountsRepository> accountsRepositoryProvider) {
    return new GetAccountsUseCase_Factory(accountsRepositoryProvider);
  }

  public static GetAccountsUseCase newInstance(AccountsRepository accountsRepository) {
    return new GetAccountsUseCase(accountsRepository);
  }
}
