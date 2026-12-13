package com.nixelapps.offlineinterviewassistant.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nixelapps.offlineinterviewassistant.domain.repository.PracticeRepository
import com.nixelapps.offlineinterviewassistant.domain.repository.StudyRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val lastStudiedTopic: String = "Android Fundamental Concepts",
    val questionsReviewed: Int = 0,
    val correctCount: Int = 0,
    val needsReviewCount: Int = 0,
    val isLoading: Boolean = false
)

class HomeViewModel(
    studyRepository: StudyRepository,
    practiceRepository: PracticeRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        practiceRepository.getQuestionsReviewedCount(),
        practiceRepository.getCorrectCount(),
        practiceRepository.getNeedsReviewCount()
    ) { reviewed, correct, needsReview ->
        HomeUiState(
            questionsReviewed = reviewed,
            correctCount = correct,
            needsReviewCount = needsReview,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(isLoading = true)
    )
}
