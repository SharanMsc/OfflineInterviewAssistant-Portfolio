package com.nixelapps.offlineinterviewassistant.ui.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockAttemptEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.QuestionEntity
import com.nixelapps.offlineinterviewassistant.domain.repository.PracticeRepository
import com.nixelapps.offlineinterviewassistant.domain.repository.StudyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TopicPracticeUiState(
    val questions: List<QuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val isAnswerRevealed: Boolean = false,
    val currentRating: String? = null,
    val isCompleted: Boolean = false,
    val sessionReviewedCount: Int = 0,
    val isLoading: Boolean = false
)

enum class MockAnswerMode {
    TYPE_AND_COMPARE,
    MENTAL_REVIEW
}

data class MockSessionState(
    val sessionId: Long = 0L,
    val questions: List<QuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val answerMode: MockAnswerMode = MockAnswerMode.MENTAL_REVIEW,
    val userTypedResponse: String = "",
    val isSubmitted: Boolean = false,
    val isAnswerRevealed: Boolean = false,
    val ratedAttempts: MutableList<MockAttemptEntity> = mutableListOf(),
    val isSessionComplete: Boolean = false,
    val showExitConfirmationDialog: Boolean = false
)

class PracticeViewModel(
    private val studyRepository: StudyRepository,
    private val practiceRepository: PracticeRepository
) : ViewModel() {

    // Topic Practice State
    private val _topicPracticeState = MutableStateFlow(TopicPracticeUiState())
    val topicPracticeState: StateFlow<TopicPracticeUiState> = _topicPracticeState.asStateFlow()

    // Mock Session State
    private val _mockSessionState = MutableStateFlow(MockSessionState())
    val mockSessionState: StateFlow<MockSessionState> = _mockSessionState.asStateFlow()

    val confirmedQuestions: StateFlow<List<QuestionEntity>> = studyRepository.getConfirmedPracticeQuestions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            confirmedQuestions.collect { list ->
                _topicPracticeState.value = _topicPracticeState.value.copy(questions = list)
                _mockSessionState.value = _mockSessionState.value.copy(questions = list)
            }
        }
    }

    // --- Topic Practice Actions ---
    fun revealTopicAnswer() {
        _topicPracticeState.value = _topicPracticeState.value.copy(isAnswerRevealed = true)
    }

    fun rateTopicQuestion(rating: String) { // CORRECT or NEEDS_REVIEW
        val currentQuestions = _topicPracticeState.value.questions
        val index = _topicPracticeState.value.currentIndex
        if (index in currentQuestions.indices) {
            val q = currentQuestions[index]
            viewModelScope.launch {
                // DEC-009, DEC-012: Save individual attempt immediately to topic_practice_log
                practiceRepository.saveTopicAttempt(q.id, rating)
                val newReviewedCount = _topicPracticeState.value.sessionReviewedCount + 1
                _topicPracticeState.value = _topicPracticeState.value.copy(
                    currentRating = rating,
                    sessionReviewedCount = newReviewedCount
                )
            }
        }
    }

    fun nextTopicQuestion() {
        val currentQuestions = _topicPracticeState.value.questions
        val nextIndex = _topicPracticeState.value.currentIndex + 1
        if (nextIndex < currentQuestions.size) {
            _topicPracticeState.value = _topicPracticeState.value.copy(
                currentIndex = nextIndex,
                isAnswerRevealed = false,
                currentRating = null
            )
        } else {
            _topicPracticeState.value = _topicPracticeState.value.copy(isCompleted = true)
        }
    }

    fun previousTopicQuestion() {
        val prevIndex = _topicPracticeState.value.currentIndex - 1
        if (prevIndex >= 0) {
            _topicPracticeState.value = _topicPracticeState.value.copy(
                currentIndex = prevIndex,
                isAnswerRevealed = false,
                currentRating = null
            )
        }
    }

    fun restartTopicPractice() {
        _topicPracticeState.value = TopicPracticeUiState(questions = confirmedQuestions.value)
    }

    // --- Basic Mock Interview Actions ---
    fun setMockAnswerMode(mode: MockAnswerMode) {
        _mockSessionState.value = _mockSessionState.value.copy(answerMode = mode)
    }

    fun updateTypedResponse(text: String) {
        _mockSessionState.value = _mockSessionState.value.copy(userTypedResponse = text)
    }

    fun submitMockAnswer() {
        _mockSessionState.value = _mockSessionState.value.copy(isSubmitted = true, isAnswerRevealed = true)
    }

    fun revealMockAnswer() {
        _mockSessionState.value = _mockSessionState.value.copy(isAnswerRevealed = true)
    }

    fun rateMockQuestion(rating: String) { // CORRECT or NEEDS_REVIEW
        val currentQuestions = _mockSessionState.value.questions
        val index = _mockSessionState.value.currentIndex
        if (index in currentQuestions.indices) {
            val q = currentQuestions[index]
            val userResponse = _mockSessionState.value.userTypedResponse.ifEmpty { null }

            viewModelScope.launch {
                var activeSessionId = _mockSessionState.value.sessionId
                if (activeSessionId == 0L) {
                    // Create mock_sessions parent row on first rated question
                    activeSessionId = practiceRepository.createMockSession(
                        totalQuestions = currentQuestions.size,
                        correctCount = 0,
                        needsReviewCount = 0
                    )
                    _mockSessionState.value = _mockSessionState.value.copy(sessionId = activeSessionId)
                }

                // DEC-012 FIX: Persist individual attempt IMMEDIATELY to Room DB (mock_interview_log)
                practiceRepository.saveMockAttempt(
                    sessionId = activeSessionId,
                    questionId = q.id,
                    userResponseText = userResponse,
                    result = rating
                )

                val attempt = MockAttemptEntity(
                    sessionId = activeSessionId,
                    questionId = q.id,
                    userResponseText = userResponse,
                    selfReviewResult = rating
                )
                val updatedAttempts = _mockSessionState.value.ratedAttempts
                updatedAttempts.add(attempt)

                val nextIndex = index + 1
                if (nextIndex < currentQuestions.size) {
                    _mockSessionState.value = _mockSessionState.value.copy(
                        currentIndex = nextIndex,
                        userTypedResponse = "",
                        isSubmitted = false,
                        isAnswerRevealed = false,
                        ratedAttempts = updatedAttempts
                    )
                } else {
                    // Session Complete -> Update final mock_sessions summary record (DEC-012)
                    completeMockSession(updatedAttempts, currentQuestions.size)
                }
            }
        }
    }

    private fun completeMockSession(attempts: List<MockAttemptEntity>, totalQuestions: Int) {
        viewModelScope.launch {
            val correct = attempts.count { it.selfReviewResult == "CORRECT" }
            val needsReview = attempts.count { it.selfReviewResult == "NEEDS_REVIEW" }
            practiceRepository.createMockSession(
                totalQuestions = totalQuestions,
                correctCount = correct,
                needsReviewCount = needsReview
            )
            _mockSessionState.value = _mockSessionState.value.copy(isSessionComplete = true)
        }
    }

    fun requestExitMockSession() {
        _mockSessionState.value = _mockSessionState.value.copy(showExitConfirmationDialog = true)
    }

    fun dismissExitDialog() {
        _mockSessionState.value = _mockSessionState.value.copy(showExitConfirmationDialog = false)
    }

    fun confirmExitMockSession() {
        // Exiting disposes current unrated draft; all previously rated attempts remain persisted in Room DB (DEC-012)
        _mockSessionState.value = MockSessionState(questions = confirmedQuestions.value)
    }
}
