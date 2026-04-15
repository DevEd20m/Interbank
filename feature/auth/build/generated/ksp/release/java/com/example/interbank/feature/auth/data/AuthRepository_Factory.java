package com.example.interbank.feature.auth.data;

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
public final class AuthRepository_Factory implements Factory<AuthRepository> {
  private final Provider<AuthDataSource> dataSourceProvider;

  public AuthRepository_Factory(Provider<AuthDataSource> dataSourceProvider) {
    this.dataSourceProvider = dataSourceProvider;
  }

  @Override
  public AuthRepository get() {
    return newInstance(dataSourceProvider.get());
  }

  public static AuthRepository_Factory create(Provider<AuthDataSource> dataSourceProvider) {
    return new AuthRepository_Factory(dataSourceProvider);
  }

  public static AuthRepository newInstance(AuthDataSource dataSource) {
    return new AuthRepository(dataSource);
  }
}
