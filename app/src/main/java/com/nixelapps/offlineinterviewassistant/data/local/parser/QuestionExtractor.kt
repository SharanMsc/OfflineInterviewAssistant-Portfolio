package com.nixelapps.offlineinterviewassistant.data.local.parser

class QuestionExtractor {

    companion object {
        private val INTERROGATIVE_KEYWORDS = setOf(
            "what", "how", "why", "explain", "compare", "differentiate",
            "define", "describe", "can", "is", "are", "where", "when", "which", "does", "do"
        )
    }

    fun extractQuestionsFromBlock(headingText: String, bodyText: String): List<ParsedQuestion> {
        val questions = mutableListOf<ParsedQuestion>()

        // 1. Check explicit Q: / A: pattern in bodyText
        val lines = bodyText.lines()
        var i = 0
        while (i < lines.size) {
            val line = lines[i].trim()
            if (line.startsWith("Q:", ignoreCase = true) || line.startsWith("**Q:**", ignoreCase = true)) {
                val qText = line.replaceFirst(Regex("(?i)^(\\*\\*)?Q:(\\*\\*)?\\s*"), "").trim()
                val aTextBuilder = StringBuilder()
                var j = i + 1
                while (j < lines.size) {
                    val nextLine = lines[j].trim()
                    if (nextLine.startsWith("Q:", ignoreCase = true) || nextLine.startsWith("**Q:**", ignoreCase = true)) {
                        break
                    }
                    if (nextLine.startsWith("A:", ignoreCase = true) || nextLine.startsWith("**A:**", ignoreCase = true)) {
                        aTextBuilder.append(nextLine.replaceFirst(Regex("(?i)^(\\*\\*)?A:(\\*\\*)?\\s*"), "").trim()).append("\n")
                    } else if (aTextBuilder.isNotEmpty()) {
                        aTextBuilder.append(nextLine).append("\n")
                    }
                    j++
                }
                if (qText.isNotEmpty()) {
                    questions.add(
                        ParsedQuestion(
                            questionText = qText,
                            referenceAnswer = aTextBuilder.toString().trim().ifEmpty { "See section explanation." },
                            classification = "CONFIRMED_QUESTION"
                        )
                    )
                }
                i = j - 1
            }
            i++
        }

        // 2. Check interrogative heading (DEC-010 / DEC-015: Possible Question)
        if (questions.isEmpty() && isInterrogativeQuestion(headingText)) {
            questions.add(
                ParsedQuestion(
                    questionText = headingText.trim(),
                    referenceAnswer = bodyText.trim().ifEmpty { "See section description." },
                    classification = "POSSIBLE_QUESTION"
                )
            )
        }

        return questions
    }

    private fun isInterrogativeQuestion(text: String): Boolean {
        val trimmed = text.trim()
        if (!trimmed.endsWith("?")) return false
        val words = trimmed.lowercase().split(Regex("\\s+"))
        return words.any { INTERROGATIVE_KEYWORDS.contains(it) }
    }
}
