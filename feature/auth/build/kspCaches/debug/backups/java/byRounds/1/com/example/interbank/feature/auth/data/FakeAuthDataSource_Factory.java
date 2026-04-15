package com.example.interbank.feature.auth.data;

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
public final class FakeAuthDataSource_Factory implements Factory<FakeAuthDataSource> {
  @Override
  public FakeAuthDataSource get() {
    return newInstance();
  }

  public static FakeAuthDataSource_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static FakeAuthDataSource newInstance() {
    return new FakeAuthDataSource();
  }

  private static final class InstanceHolder {
    static final FakeAuthDataSource_Factory INSTANCE = new FakeAuthDataSource_Factory();
  }
}
