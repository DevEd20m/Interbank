package com.example.interbank.feature.accounts.presentation;

import com.example.interbank.core.common.session.SessionManager;
import com.example.interbank.feature.accounts.domain.GetAccountsUseCase;
import com.example.interbank.feature.accounts.domain.RefreshAccountsUseCase;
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
public final class AccountsViewModel_Factory implements Factory<AccountsViewModel> {
  private final Provider<GetAccountsUseCase> getAccountsUseCaseProvider;

  private final Provider<RefreshAccountsUseCase> refreshAccountsUseCaseProvider;

  private final Provider<SessionManager> sessionManagerProvider;

  private final Provider<AccountsReducer> reducerProvider;

  public AccountsViewModel_Factory(Provider<GetAccountsUseCase> getAccountsUseCaseProvider,
      Provider<RefreshAccountsUseCase> refreshAccountsUseCaseProvider,
      Provider<SessionManager> sessionManagerProvider, Provider<AccountsReducer> reducerProvider) {
    this.getAccountsUseCaseProvider = getAccountsUseCaseProvider;
    this.refreshAccountsUseCaseProvider = refreshAccountsUseCaseProvider;
    this.sessionManagerProvider = sessionManagerProvider;
    this.reducerProvider = reducerProvider;
  }

  @Override
  public AccountsViewModel get() {
    return newInstance(getAccountsUseCaseProvider.get(), refreshAccountsUseCaseProvider.get(), sessionManagerProvider.get(), reducerProvider.get());
  }

  public static AccountsViewModel_Factory create(
      Provider<GetAccountsUseCase> getAccountsUseCaseProvider,
      Provider<RefreshAccountsUseCase> refreshAccountsUseCaseProvider,
      Provider<SessionManager> sessionManagerProvider, Provider<AccountsReducer> reducerProvider) {
    return new AccountsViewModel_Factory(getAccountsUseCaseProvider, refreshAccountsUseCaseProvider, sessionManagerProvider, reducerProvider);
  }

  public static AccountsViewModel newInstance(GetAccountsUseCase getAccountsUseCase,
      RefreshAccountsUseCase refreshAccountsUseCase, SessionManager sessionManager,
      AccountsReducer reducer) {
    return new AccountsViewModel(getAccountsUseCase, refreshAccountsUseCase, sessionManager, reducer);
  }
}
