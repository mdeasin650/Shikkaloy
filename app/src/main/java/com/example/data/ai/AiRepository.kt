package com.example.data.ai

import com.example.core.AppCopy
import com.example.core.AppLanguage
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionSerialization
import com.example.model.BloomLevel
import com.example.model.CreativeSubQuestion
import com.example.model.DifficultyLevel
import com.example.model.GeneratedQuestionDraft
import com.example.model.QuestionType
import kotlinx.coroutines.delay

enum class AiSourceMode(val bn: String, val en: String) {
    COMPLETE_CHAPTER("সম্পূর্ণ অধ্যায়", "Complete Chapter"),
    SELECTED_TOPICS("নির্বাচিত টপিক", "Selected Topics"),
    TEXTBOOK_PAGES("পাঠ্যবইয়ের নির্দিষ্ট পৃষ্ঠা", "Specific Textbook Pages"),
    UPLOADED_PDF("আপলোডকৃত PDF / ছবি", "Uploaded PDF / Image"),
    USER_TEXT("ব্যবহারকারীর প্রদত্ত অনুচ্ছেদ", "User-Provided Text"),
    CUSTOM_INSTRUCTIONS("কাস্টম নির্দেশনা ও প্রশ্ন", "Custom Instructions");

    fun label(lang: AppLanguage): String = AppCopy.pick(lang, bn, en)
}

data class AiGenerationRequest(
    val classLevel: Int,
    val subjectName: String,
    val textbookName: String,
    val chapterName: String,
    val topic: String,
    val pageRange: String,
    val sourceText: String,
    val customInstruction: String,
    val sourceMode: AiSourceMode,
    val questionType: QuestionType,
    val difficulty: DifficultyLevel,
    val bloomLevel: BloomLevel,
    val count: Int,
    val paperLanguage: AppLanguage,
)

data class AiAnswerResult(
    val shortAnswer: String,
    val detailedSolution: String,
    val explanation: String,
    val isSamplePlaceholder: Boolean = true,
)

data class QualityCheckReport(
    val scorePercent: Int,
    val findings: List<String>,
    val isSamplePlaceholder: Boolean = true,
)

interface AiRepository {
    val isLiveGeminiConnected: Boolean
    suspend fun generateQuestions(request: AiGenerationRequest): List<GeneratedQuestionDraft>
    suspend fun generateAnswer(question: QuestionEntity, language: AppLanguage): AiAnswerResult
    suspend fun checkPaperQuality(questions: List<QuestionEntity>, language: AppLanguage): QualityCheckReport
}

