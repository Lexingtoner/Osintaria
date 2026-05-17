package com.osintaria.data.db

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.osintaria.data.model.FaceEmbeddingEntity
import com.osintaria.data.model.ScanEventEntity
import com.osintaria.data.model.SubjectEntity
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [SubjectEntity::class, FaceEmbeddingEntity::class, ScanEventEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun embeddingDao(): EmbeddingDao
    abstract fun scanEventDao(): ScanEventDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context, passphrase: ByteArray): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "osintaria.db"
                ).apply {
                    openHelperFactory(SupportFactory(passphrase))
                    fallbackToDestructiveMigration()
                }.build().also { instance = it }
            }
        }

        @VisibleForTesting
        fun clearInstance() {
            instance = null
        }
    }
}
