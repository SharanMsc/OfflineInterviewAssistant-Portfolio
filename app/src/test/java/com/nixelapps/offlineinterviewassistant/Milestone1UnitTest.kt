package com.nixelapps.offlineinterviewassistant

import com.nixelapps.offlineinterviewassistant.data.local.db.entity.DocumentEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.QuestionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Milestone1UnitTest {

    @Test
    fun documentEntity_initialization_defaultsCorrectly() {
        val document = DocumentEntity(
            fileName = "study_memory.md",
            sha256Hash = "abc123hash",
            rawMarkdownText = "# Title\nParagraph"
        )
        assertEquals("study_memory.md", document.fileName)
        assertEquals("abc123hash", document.sha256Hash)
        assertEquals(1, document.versionNumber)
        assertTrue(document.isActive)
    }

    @Test
    fun questionEntity_classification_preservesValue() {
        val question = QuestionEntity(
            sectionId = 1L,
            questionText = "What is Kotlin?",
            referenceAnswer = "Kotlin is a modern language.",
            classification = "CONFIRMED_QUESTION"
        )
        assertEquals("CONFIRMED_QUESTION", question.classification)
        assertEquals(1L, question.sectionId)
    }
}
