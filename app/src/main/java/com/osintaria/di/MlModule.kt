package com.osintaria.di

import com.osintaria.data.db.EmbeddingDao
import com.osintaria.ar.FaceAnchorTracker
import com.osintaria.ml.EmbeddingMatcher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * ML/AR layer dependency injection configuration.
 * Provides singletons for face tracking, embedding matching, and AR operations.
 */
@Module
@InstallIn(SingletonComponent::class)
object MlModule {

    @Provides
    @Singleton
    fun provideEmbeddingMatcher(
        embeddingDao: EmbeddingDao
    ): EmbeddingMatcher = EmbeddingMatcher(embeddingDao)

    @Provides
    @Singleton
    fun provideFaceAnchorTracker(): FaceAnchorTracker = FaceAnchorTracker()
}

