package com.nixelapps.offlineinterviewassistant.ui.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.DocumentEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.SectionEntity
import com.nixelapps.offlineinterviewassistant.domain.repository.ImportResult
import com.nixelapps.offlineinterviewassistant.domain.repository.StudyRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudyViewModel(
    private val studyRepository: StudyRepository
) : ViewModel() {

    private val _importMessage = MutableStateFlow<String?>(null)
    val importMessage: StateFlow<String?> = _importMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val activeDocuments: StateFlow<List<DocumentEntity>> = studyRepository.getActiveDocuments()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<SectionEntity>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(emptyList())
            } else {
                studyRepository.searchActiveSections(query)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun importMarkdownFile(fileName: String, content: String) {
        viewModelScope.launch {
            when (val result = studyRepository.importMarkdownDocument(fileName, content)) {
                is ImportResult.Success -> _importMessage.value = "New version imported successfully"
                is ImportResult.DuplicateSkipped -> _importMessage.value = "Identical file content already in library (Import Skipped)"
                is ImportResult.Error -> _importMessage.value = "Parsing error: ${result.message}"
            }
        }
    }

    fun clearImportMessage() {
        _importMessage.value = null
    }
}
