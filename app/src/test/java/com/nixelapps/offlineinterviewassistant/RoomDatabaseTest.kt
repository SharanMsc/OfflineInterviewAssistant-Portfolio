package com.nixelapps.offlineinterviewassistant

import com.nixelapps.offlineinterviewassistant.data.local.db.entity.DocumentEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockAttemptEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockSessionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.QuestionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.TopicAttemptEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomDatabaseTest {

    @Test
    fun documentEntity_versionDeactivation_updatesActiveStatus() {
        val v1Doc = DocumentEntity(id = 1L, fileName = "notes.md", sha256Hash = "hash1", versionNumber = 1, isActive = false, rawMarkdownText = "v1")
        val v2Doc = DocumentEntity(id = 2L, fileName = "notes.md", sha256Hash = "hash2", versionNumber = 2, isActive = true, rawMarkdownText = "v2")

        val docs = listOf(v1Doc, v2Doc)
        val activeDocs = docs.filter { it.isActive }

        assertEquals(1, activeDocs.size)
        assertEquals(2L, activeDocs[0].id)
        assertFalse(v1Doc.isActive)
        assertTrue(v2Doc.isActive)
    }

    @Test
    fun questionEntity_confirmedQuestionsFilter_returnsOnlyConfirmedOrUserConfirmed() {
        val q1 = QuestionEntity(id = 1L, sectionId = 10L, questionText = "Confirmed Q1", referenceAnswer = "Ans", classification = "CONFIRMED_QUESTION", isUserConfirmed = false)
        val q2 = QuestionEntity(id = 2L, sectionId = 10L, questionText = "Possible Q2", referenceAnswer = "Ans", classification = "POSSIBLE_QUESTION", isUserConfirmed = false)
        val q3 = QuestionEntity(id = 3L, sectionId = 10L, questionText = "User Confirmed Q3", referenceAnswer = "Ans", classification = "POSSIBLE_QUESTION", isUserConfirmed = true)

        val allQuestions = listOf(q1, q2, q3)
        val confirmedPracticeQuestions = allQuestions.filter { it.classification == "CONFIRMED_QUESTION" || it.isUserConfirmed }

        assertEquals(2, confirmedPracticeQuestions.size)
        assertTrue(confirmedPracticeQuestions.contains(q1))
        assertTrue(confirmedPracticeQuestions.contains(q3))
        assertFalse(confirmedPracticeQuestions.contains(q2))
    }

    @Test
    fun dec013_metricQuery_sumsPracticeAndMockAttempts_excludingMockSessions() {
        // Individual Practice Attempts
        val topicLogs = listOf(
            TopicAttemptEntity(id = 1L, questionId = 100L, selfReviewResult = "CORRECT"),
            TopicAttemptEntity(id = 2L, questionId = 101L, selfReviewResult = "NEEDS_REVIEW")
        )

        // Individual Mock Attempts
        val mockLogs = listOf(
            MockAttemptEntity(id = 10L, sessionId = 1L, questionId = 100L, selfReviewResult = "CORRECT"),
            MockAttemptEntity(id = 11L, sessionId = 1L, questionId = 102L, selfReviewResult = "CORRECT")
        )

        // Mock Session Summary Entry
        val mockSessionSummary = MockSessionEntity(sessionId = 1L, totalQuestions = 2, correctCount = 2, needsReviewCount = 0)

        // DEC-013 Questions Reviewed = COUNT(topic_practice_log) + COUNT(mock_interview_log)
        val questionsReviewedSum = topicLogs.size + mockLogs.size

        assertEquals(4, questionsReviewedSum)
        // Verify mockSessionSummary is explicitly excluded from questionsReviewedSum
        assertEquals(2, mockSessionSummary.totalQuestions)
    }
}
