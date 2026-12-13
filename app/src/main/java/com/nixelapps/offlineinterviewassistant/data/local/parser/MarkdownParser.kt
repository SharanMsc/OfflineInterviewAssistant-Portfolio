package com.nixelapps.offlineinterviewassistant.data.local.parser

import org.commonmark.ext.gfm.tables.TablesExtension
import org.commonmark.node.AbstractVisitor
import org.commonmark.node.Heading
import org.commonmark.node.Paragraph
import org.commonmark.node.Text
import org.commonmark.parser.Parser
import java.security.MessageDigest

class MarkdownParser {

    private val questionExtractor = QuestionExtractor()

    private val parser: Parser by lazy {
        Parser.builder()
            .extensions(listOf(TablesExtension.create()))
            .build()
    }

    fun parseMarkdown(fileName: String, rawMarkdownText: String): ParsedDocument {
        val sha256Hash = computeSha256(rawMarkdownText)
        val documentNode = parser.parse(rawMarkdownText)

        val sections = mutableListOf<ParsedSection>()
        var currentHeadingTitle = "Overview"
        var currentHeadingLevel = 1
        var sectionOrder = 0
        val currentBodyBuilder = StringBuilder()

        documentNode.accept(object : AbstractVisitor() {
            override fun visit(heading: Heading) {
                if (currentBodyBuilder.isNotEmpty() || sectionOrder == 0) {
                    val bodyText = currentBodyBuilder.toString()
                    val questions = questionExtractor.extractQuestionsFromBlock(currentHeadingTitle, bodyText)
                    sections.add(
                        ParsedSection(
                            headingTitle = currentHeadingTitle,
                            headingLevel = currentHeadingLevel,
                            sectionOrder = sectionOrder++,
                            contentBody = bodyText,
                            questions = questions
                        )
                    )
                    currentBodyBuilder.clear()
                }
                currentHeadingTitle = extractHeadingText(heading)
                currentHeadingLevel = heading.level
            }

            override fun visit(paragraph: Paragraph) {
                visitChildren(paragraph)
                currentBodyBuilder.append("\n")
            }

            override fun visit(text: Text) {
                currentBodyBuilder.append(text.literal)
            }
        })

        // Add trailing section
        val bodyText = currentBodyBuilder.toString()
        val questions = questionExtractor.extractQuestionsFromBlock(currentHeadingTitle, bodyText)
        sections.add(
            ParsedSection(
                headingTitle = currentHeadingTitle,
                headingLevel = currentHeadingLevel,
                sectionOrder = sectionOrder,
                contentBody = bodyText,
                questions = questions
            )
        )

        return ParsedDocument(
            fileName = fileName,
            sha256Hash = sha256Hash,
            rawMarkdownText = rawMarkdownText,
            sections = sections
        )
    }

    private fun extractHeadingText(heading: Heading): String {
        val textBuilder = StringBuilder()
        heading.accept(object : AbstractVisitor() {
            override fun visit(text: Text) {
                textBuilder.append(text.literal)
            }
        })
        return textBuilder.toString().ifEmpty { "Section" }
    }

    fun computeSha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
