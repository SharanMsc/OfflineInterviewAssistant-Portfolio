package com.nixelapps.offlineinterviewassistant

import com.nixelapps.offlineinterviewassistant.data.local.parser.MarkdownParser
import com.nixelapps.offlineinterviewassistant.data.local.parser.QuestionExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Milestone2UnitTest {

    private val markdownParser = MarkdownParser()
    private val questionExtractor = QuestionExtractor()

    @Test
    fun markdownParser_parsesHeadingAndSections() {
        val markdown = "# Android Fundamentals\nThis is a paragraph about Android.\n## What is Activity?\nQ: What is Activity?\nA: An Activity is a single screen."
        val parsedDoc = markdownParser.parseMarkdown("sample.md", markdown)

        assertEquals("sample.md", parsedDoc.fileName)
        assertTrue(parsedDoc.sections.isNotEmpty())
    }

    @Test
    fun questionExtractor_explicitQAPrefix_classifiedAsConfirmedQuestion() {
        val body = "Q: What is Coroutine?\nA: Coroutines are light-weight threads."
        val questions = questionExtractor.extractQuestionsFromBlock("Coroutines", body)

        assertEquals(1, questions.size)
        assertEquals("What is Coroutine?", questions[0].questionText)
        assertEquals("Coroutines are light-weight threads.", questions[0].referenceAnswer)
        assertEquals("CONFIRMED_QUESTION", questions[0].classification)
    }

    @Test
    fun questionExtractor_interrogativeHeading_classifiedAsPossibleQuestion() {
        val heading = "What is Jetpack Compose?"
        val body = "Jetpack Compose is Android's modern toolkit for building native UI."
        val questions = questionExtractor.extractQuestionsFromBlock(heading, body)

        assertEquals(1, questions.size)
        assertEquals("What is Jetpack Compose?", questions[0].questionText)
        assertEquals("POSSIBLE_QUESTION", questions[0].classification)
    }

    @Test
    fun sha256_computation_producesValidHash() {
        val hash1 = markdownParser.computeSha256("Hello World")
        val hash2 = markdownParser.computeSha256("Hello World")
        assertEquals(hash1, hash2)
        assertEquals(64, hash1.length)
    }
}
