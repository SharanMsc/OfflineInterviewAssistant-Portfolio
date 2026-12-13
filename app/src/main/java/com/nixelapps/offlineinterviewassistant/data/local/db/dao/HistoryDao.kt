package com.nixelapps.offlineinterviewassistant.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockAttemptEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockSessionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.TopicAttemptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopicAttempt(attempt: TopicAttemptEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockSession(session: MockSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockAttempt(attempt: MockAttemptEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockAttempts(attempts: List<MockAttemptEntity>)

    @Query("SELECT * FROM topic_practice_log ORDER BY attempted_at DESC")
    fun getTopicPracticeHistory(): Flow<List<TopicAttemptEntity>>

    @Query("SELECT * FROM mock_sessions ORDER BY created_at DESC")
    fun getMockSessionsHistory(): Flow<List<MockSessionEntity>>

    // DEC-013: Questions Reviewed Metric Calculation
    // Total individual question attempts = COUNT(topic_practice_log) + COUNT(mock_interview_log)
    // mock_sessions summary rows are explicitly excluded to prevent double-counting
    @Query("SELECT (SELECT COUNT(*) FROM topic_practice_log) + (SELECT COUNT(*) FROM mock_interview_log)")
    fun getQuestionsReviewedCount(): Flow<Int>

    @Query("""
        SELECT 
            (SELECT COUNT(*) FROM topic_practice_log WHERE self_review_result = 'CORRECT') + 
            (SELECT COUNT(*) FROM mock_interview_log WHERE self_review_result = 'CORRECT')
    """)
    fun getCorrectCount(): Flow<Int>

    @Query("""
        SELECT 
            (SELECT COUNT(*) FROM topic_practice_log WHERE self_review_result = 'NEEDS_REVIEW') + 
            (SELECT COUNT(*) FROM mock_interview_log WHERE self_review_result = 'NEEDS_REVIEW')
    """)
    fun getNeedsReviewCount(): Flow<Int>
}
