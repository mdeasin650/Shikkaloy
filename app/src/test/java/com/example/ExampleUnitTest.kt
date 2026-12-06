package com.example

import com.example.core.AppCopy
import com.example.core.AppLanguage
import com.example.data.ai.AiGenerationRequest
import com.example.data.ai.AiSourceMode
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionSerialization
import com.example.model.BloomLevel
import com.example.model.CreativeSubQuestion
import com.example.model.DifficultyLevel
import com.example.model.QuestionType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun bangla_digit_formatting_works() {
        assertEquals("১০", AppCopy.formatNumber(AppLanguage.BANGLA, 10))
        assertEquals("10", AppCopy.formatNumber(AppLanguage.ENGLISH, 10))
        assertEquals("২.৫", AppCopy.formatMarks(AppLanguage.BANGLA, 2.5))
    }

    @Test
    fun creative_serialization_roundtrips_cleanly() {
        val parts = listOf(
            CreativeSubQuestion("ক", "a", BloomLevel.KNOWLEDGE, "প্রশ্ন ক", "উত্তর ক", 1.0),
            CreativeSubQuestion("খ", "b", BloomLevel.COMPREHENSION, "প্রশ্ন খ", "উত্তর খ", 2.0),
            CreativeSubQuestion("গ", "c", BloomLevel.APPLICATION, "প্রশ্ন গ", "উত্তর গ", 3.0),
            CreativeSubQuestion("ঘ", "d", BloomLevel.HIGHER_ORDER, "প্রশ্ন ঘ", "উত্তর ঘ", 4.0),
        )
        val encoded = QuestionSerialization.encodeCreativeParts(parts)
        val decoded = QuestionSerialization.decodeCreativeParts(encoded)
        assertEquals(4, decoded.size)
        assertEquals(10.0, decoded.sumOf { it.marks }, 0.01)
    }

    @Test
    fun placeholder_ai_generates_all_question_types_and_quality_checks() = runTest {
        val ai = PlaceholderAiRepository()
        for (qType in QuestionType.entries) {
            val drafts = ai.generateQuestions(
                AiGenerationRequest(
                    classLevel = 9,
                    subjectName = "পদার্থবিজ্ঞান",
                    textbookName = "পদার্থবিজ্ঞান",
                    chapterName = "অধ্যায় ২: গতি",
                    topic = "ত্বরণ",
                    pageRange = "পৃষ্ঠা ৩৫",
                    sourceText = "বেগের পরিবর্তনের হারকে ত্বরণ বলে।",
                    customInstruction = "",
                    sourceMode = AiSourceMode.COMPLETE_CHAPTER,
                    questionType = qType,
                    difficulty = DifficultyLevel.MEDIUM,
                    bloomLevel = BloomLevel.APPLICATION,
                    count = 1,
                    paperLanguage = AppLanguage.BANGLA,
                )
            )
            assertEquals(1, drafts.size)
            assertTrue(drafts.first().stemText.isNotBlank())
            assertTrue(drafts.first().isAiSample)
        }

        val duplicateQ = QuestionEntity(
            id = 1,
            classLevel = 9,
            subjectName = "পদার্থবিজ্ঞান",
            textbookName = "পদার্থবিজ্ঞান",
            chapterName = "অধ্যায় ২",
            questionType = QuestionType.MCQ.name,
            stemText = "একই প্রশ্ন",
            optionsJoined = QuestionSerialization.encodeOptions(listOf("ক", "খ")),
            correctAnswer = "",
            sourceReference = "",
        )
        val report = ai.checkPaperQuality(listOf(duplicateQ, duplicateQ.copy(id = 2)), AppLanguage.ENGLISH)
        assertTrue(report.scorePercent < 100)
        assertTrue(report.findings.isNotEmpty())
    }
}
