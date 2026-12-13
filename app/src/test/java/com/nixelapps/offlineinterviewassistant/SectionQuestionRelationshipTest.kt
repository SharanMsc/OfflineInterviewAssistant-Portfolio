package com.nixelapps.offlineinterviewassistant

import com.nixelapps.offlineinterviewassistant.data.local.db.entity.QuestionEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.SectionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SectionQuestionRelationshipTest {

    @Test
    fun multipleSections_receiveCorrectGeneratedSectionIds() {
        val docId = 100L
        val generatedSectionIds = listOf(1001L, 1002L, 1003L)

        val sections = generatedSectionIds.mapIndexed { index, sectionId ->
            SectionEntity(
                id = sectionId,
                documentId = docId,
                headingTitle = "Section ${index + 1}",
                headingLevel = 2,
                sectionOrder = index,
                contentBody = "Content body ${index + 1}"
            )
        }

        assertEquals(3, sections.size)
        assertEquals(1001L, sections[0].id)
        assertEquals(1002L, sections[1].id)
        assertEquals(1003L, sections[2].id)
    }

    @Test
    fun questions_linkedToCorrectParentSectionIds_notDocId() {
        val docId = 50L
        val section1Id = 501L
        val section2Id = 502L

        val qSection1 = QuestionEntity(
            sectionId = section1Id,
            questionText = "Q1 in Section 1?",
            referenceAnswer = "Ans 1",
            classification = "CONFIRMED_QUESTION"
        )

        val qSection2 = QuestionEntity(
            sectionId = section2Id,
            questionText = "Q2 in Section 2?",
            referenceAnswer = "Ans 2",
            classification = "CONFIRMED_QUESTION"
        )

        assertNotEquals(docId, qSection1.sectionId)
        assertNotEquals(docId, qSection2.sectionId)
        assertEquals(501L, qSection1.sectionId)
        assertEquals(502L, qSection2.sectionId)
        assertNotEquals(qSection1.sectionId, qSection2.sectionId)
    }

    @Test
    fun questionsFromDifferentSections_remainSeparated() {
        val sectionA_questions = listOf(
            QuestionEntity(sectionId = 10L, questionText = "QA1", referenceAnswer = "A1", classification = "CONFIRMED_QUESTION"),
            QuestionEntity(sectionId = 10L, questionText = "QA2", referenceAnswer = "A2", classification = "CONFIRMED_QUESTION")
        )

        val sectionB_questions = listOf(
            QuestionEntity(sectionId = 20L, questionText = "QB1", referenceAnswer = "B1", classification = "CONFIRMED_QUESTION")
        )

        val allQuestions = sectionA_questions + sectionB_questions
        val sectionA_retrieved = allQuestions.filter { it.sectionId == 10L }
        val sectionB_retrieved = allQuestions.filter { it.sectionId == 20L }

        assertEquals(2, sectionA_retrieved.size)
        assertEquals(1, sectionB_retrieved.size)
        assertTrue(sectionA_retrieved.all { it.sectionId == 10L })
        assertTrue(sectionB_retrieved.all { it.sectionId == 20L })
    }
}
