package com.osintaria.di

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.osintaria.data.db.AppDatabase
import com.osintaria.data.db.EmbeddingDao
import com.osintaria.data.db.ScanEventDao
import com.osintaria.data.db.SubjectDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.security.KeyStore
import javax.inject.Singleton
import javax.crypto.KeyGenerator
import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DbPassphrase

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    @DbPassphrase
    fun provideDbPassphrase(@ApplicationContext context: Context): ByteArray {
        return getOrCreateDatabaseKey(context)
    }

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        @DbPassphrase passphrase: ByteArray
    ): AppDatabase {
        return AppDatabase.getInstance(context, passphrase)
    }

    @Provides
    @Singleton
    fun provideSubjectDao(db: AppDatabase): SubjectDao = db.subjectDao()

    @Provides
    @Singleton
    fun provideEmbeddingDao(db: AppDatabase): EmbeddingDao = db.embeddingDao()

    @Provides
    @Singleton
    fun provideScanEventDao(db: AppDatabase): ScanEventDao = db.scanEventDao()

    private fun getOrCreateDatabaseKey(context: Context): ByteArray {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val keyAlias = "osintaria_db_key"

        if (!keyStore.containsAlias(keyAlias)) {
            val spec = KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).apply {
                setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                setKeySize(256)
            }.build()

            KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
                .apply { init(spec) }.generateKey()
        }

        val key = keyStore.getKey(keyAlias, null) as? javax.crypto.SecretKey
        return key?.encoded ?: ByteArray(32) { 0 }
    }
}
