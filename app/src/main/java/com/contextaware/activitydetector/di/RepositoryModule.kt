package com.contextaware.activitydetector.di

import com.contextaware.activitydetector.data.repository.ActivityRepositoryImpl
import com.contextaware.activitydetector.domain.repository.ActivityRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds the concrete [ActivityRepositoryImpl] to the domain interface [ActivityRepository].
 *
 * Using @Binds instead of @Provides avoids unnecessary object creation
 * when Hilt already knows how to construct the implementation.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindActivityRepository(
        impl: ActivityRepositoryImpl
    ): ActivityRepository
}
