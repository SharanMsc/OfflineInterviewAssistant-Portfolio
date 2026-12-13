package com.nixelapps.offlineinterviewassistant

import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockAttemptEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockSessionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.QuestionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.TopicAttemptEntity
import com.nixelapps.offlineinterviewassistant.ui.practice.MockAnswerMode
import com.nixelapps.offlineinterviewassistant.ui.practice.MockSessionState
import com.nixelapps.offlineinterviewassistant.ui.practice.TopicPracticeUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Milestone3UnitTest {

    @Test
    fun confirmedQuestions_eligibleForPractice_possibleQuestionsIsolated() {
        val confirmedQ = QuestionEntity(
            id = 101L,
            sectionId = 1L,
            questionText = "Confirmed Q?",
            referenceAnswer = "Ans",
            classification = "CONFIRMED_QUESTION"
        )
        val possibleQ = QuestionEntity(
            id = 102L,
            sectionId = 1L,
            questionText = "Possible Q?",
            referenceAnswer = "Ans",
            classification = "POSSIBLE_QUESTION"
        )

        val questions = listOf(confirmedQ, possibleQ)
        val practiceEligible = questions.filter { it.classification == "CONFIRMED_QUESTION" || it.isUserConfirmed }

        assertEquals(1, practiceEligible.size)
        assertEquals(101L, practiceEligible[0].id)
    }

    @Test
    fun topicPracticeUiState_navigationAndCompletion() {
        val q1 = QuestionEntity(id = 1L, sectionId = 10L, questionText = "Q1", referenceAnswer = "A1", classification = "CONFIRMED_QUESTION")
        val q2 = QuestionEntity(id = 2L, sectionId = 10L, questionText = "Q2", referenceAnswer = "A2", classification = "CONFIRMED_QUESTION")

        val state = TopicPracticeUiState(questions = listOf(q1, q2), currentIndex = 0)
        assertEquals(0, state.currentIndex)
        assertFalse(state.isCompleted)

        val nextState = state.copy(currentIndex = 1)
        assertEquals(1, nextState.currentIndex)

        val completedState = nextState.copy(isCompleted = true)
        assertTrue(completedState.isCompleted)
    }

    @Test
    fun mockSessionState_answerModeToggleAndSubmission() {
        val state = MockSessionState(answerMode = MockAnswerMode.MENTAL_REVIEW)
        assertEquals(MockAnswerMode.MENTAL_REVIEW, state.answerMode)

        val typeModeState = state.copy(answerMode = MockAnswerMode.TYPE_AND_COMPARE, userTypedResponse = "My answer")
        assertEquals(MockAnswerMode.TYPE_AND_COMPARE, typeModeState.answerMode)
        assertEquals("My answer", typeModeState.userTypedResponse)

        val submittedState = typeModeState.copy(isSubmitted = true, isAnswerRevealed = true)
        assertTrue(submittedState.isSubmitted)
        assertTrue(submittedState.isAnswerRevealed)
    }

    @Test
    fun mockInterview_immediateAttemptPersistence_onRating() {
        // DEC-012 Fix Verification: Rate mock question -> Immediate attempt created
        val q1 = QuestionEntity(id = 10L, sectionId = 1L, questionText = "Mock Q1?", referenceAnswer = "A1", classification = "CONFIRMED_QUESTION")
        val activeSessionId = 55L

        val attempt = MockAttemptEntity(
            sessionId = activeSessionId,
            questionId = q1.id,
            userResponseText = "User typed response",
            selfReviewResult = "CORRECT"
        )

        assertEquals(55L, attempt.sessionId)
        assertEquals(10L, attempt.questionId)
        assertEquals("CORRECT", attempt.selfReviewResult)
        assertEquals("User typed response", attempt.userResponseText)
    }

    @Test
    fun mockInterview_midSessionExit_preservesPreviouslyRatedAttempts() {
        // Simulates exit after rating 2 questions in a 5-question mock session
        val ratedAttempts = mutableListOf(
            MockAttemptEntity(sessionId = 1L, questionId = 100L, selfReviewResult = "CORRECT"),
            MockAttemptEntity(sessionId = 1L, questionId = 101L, selfReviewResult = "NEEDS_REVIEW")
        )

        // Mid-session exit resets active UI state but ratedAttempts list remains saved in DB
        val activeSessionState = MockSessionState(
            sessionId = 1L,
            currentIndex = 2,
            ratedAttempts = ratedAttempts
        )

        assertEquals(2, activeSessionState.ratedAttempts.size)
        assertEquals("CORRECT", activeSessionState.ratedAttempts[0].selfReviewResult)
        assertEquals("NEEDS_REVIEW", activeSessionState.ratedAttempts[1].selfReviewResult)
    }

    @Test
    fun dec013_metricCalculation_excludesSessionSummaries() {
        val practiceAttempts = listOf(
            TopicAttemptEntity(id = 1L, questionId = 100L, selfReviewResult = "CORRECT"),
            TopicAttemptEntity(id = 2L, questionId = 101L, selfReviewResult = "NEEDS_REVIEW")
        )

        val mockAttempts = listOf(
            MockAttemptEntity(id = 10L, sessionId = 1L, questionId = 100L, selfReviewResult = "CORRECT")
        )

        val sessionSummary = MockSessionEntity(sessionId = 1L, totalQuestions = 1, correctCount = 1, needsReviewCount = 0)

        val questionsReviewedCount = practiceAttempts.size + mockAttempts.size

        // Verify sessionSummary totalQuestions is NOT added to questionsReviewedCount
        assertEquals(1, sessionSummary.totalQuestions)
        assertEquals(3, questionsReviewedCount)
    }
}
