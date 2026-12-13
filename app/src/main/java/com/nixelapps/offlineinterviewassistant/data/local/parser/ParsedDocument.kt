package com.nixelapps.offlineinterviewassistant.data.local.parser

data class ParsedDocument(
    val fileName: String,
    val sha256Hash: String,
    val rawMarkdownText: String,
    val sections: List<ParsedSection>
)

data class ParsedSection(
    val headingTitle: String,
    val headingLevel: Int,
    val sectionOrder: Int,
    val contentBody: String,
    val questions: List<ParsedQuestion>
)

data class ParsedQuestion(
    val questionText: String,
    val referenceAnswer: String,
    val classification: String // CONFIRMED_QUESTION or POSSIBLE_QUESTION
)
