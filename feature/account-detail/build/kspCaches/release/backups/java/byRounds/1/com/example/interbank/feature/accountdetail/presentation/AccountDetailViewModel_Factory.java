package com.example.interbank.feature.accountdetail.presentation;

import androidx.lifecycle.SavedStateHandle;
import com.example.interbank.core.common.session.SessionManager;
import com.example.interbank.feature.accountdetail.domain.GetMovementsUseCase;
import com.example.interbank.feature.accountdetail.domain.RefreshMovementsUseCase;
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
public final class AccountDetailViewModel_Factory implements Factory<AccountDetailViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<GetMovementsUseCase> getMovementsUseCaseProvider;

  private final Provider<RefreshMovementsUseCase> refreshMovementsUseCaseProvider;

  private final Provider<SessionManager> sessionManagerProvider;

  private final Provider<AccountDetailReducer> reducerProvider;

  public AccountDetailViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<GetMovementsUseCase> getMovementsUseCaseProvider,
      Provider<RefreshMovementsUseCase> refreshMovementsUseCaseProvider,
      Provider<SessionManager> sessionManagerProvider,
      Provider<AccountDetailReducer> reducerProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.getMovementsUseCaseProvider = getMovementsUseCaseProvider;
    this.refreshMovementsUseCaseProvider = refreshMovementsUseCaseProvider;
    this.sessionManagerProvider = sessionManagerProvider;
    this.reducerProvider = reducerProvider;
  }

  @Override
  public AccountDetailViewModel get() {
    return newInstance(savedStateHandleProvider.get(), getMovementsUseCaseProvider.get(), refreshMovementsUseCaseProvider.get(), sessionManagerProvider.get(), reducerProvider.get());
  }

  public static AccountDetailViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<GetMovementsUseCase> getMovementsUseCaseProvider,
      Provider<RefreshMovementsUseCase> refreshMovementsUseCaseProvider,
      Provider<SessionManager> sessionManagerProvider,
      Provider<AccountDetailReducer> reducerProvider) {
    return new AccountDetailViewModel_Factory(savedStateHandleProvider, getMovementsUseCaseProvider, refreshMovementsUseCaseProvider, sessionManagerProvider, reducerProvider);
  }

  public static AccountDetailViewModel newInstance(SavedStateHandle savedStateHandle,
      GetMovementsUseCase getMovementsUseCase, RefreshMovementsUseCase refreshMovementsUseCase,
      SessionManager sessionManager, AccountDetailReducer reducer) {
    return new AccountDetailViewModel(savedStateHandle, getMovementsUseCase, refreshMovementsUseCase, sessionManager, reducer);
  }
}
