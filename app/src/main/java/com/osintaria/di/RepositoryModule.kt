package com.osintaria.di

import com.osintaria.data.db.EmbeddingDao
import com.osintaria.data.db.SubjectDao
import com.osintaria.data.db.ScanEventDao
import com.osintaria.data.repository.FaceEmbeddingRepository
import com.osintaria.data.repository.SubjectRepository
import com.osintaria.data.repository.ScanEventRepository
import com.osintaria.ml.EmbeddingMatcher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Repository layer dependency injection configuration.
 * Provides repository singletons for data access patterns.
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideSubjectRepository(
        subjectDao: SubjectDao
    ): SubjectRepository = SubjectRepository(subjectDao)

    @Provides
    @Singleton
    fun provideFaceEmbeddingRepository(
        embeddingDao: EmbeddingDao,
        embeddingMatcher: EmbeddingMatcher
    ): FaceEmbeddingRepository = FaceEmbeddingRepository(embeddingDao, embeddingMatcher)

    @Provides
    @Singleton
    fun provideScanEventRepository(
        scanEventDao: ScanEventDao
    ): ScanEventRepository = ScanEventRepository(scanEventDao)
}

