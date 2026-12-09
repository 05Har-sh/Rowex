package com.example.rowex.di

import com.example.rowex.data.repository.BodyMetricRepositoryImpl
import com.example.rowex.data.repository.ExerciseRepositoryImpl
import com.example.rowex.data.repository.UserPreferencesRepositoryImpl
import com.example.rowex.data.repository.WorkoutPlanRepositoryImpl
import com.example.rowex.data.repository.WorkoutSessionRepositoryImpl
import com.example.rowex.domain.repository.BodyMetricRepository
import com.example.rowex.domain.repository.ExerciseRepository
import com.example.rowex.domain.repository.UserPreferencesRepository
import com.example.rowex.domain.repository.WorkoutPlanRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindExerciseRepository(
        impl: ExerciseRepositoryImpl
    ): ExerciseRepository

    @Binds
    @Singleton
    abstract fun bindWorkoutPlanRepository(
        impl: WorkoutPlanRepositoryImpl
    ): WorkoutPlanRepository

    @Binds
    @Singleton
    abstract fun bindWorkoutSessionRepository(
        impl: WorkoutSessionRepositoryImpl
    ): WorkoutSessionRepository

    @Binds
    @Singleton
    abstract fun bindBodyMetricRepository(
        impl: BodyMetricRepositoryImpl
    ): BodyMetricRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository
}
