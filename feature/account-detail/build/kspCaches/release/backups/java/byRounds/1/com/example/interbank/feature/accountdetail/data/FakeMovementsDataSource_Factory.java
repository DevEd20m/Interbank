package com.example.interbank.feature.accountdetail.data;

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
public final class FakeMovementsDataSource_Factory implements Factory<FakeMovementsDataSource> {
  @Override
  public FakeMovementsDataSource get() {
    return newInstance();
  }

  public static FakeMovementsDataSource_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static FakeMovementsDataSource newInstance() {
    return new FakeMovementsDataSource();
  }

  private static final class InstanceHolder {
    static final FakeMovementsDataSource_Factory INSTANCE = new FakeMovementsDataSource_Factory();
  }
}
