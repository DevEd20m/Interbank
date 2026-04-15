package com.example.interbank.feature.accounts.presentation;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class AccountsReducer_Factory implements Factory<AccountsReducer> {
  @Override
  public AccountsReducer get() {
    return newInstance();
  }

  public static AccountsReducer_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static AccountsReducer newInstance() {
    return new AccountsReducer();
  }

  private static final class InstanceHolder {
    static final AccountsReducer_Factory INSTANCE = new AccountsReducer_Factory();
  }
}
