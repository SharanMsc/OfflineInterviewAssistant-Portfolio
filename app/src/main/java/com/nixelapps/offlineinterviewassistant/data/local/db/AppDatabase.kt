package com.nixelapps.offlineinterviewassistant.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.nixelapps.offlineinterviewassistant.data.local.db.dao.DocumentDao
import com.nixelapps.offlineinterviewassistant.data.local.db.dao.HistoryDao
import com.nixelapps.offlineinterviewassistant.data.local.db.dao.QuestionDao
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.DocumentEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockAttemptEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockSessionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.QuestionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.SectionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.TopicAttemptEntity

@Database(
    entities = [
        DocumentEntity::class,
        SectionEntity::class,
        QuestionEntity::class,
        TopicAttemptEntity::class,
        MockSessionEntity::class,
        MockAttemptEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun documentDao(): DocumentDao
    abstract fun questionDao(): QuestionDao
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "offline_interview_assistant.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
