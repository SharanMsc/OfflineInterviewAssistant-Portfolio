package com.nixelapps.offlineinterviewassistant.data.repository

import com.nixelapps.offlineinterviewassistant.data.local.db.AppDatabase
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockAttemptEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockSessionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.TopicAttemptEntity
import com.nixelapps.offlineinterviewassistant.domain.repository.PracticeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PracticeRepositoryImpl(database: AppDatabase) : PracticeRepository {

    private val historyDao = database.historyDao()

    override suspend fun saveTopicAttempt(questionId: Long, result: String): Long = withContext(Dispatchers.IO) {
        val attempt = TopicAttemptEntity(questionId = questionId, selfReviewResult = result)
        historyDao.insertTopicAttempt(attempt)
    }

    override suspend fun saveMockAttempt(
        sessionId: Long,
        questionId: Long,
        userResponseText: String?,
        result: String
    ): Long = withContext(Dispatchers.IO) {
        val attempt = MockAttemptEntity(
            sessionId = sessionId,
            questionId = questionId,
            userResponseText = userResponseText,
            selfReviewResult = result
        )
        historyDao.insertMockAttempt(attempt)
    }

    override suspend fun createMockSession(
        totalQuestions: Int,
        correctCount: Int,
        needsReviewCount: Int
    ): Long = withContext(Dispatchers.IO) {
        val session = MockSessionEntity(
            totalQuestions = totalQuestions,
            correctCount = correctCount,
            needsReviewCount = needsReviewCount
        )
        historyDao.insertMockSession(session)
    }

    override suspend fun saveMockSession(
        totalQuestions: Int,
        correctCount: Int,
        needsReviewCount: Int,
        attempts: List<MockAttemptEntity>
    ): Long = withContext(Dispatchers.IO) {
        val session = MockSessionEntity(
            totalQuestions = totalQuestions,
            correctCount = correctCount,
            needsReviewCount = needsReviewCount
        )
        val sessionId = historyDao.insertMockSession(session)
        val updatedAttempts = attempts.map { it.copy(sessionId = sessionId) }
        historyDao.insertMockAttempts(updatedAttempts)
        sessionId
    }

    override fun getTopicPracticeHistory(): Flow<List<TopicAttemptEntity>> = historyDao.getTopicPracticeHistory()

    override fun getMockSessionsHistory(): Flow<List<MockSessionEntity>> = historyDao.getMockSessionsHistory()

    override fun getQuestionsReviewedCount(): Flow<Int> = historyDao.getQuestionsReviewedCount()

    override fun getCorrectCount(): Flow<Int> = historyDao.getCorrectCount()

    override fun getNeedsReviewCount(): Flow<Int> = historyDao.getNeedsReviewCount()
}
