package com.example.interbank.feature.auth.presentation;

import com.example.interbank.core.common.session.SessionManager;
import com.example.interbank.feature.auth.domain.LoginUseCase;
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
public final class LoginViewModel_Factory implements Factory<LoginViewModel> {
  private final Provider<LoginUseCase> loginUseCaseProvider;

  private final Provider<SessionManager> sessionManagerProvider;

  private final Provider<LoginReducer> reducerProvider;

  public LoginViewModel_Factory(Provider<LoginUseCase> loginUseCaseProvider,
      Provider<SessionManager> sessionManagerProvider, Provider<LoginReducer> reducerProvider) {
    this.loginUseCaseProvider = loginUseCaseProvider;
    this.sessionManagerProvider = sessionManagerProvider;
    this.reducerProvider = reducerProvider;
  }

  @Override
  public LoginViewModel get() {
    return newInstance(loginUseCaseProvider.get(), sessionManagerProvider.get(), reducerProvider.get());
  }

  public static LoginViewModel_Factory create(Provider<LoginUseCase> loginUseCaseProvider,
      Provider<SessionManager> sessionManagerProvider, Provider<LoginReducer> reducerProvider) {
    return new LoginViewModel_Factory(loginUseCaseProvider, sessionManagerProvider, reducerProvider);
  }

  public static LoginViewModel newInstance(LoginUseCase loginUseCase, SessionManager sessionManager,
      LoginReducer reducer) {
    return new LoginViewModel(loginUseCase, sessionManager, reducer);
  }
}
