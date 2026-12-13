package com.nixelapps.offlineinterviewassistant.domain.repository

import com.nixelapps.offlineinterviewassistant.data.local.db.entity.DocumentEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.QuestionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.SectionEntity
import kotlinx.coroutines.flow.Flow

interface StudyRepository {
    fun getActiveDocuments(): Flow<List<DocumentEntity>>
    fun getDocumentVersions(fileName: String): Flow<List<DocumentEntity>>
    fun getSectionsForDocument(documentId: Long): Flow<List<SectionEntity>>
    fun searchActiveSections(query: String): Flow<List<SectionEntity>>
    fun getConfirmedPracticeQuestions(): Flow<List<QuestionEntity>>
    suspend fun importBundledStudyMemory(): Boolean
    suspend fun importMarkdownDocument(fileName: String, content: String): ImportResult
}

sealed class ImportResult {
    object Success : ImportResult()
    object DuplicateSkipped : ImportResult()
    data class Error(val message: String) : ImportResult()
}
