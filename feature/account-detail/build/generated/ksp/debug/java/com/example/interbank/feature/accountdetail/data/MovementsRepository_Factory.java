package com.example.interbank.feature.accountdetail.data;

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
public final class MovementsRepository_Factory implements Factory<MovementsRepository> {
  private final Provider<MovementsDataSource> dataSourceProvider;

  public MovementsRepository_Factory(Provider<MovementsDataSource> dataSourceProvider) {
    this.dataSourceProvider = dataSourceProvider;
  }

  @Override
  public MovementsRepository get() {
    return newInstance(dataSourceProvider.get());
  }

  public static MovementsRepository_Factory create(
      Provider<MovementsDataSource> dataSourceProvider) {
    return new MovementsRepository_Factory(dataSourceProvider);
  }

  public static MovementsRepository newInstance(MovementsDataSource dataSource) {
    return new MovementsRepository(dataSource);
  }
}
