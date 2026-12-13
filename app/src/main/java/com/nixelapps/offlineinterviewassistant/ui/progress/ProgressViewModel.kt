package com.nixelapps.offlineinterviewassistant.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.MockSessionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.TopicAttemptEntity
import com.nixelapps.offlineinterviewassistant.domain.repository.PracticeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ProgressUiState(
    val questionsReviewed: Int = 0,
    val correctCount: Int = 0,
    val needsReviewCount: Int = 0,
    val topicPracticeLog: List<TopicAttemptEntity> = emptyList(),
    val mockSessionsLog: List<MockSessionEntity> = emptyList(),
    val isLoading: Boolean = false
)

class ProgressViewModel(
    practiceRepository: PracticeRepository
) : ViewModel() {

    val uiState: StateFlow<ProgressUiState> = combine(
        practiceRepository.getQuestionsReviewedCount(),
        practiceRepository.getCorrectCount(),
        practiceRepository.getNeedsReviewCount(),
        practiceRepository.getTopicPracticeHistory(),
        practiceRepository.getMockSessionsHistory()
    ) { reviewed, correct, needsReview, topicLogs, mockLogs ->
        ProgressUiState(
            questionsReviewed = reviewed,
            correctCount = correct,
            needsReviewCount = needsReview,
            topicPracticeLog = topicLogs,
            mockSessionsLog = mockLogs,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProgressUiState(isLoading = true)
    )
}
