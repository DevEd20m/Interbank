package com.example.interbank.feature.accounts.data;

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
public final class FakeAccountsDataSource_Factory implements Factory<FakeAccountsDataSource> {
  @Override
  public FakeAccountsDataSource get() {
    return newInstance();
  }

  public static FakeAccountsDataSource_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static FakeAccountsDataSource newInstance() {
    return new FakeAccountsDataSource();
  }

  private static final class InstanceHolder {
    static final FakeAccountsDataSource_Factory INSTANCE = new FakeAccountsDataSource_Factory();
  }
}
