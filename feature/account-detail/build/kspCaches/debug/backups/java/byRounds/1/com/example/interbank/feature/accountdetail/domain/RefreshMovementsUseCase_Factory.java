package com.example.interbank.feature.accountdetail.domain;

import com.example.interbank.feature.accountdetail.data.MovementsRepository;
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
public final class RefreshMovementsUseCase_Factory implements Factory<RefreshMovementsUseCase> {
  private final Provider<MovementsRepository> movementsRepositoryProvider;

  public RefreshMovementsUseCase_Factory(
      Provider<MovementsRepository> movementsRepositoryProvider) {
    this.movementsRepositoryProvider = movementsRepositoryProvider;
  }

  @Override
  public RefreshMovementsUseCase get() {
    return newInstance(movementsRepositoryProvider.get());
  }

  public static RefreshMovementsUseCase_Factory create(
      Provider<MovementsRepository> movementsRepositoryProvider) {
    return new RefreshMovementsUseCase_Factory(movementsRepositoryProvider);
  }

  public static RefreshMovementsUseCase newInstance(MovementsRepository movementsRepository) {
    return new RefreshMovementsUseCase(movementsRepository);
  }
}
