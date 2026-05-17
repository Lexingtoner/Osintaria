package com.osintaria.di

import android.content.Context
import com.osintaria.ml.FaceDetectorHelper
import com.osintaria.ml.FaceEmbeddingHelper
import com.osintaria.ml.EmbeddingMatcher
import com.osintaria.ml.LlmInferenceHelper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFaceDetectorHelper(): FaceDetectorHelper = FaceDetectorHelper()

    @Provides
    @Singleton
    fun provideFaceEmbeddingHelper(
        @ApplicationContext context: Context
    ): FaceEmbeddingHelper = FaceEmbeddingHelper(context)

    @Provides
    @Singleton
    fun provideLlmInferenceHelper(
        @ApplicationContext context: Context
    ): LlmInferenceHelper = LlmInferenceHelper(context)
}

