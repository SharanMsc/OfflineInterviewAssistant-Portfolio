package com.nixelapps.offlineinterviewassistant.domain.repository

import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockAttemptEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockSessionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.TopicAttemptEntity
import kotlinx.coroutines.flow.Flow

interface PracticeRepository {
    suspend fun saveTopicAttempt(questionId: Long, result: String): Long
    suspend fun saveMockAttempt(sessionId: Long, questionId: Long, userResponseText: String?, result: String): Long
    suspend fun createMockSession(totalQuestions: Int, correctCount: Int, needsReviewCount: Int): Long
    suspend fun saveMockSession(totalQuestions: Int, correctCount: Int, needsReviewCount: Int, attempts: List<MockAttemptEntity>): Long
    fun getTopicPracticeHistory(): Flow<List<TopicAttemptEntity>>
    fun getMockSessionsHistory(): Flow<List<MockSessionEntity>>
    fun getQuestionsReviewedCount(): Flow<Int>
    fun getCorrectCount(): Flow<Int>
    fun getNeedsReviewCount(): Flow<Int>
}
