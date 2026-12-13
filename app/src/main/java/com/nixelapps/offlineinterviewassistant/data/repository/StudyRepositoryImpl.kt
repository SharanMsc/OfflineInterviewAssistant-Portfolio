package com.nixelapps.offlineinterviewassistant.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.nixelapps.offlineinterviewassistant.data.local.datastore.AppPreferences
import com.nixelapps.offlineinterviewassistant.data.local.db.AppDatabase
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.DocumentEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.QuestionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.SectionEntity
import com.nixelapps.offlineinterviewassistant.data.local.parser.MarkdownParser
import com.nixelapps.offlineinterviewassistant.domain.repository.ImportResult
import com.nixelapps.offlineinterviewassistant.domain.repository.StudyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class StudyRepositoryImpl(
    private val context: Context,
    private val database: AppDatabase,
    private val appPreferences: AppPreferences
) : StudyRepository {

    private val documentDao = database.documentDao()
    private val questionDao = database.questionDao()
    private val markdownParser = MarkdownParser()

    override fun getActiveDocuments(): Flow<List<DocumentEntity>> {
        return documentDao.getActiveDocuments()
    }

    override fun getDocumentVersions(fileName: String): Flow<List<DocumentEntity>> {
        return documentDao.getDocumentVersions(fileName)
    }

    override fun getSectionsForDocument(documentId: Long): Flow<List<SectionEntity>> {
        return documentDao.getSectionsForDocument(documentId)
    }

    override fun searchActiveSections(query: String): Flow<List<SectionEntity>> {
        return documentDao.searchActiveSections(query)
    }

    override fun getConfirmedPracticeQuestions(): Flow<List<QuestionEntity>> {
        return questionDao.getConfirmedPracticeQuestions()
    }

    override suspend fun importBundledStudyMemory(): Boolean = withContext(Dispatchers.IO) {
        try {
            val content = context.assets.open("study_memory.md").bufferedReader().use { it.readText() }
            val result = importMarkdownDocument("study_memory.md", content)
            if (result is ImportResult.Success || result is ImportResult.DuplicateSkipped) {
                appPreferences.setFirstLaunchCompleted(true) // DEC-003: Set only post-import
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun importMarkdownDocument(fileName: String, content: String): ImportResult = withContext(Dispatchers.IO) {
        try {
            val parsedDoc = markdownParser.parseMarkdown(fileName, content)
            val existingHashDoc = documentDao.getDocumentByHash(parsedDoc.sha256Hash)

            if (existingHashDoc != null) {
                return@withContext ImportResult.DuplicateSkipped
            }

            database.withTransaction {
                val maxVersion = documentDao.getMaxVersionNumber(fileName) ?: 0
                val nextVersion = maxVersion + 1

                // Deactivate previous active versions for this file_name (DEC-008)
                documentDao.deactivatePreviousVersions(fileName)

                val newDocEntity = DocumentEntity(
                    fileName = fileName,
                    sha256Hash = parsedDoc.sha256Hash,
                    versionNumber = nextVersion,
                    isActive = true,
                    rawMarkdownText = content
                )

                val docId = documentDao.insertDocument(newDocEntity)

                val sectionEntities = parsedDoc.sections.map { section ->
                    SectionEntity(
                        documentId = docId,
                        headingTitle = section.headingTitle,
                        headingLevel = section.headingLevel,
                        sectionOrder = section.sectionOrder,
                        contentBody = section.contentBody
                    )
                }
                val insertedSectionIds = documentDao.insertSections(sectionEntities)

                // Extract & insert questions mapped to generated SectionEntity IDs
                parsedDoc.sections.forEachIndexed { index, section ->
                    val correctSectionId = insertedSectionIds[index]
                    val questionEntities = section.questions.map { q ->
                        QuestionEntity(
                            sectionId = correctSectionId,
                            questionText = q.questionText,
                            referenceAnswer = q.referenceAnswer,
                            classification = q.classification
                        )
                    }
                    if (questionEntities.isNotEmpty()) {
                        questionDao.insertQuestions(questionEntities)
                    }
                }
            }

            ImportResult.Success
        } catch (e: Exception) {
            ImportResult.Error(e.message ?: "Unknown parsing error")
        }
    }
}