/**
 * Sample placeholder AI implementation used because Firebase AI Logic setup was declined.
 * Every response is clearly labeled as a sample curriculum preview rather than live Gemini inference.
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveGeminiConnected: Boolean = false

    override suspend fun generateQuestions(request: AiGenerationRequest): List<GeneratedQuestionDraft> {
        delay(350)
        val count = request.count.coerceIn(1, 10)
        val lang = request.paperLanguage
        val topicLabel = request.topic.ifBlank { request.chapterName }
        val refParts = buildList {
            add(request.textbookName.ifBlank { request.subjectName })
            if (request.chapterName.isNotBlank()) add(request.chapterName)
            if (request.pageRange.isNotBlank()) add(request.pageRange)
            add(AppCopy.pick(lang, "নমুনা প্রিভিউ", "Sample Preview"))
        }
        val sourceRef = refParts.joinToString(" • ")
        val excerptSnippet = request.sourceText.trim()
            .take(90)
            .replace("\n", " ")
            .let { if (it.isNotBlank()) " (\"$it...\")" else "" }

        return (1..count).map { index ->
            buildDraftForType(
                index = index,
                request = request,
                topicLabel = topicLabel,
                sourceRef = sourceRef,
                excerptSnippet = excerptSnippet,
            )
        }
    }

    private fun buildDraftForType(
        index: Int,
        request: AiGenerationRequest,
        topicLabel: String,
        sourceRef: String,
        excerptSnippet: String,
    ): GeneratedQuestionDraft {
        val lang = request.paperLanguage
        val clsStr = AppCopy.formatNumber(lang, request.classLevel)
        val numStr = AppCopy.formatNumber(lang, index)

        return when (request.questionType) {
            QuestionType.MCQ -> {
                val stem = AppCopy.pick(
                    lang,
                    "[নমুনা #$numStr] শ্রেণি $clsStr (${request.subjectName}) — '$topicLabel' বিষয়ক প্রশ্ন: নিচের কোন তথ্যটি '${request.chapterName}' অধ্যায়ের সাথে সঠিকভাবে সামঞ্জস্যপূর্ণ?$excerptSnippet",
                    "[Sample #$numStr] Class $clsStr (${request.subjectName}) — Regarding '$topicLabel': Which statement accurately reflects '${request.chapterName}'?$excerptSnippet",
                )
                val opts = AppCopy.pick(
                    lang,
                    listOf(
                        "$topicLabel-এর মৌলিক সংজ্ঞা ও মূলনীতি যথাযথভাবে অনুসরণ করে",
                        "সম্পূর্ণ ভিন্ন অধ্যায়ের একটি সম্পর্কহীন ধারণা",
                        "পাঠ্যবইয়ে উল্লেখ নেই এমন একটি অনুমান",
                        "উপরের কোনোটিই প্রযোজ্য নয়",
                    ).joinToString("|||"),
                    listOf(
                        "Accurately follows the core principle of $topicLabel",
                        "An unrelated concept from another syllabus unit",
                        "An unsupported claim absent from the textbook",
                        "None of the above statements apply",
                    ).joinToString("|||"),
                ).split("|||")
                GeneratedQuestionDraft(
                    classLevel = request.classLevel,
                    subjectName = request.subjectName,
                    textbookName = request.textbookName,
                    chapterName = request.chapterName,
                    topic = topicLabel,
                    questionType = QuestionType.MCQ,
                    difficulty = request.difficulty,
                    bloomLevel = request.bloomLevel,
                    marks = 1.0,
                    stemText = stem,
                    options = opts,
                    correctAnswer = AppCopy.pick(lang, "ক. ${opts[0]}", "a. ${opts[0]}"),
                    explanation = AppCopy.pick(
                        lang,
                        "নমুনা ব্যাখ্যা: এটি ${request.chapterName}-এর '$topicLabel' অংশের পাঠ্যভিত্তিক উত্তর (লাইভ জেমিনি এআই-এর জন্য Firebase সক্রিয় করুন)।",
                        "Sample explanation: Grounded in '$topicLabel' under ${request.chapterName} (Enable Firebase AI Logic for live Gemini reasoning).",
                    ),
                    sourceReference = sourceRef,
                )
            }

            QuestionType.CREATIVE -> {
                val stem = AppCopy.pick(
                    lang,
                    "[নমুনা সৃজনশীল উদ্দীপক #$numStr] শ্রেণি $clsStr-এর ${request.subjectName} বিষয়ের '${request.chapterName}' অধ্যায়ের '$topicLabel' ধারণার আলোকে একটি বাস্তবভিত্তিক পরিস্থিতি বিবেচনা করো যেখানে মূল তত্ত্বের ব্যবহারিক প্রয়োগ ও তুলনামূলক বিশ্লেষণ প্রয়োজন।$excerptSnippet",
                    "[Sample Creative Stimulus #$numStr] Consider a classroom scenario based on '$topicLabel' from '${request.chapterName}' (${request.subjectName}, Class $clsStr) requiring conceptual recall, explanation, application, and analytical comparison.$excerptSnippet",
                )
                val parts = listOf(
                    CreativeSubQuestion(
                        labelBn = "ক",
                        labelEn = "a",
                        bloomLevel = BloomLevel.KNOWLEDGE,
                        questionText = AppCopy.pick(
                            lang,
                            "$topicLabel কাকে বলে?",
                            "Define $topicLabel.",
                        ),
                        answerText = AppCopy.pick(
                            lang,
                            "$topicLabel হলো ${request.chapterName}-এর একটি মৌলিক ধারণা।",
                            "$topicLabel is a foundational concept in ${request.chapterName}.",
                        ),
                        marks = 1.0,
                    ),
                    CreativeSubQuestion(
                        labelBn = "খ",
                        labelEn = "b",
                        bloomLevel = BloomLevel.COMPREHENSION,
                        questionText = AppCopy.pick(
                            lang,
                            "$topicLabel-এর মূল বৈশিষ্ট্য ব্যাখ্যা করো।",
                            "Explain the key characteristic of $topicLabel.",
                        ),
                        answerText = AppCopy.pick(
                            lang,
                            "নমুনা উত্তর: পাঠ্যবইয়ের বিবরণ অনুযায়ী দুটি প্রধান দিক বিশ্লেষণ করা হয়েছে।",
                            "Sample answer: Summarizes the two primary principles from the chapter.",
                        ),
                        marks = 2.0,
                    ),
                    CreativeSubQuestion(
                        labelBn = "গ",
                        labelEn = "c",
                        bloomLevel = BloomLevel.APPLICATION,
                        questionText = AppCopy.pick(
                            lang,
                            "উদ্দীপকের পরিস্থিতিতে '$topicLabel'-এর নিয়ম কীভাবে প্রয়োগ করবে তা দেখাও।",
                            "Apply the principle of '$topicLabel' to solve the scenario in the stem.",
                        ),
                        answerText = AppCopy.pick(
                            lang,
                            "নমুনা সমাধান: ধাপে ধাপে প্রয়োগ ও সূত্রের ব্যবহার দেখানো হয়েছে।",
                            "Sample solution: Step-by-step application of the chapter formula or rule.",
                        ),
                        marks = 3.0,
                    ),
                    CreativeSubQuestion(
                        labelBn = "ঘ",
                        labelEn = "d",
                        bloomLevel = BloomLevel.HIGHER_ORDER,
                        questionText = AppCopy.pick(
                            lang,
                            "বিকল্প পদ্ধতির সাথে তুলনা করে উদ্দীপকের সিদ্ধান্তের যৌক্তিকতা মূল্যায়ন করো।",
                            "Evaluate the outcome in the stem by comparing it with an alternative approach.",
                        ),
                        answerText = AppCopy.pick(
                            lang,
                            "নমুনা বিশ্লেষণ: যুক্তি, প্রমাণ ও সীমাবদ্ধতা বিবেচনায় চূড়ান্ত মতামত।",
                            "Sample analysis: Comparative evaluation weighing evidence and constraints.",
                        ),
                        marks = 4.0,
                    ),
                )
                GeneratedQuestionDraft(
                    classLevel = request.classLevel,
                    subjectName = request.subjectName,
                    textbookName = request.textbookName,
                    chapterName = request.chapterName,
                    topic = topicLabel,
                    questionType = QuestionType.CREATIVE,
                    difficulty = request.difficulty,
                    bloomLevel = BloomLevel.HIGHER_ORDER,
                    marks = 10.0,
                    stemText = stem,
                    creativeParts = parts,
                    correctAnswer = AppCopy.pick(
                        lang,
                        "ক–ঘ নমুনা সৃজনশীল উত্তরপত্র সংযুক্ত।",
                        "Sample creative marking key (a–d) included.",
                    ),
                    explanation = AppCopy.pick(
                        lang,
                        "বাংলাদেশ জাতীয় শিক্ষাক্রমের ক(১)+খ(২)+গ(৩)+ঘ(৪)=১০ নম্বর কাঠামো অনুসরণে নমুনা সৃজনশীল।",
                        "Follows Bangladesh NCTB Creative 1+2+3+4 = 10 marks structure.",
                    ),
                    sourceReference = sourceRef,
                )
            }

            QuestionType.FILL_IN_BLANKS -> GeneratedQuestionDraft(
                classLevel = request.classLevel,
                subjectName = request.subjectName,
                textbookName = request.textbookName,
                chapterName = request.chapterName,
                topic = topicLabel,
                questionType = QuestionType.FILL_IN_BLANKS,
                difficulty = request.difficulty,
                bloomLevel = request.bloomLevel,
                marks = 1.0,
                stemText = AppCopy.pick(
                    lang,
                    "[নমুনা #$numStr] '${request.chapterName}' অনুসারে '$topicLabel' মূলত ________-এর ওপর ভিত্তি করে গঠিত।",
                    "[Sample #$numStr] According to '${request.chapterName}', '$topicLabel' is primarily based on ________.",
                ),
                correctAnswer = topicLabel,
                explanation = AppCopy.pick(lang, "নমুনা শূন্যস্থান পূরণ উত্তর।", "Sample fill-in-the-blanks key."),
                sourceReference = sourceRef,
            )

            QuestionType.TRUE_FALSE -> GeneratedQuestionDraft(
                classLevel = request.classLevel,
                subjectName = request.subjectName,
                textbookName = request.textbookName,
                chapterName = request.chapterName,
                topic = topicLabel,
                questionType = QuestionType.TRUE_FALSE,
                difficulty = request.difficulty,
                bloomLevel = request.bloomLevel,
                marks = 1.0,
                stemText = AppCopy.pick(
                    lang,
                    "[নমুনা #$numStr] সত্য/মিথ্যা নির্ণয় করো: '$topicLabel' সম্পর্কিত ধারণাটি '${request.chapterName}' অধ্যায়ের একটি গুরুত্বপূর্ণ পাঠ্য বিষয়।",
                    "[Sample #$numStr] True or False: '$topicLabel' is a core syllabus topic covered in '${request.chapterName}'.",
                ),
                options = listOf(AppCopy.pick(lang, "সত্য", "True"), AppCopy.pick(lang, "মিথ্যা", "False")),
                correctAnswer = AppCopy.pick(lang, "সত্য", "True"),
                explanation = AppCopy.pick(lang, "নমুনা সত্য/মিথ্যা যাচাই।", "Sample true/false verification."),
                sourceReference = sourceRef,
            )

            QuestionType.MATCHING -> GeneratedQuestionDraft(
                classLevel = request.classLevel,
                subjectName = request.subjectName,
                textbookName = request.textbookName,
                chapterName = request.chapterName,
                topic = topicLabel,
                questionType = QuestionType.MATCHING,
                difficulty = request.difficulty,
                bloomLevel = request.bloomLevel,
                marks = 4.0,
                stemText = AppCopy.pick(
                    lang,
                    "[নমুনা মিলকরণ #$numStr] বাম পাশের অংশের সাথে ডান পাশের অংশের মিল করো ($topicLabel):",
                    "[Sample Matching #$numStr] Match the items in Column A with Column B ($topicLabel):",
                ),
                options = AppCopy.pick(
                    lang,
                    listOf(
                        "(ক) $topicLabel-এর সংজ্ঞা <-> (১) পাঠ্যভিত্তিক মূল ধারণা",
                        "(খ) প্রধান বৈশিষ্ট্য <-> (২) নির্ধারিত গুণাবলি",
                        "(গ) ব্যবহারিক প্রয়োগ <-> (৩) বাস্তব জীবনের উদাহরণ",
                        "(ঘ) ফলাফল বিশ্লেষণ <-> (৪) মূল্যায়ন ও সিদ্ধান্ত",
                    ).joinToString("|||"),
                    listOf(
                        "(a) Core definition <-> (1) Key textbook concept of $topicLabel",
                        "(b) Primary property <-> (2) Defining attribute",
                        "(c) Practical use <-> (3) Real-world classroom example",
                        "(d) Evaluation <-> (4) Analytical conclusion",
                    ).joinToString("|||"),
                ).split("|||"),
                correctAnswer = AppCopy.pick(lang, "ক+১, খ+২, গ+৩, ঘ+৪", "a+1, b+2, c+3, d+4"),
                explanation = AppCopy.pick(lang, "নমুনা ৪-নম্বরের মিলকরণ উত্তর।", "Sample 4-mark matching answer key."),
                sourceReference = sourceRef,
            )

            else -> {
                val typeTitle = request.questionType.label(lang)
                GeneratedQuestionDraft(
                    classLevel = request.classLevel,
                    subjectName = request.subjectName,
                    textbookName = request.textbookName,
                    chapterName = request.chapterName,
                    topic = topicLabel,
                    questionType = request.questionType,
                    difficulty = request.difficulty,
                    bloomLevel = request.bloomLevel,
                    marks = request.questionType.defaultMarks,
                    stemText = AppCopy.pick(
                        lang,
                        "[নমুনা $typeTitle #$numStr] '${request.chapterName}' অধ্যায়ের '$topicLabel' অংশ অবলম্বনে ${request.difficulty.label(lang)} মানের একটি প্রশ্ন সমাধান করো।$excerptSnippet",
                        "[Sample $typeTitle #$numStr] Based on '$topicLabel' from '${request.chapterName}', answer this ${request.difficulty.label(lang)} level prompt.$excerptSnippet",
                    ),
                    correctAnswer = AppCopy.pick(
                        lang,
                        "নমুনা উত্তর ($typeTitle): '$topicLabel'-এর ধাপভিত্তিক মূল উত্তর ও সূত্রাবলি।",
                        "Sample Answer ($typeTitle): Step-by-step response grounded in '$topicLabel'.",
                    ),
                    explanation = AppCopy.pick(
                        lang,
                        "নমুনা ব্যাখ্যা: লাইভ জেমিনি এআই উত্তর পেতে Firebase সক্রিয় করুন।",
                        "Sample explanation: Enable Firebase AI Logic for live Gemini generation.",
                    ),
                    sourceReference = sourceRef,
                )
            }
        }
    }

    override suspend fun generateAnswer(question: QuestionEntity, language: AppLanguage): AiAnswerResult {
        delay(250)
        val creativeParts = QuestionSerialization.decodeCreativeParts(question.creativePartsJson)
        val baseAns = question.correctAnswer.ifBlank {
            AppCopy.pick(
                language,
                "${question.chapterName}-এর পাঠ্যবইয়ের আলোকে সংক্ষিপ্ত মূল উত্তর।",
                "Concise answer aligned with ${question.chapterName}.",
            )
        }
        val detailed = if (creativeParts.isNotEmpty()) {
            creativeParts.joinToString("\n\n") { part ->
                val lbl = AppCopy.pick(language, part.labelBn, part.labelEn)
                "$lbl) ${part.questionText}\n→ ${part.answerText}"
            }
        } else {
            AppCopy.pick(
                language,
                "[নমুনা সমাধান — Firebase প্রয়োজন]\nধাপ ১: প্রশ্নটি '${question.chapterName}' (${question.subjectName}, শ্রেণি ${AppCopy.formatNumber(language, question.classLevel)}) থেকে নেওয়া হয়েছে।\nধাপ ২: মূল উত্তর — $baseAns\nধাপ ৩: প্রাসঙ্গিক সূত্র বা উদাহরণসহ উপস্থাপন সম্পন্ন।",
                "[Sample Solution — Firebase Required]\nStep 1: Aligned to '${question.chapterName}' (${question.subjectName}, Class ${question.classLevel}).\nStep 2: Core Answer — $baseAns\nStep 3: Formatted appropriately for Class ${question.classLevel} grading.",
            )
        }
        return AiAnswerResult(
            shortAnswer = baseAns,
            detailedSolution = detailed,
            explanation = question.explanation.ifBlank {
                AppCopy.pick(
                    language,
                    "শ্রেণি ${AppCopy.formatNumber(language, question.classLevel)}-এর পাঠ্যক্রম উপযোগী নমুনা ব্যাখ্যা।",
                    "Curriculum-aligned sample explanation for Class ${question.classLevel}.",
                )
            },
        )
    }

    override suspend fun checkPaperQuality(
        questions: List<QuestionEntity>,
        language: AppLanguage,
    ): QualityCheckReport {
        delay(200)
        val findings = mutableListOf<String>()
        var score = 100

        if (questions.isEmpty()) {
            return QualityCheckReport(
                scorePercent = 0,
                findings = listOf(AppCopy.pick(language, "প্রশ্নপত্রে কোনো প্রশ্ন যোগ করা হয়নি।", "No questions added to this paper yet.")),
            )
        }

        val duplicateStems = questions.groupBy { it.stemText.trim().lowercase() }.filter { it.value.size > 1 }
        if (duplicateStems.isNotEmpty()) {
            score -= 20
            findings += AppCopy.pick(
                language,
                "${AppCopy.formatNumber(language, duplicateStems.size)}টি সম্ভাব্য পুনরাবৃত্ত প্রশ্ন পাওয়া গেছে।",
                "Found ${duplicateStems.size} potential duplicate question stem(s).",
            )
        }

        val missingAnswers = questions.count { it.correctAnswer.isBlank() }
        if (missingAnswers > 0) {
            score -= 10
            findings += AppCopy.pick(
                language,
                "${AppCopy.formatNumber(language, missingAnswers)}টি প্রশ্নের উত্তর কী খালি আছে।",
                "$missingAnswers question(s) are missing an answer key.",
            )
        }

        val badMcqs = questions.count {
            it.questionType == QuestionType.MCQ.name &&
                QuestionSerialization.decodeOptions(it.optionsJoined).size < 4
        }
        if (badMcqs > 0) {
            score -= 15
            findings += AppCopy.pick(
                language,
                "${AppCopy.formatNumber(language, badMcqs)}টি MCQ প্রশ্নে ৪টির কম বিকল্প রয়েছে।",
                "$badMcqs MCQ question(s) have fewer than 4 options.",
            )
        }

        val missingSources = questions.count { it.sourceReference.isBlank() }
        if (missingSources > 0) {
            score -= 10
            findings += AppCopy.pick(
                language,
                "${AppCopy.formatNumber(language, missingSources)}টি প্রশ্নে পাঠ্যবই/অধ্যায় সূত্র উল্লেখ নেই।",
                "$missingSources question(s) lack textbook/chapter source references.",
            )
        }

        if (findings.isEmpty()) {
            findings += AppCopy.pick(
                language,
                "সব প্রশ্ন যাচাই সম্পন্ন: কোনো পুনরাবৃত্তি নেই, MCQ বিকল্প ও উৎস-সূত্র সম্পূর্ণ।",
                "All checks passed: no duplicates, complete MCQ options, and source references present.",
            )
        }

        return QualityCheckReport(
            scorePercent = score.coerceIn(0, 100),
            findings = findings,
        )
    }
}
