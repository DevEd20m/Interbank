package com.example.interbank.feature.accountdetail.presentation;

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
public final class AccountDetailReducer_Factory implements Factory<AccountDetailReducer> {
  @Override
  public AccountDetailReducer get() {
    return newInstance();
  }

  public static AccountDetailReducer_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static AccountDetailReducer newInstance() {
    return new AccountDetailReducer();
  }

  private static final class InstanceHolder {
    static final AccountDetailReducer_Factory INSTANCE = new AccountDetailReducer_Factory();
  }
}
