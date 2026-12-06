package com.example.model

import com.example.core.AppCopy
import com.example.core.AppLanguage

enum class EducationLevel(val bn: String, val en: String, val classRange: IntRange) {
    PRIMARY("প্রাথমিক (১ম–৫ম)", "Primary (Class 1–5)", 1..5),
    SECONDARY("মাধ্যমিক (৬ষ্ঠ–১০ম)", "Secondary (Class 6–10)", 6..10),
    HIGHER_SECONDARY("উচ্চ মাধ্যমিক (১১শ–১২শ)", "Higher Secondary (Class 11–12)", 11..12);

    fun label(lang: AppLanguage): String = AppCopy.pick(lang, bn, en)

    companion object {
        fun forClass(classLevel: Int): EducationLevel = when (classLevel) {
            in 1..5 -> PRIMARY
            in 6..10 -> SECONDARY
            else -> HIGHER_SECONDARY
        }
    }
}

enum class EducationBoard(val bn: String, val en: String) {
    NCTB("এনসিটিবি (জাতীয় পাঠ্যক্রম)", "NCTB (National Curriculum)"),
    DHAKA("ঢাকা শিক্ষা বোর্ড", "Dhaka Board"),
    CHATTOGRAM("চট্টগ্রাম শিক্ষা বোর্ড", "Chattogram Board"),
    RAJSHAHI("রাজশাহী শিক্ষা বোর্ড", "Rajshahi Board"),
    CUMILLA("কুমিল্লা শিক্ষা বোর্ড", "Cumilla Board"),
    JASHORE("যশোর শিক্ষা বোর্ড", "Jashore Board"),
    SYLHET("সিলেট শিক্ষা বোর্ড", "Sylhet Board"),
    BARISHAL("বরিশাল শিক্ষা বোর্ড", "Barishal Board"),
    DINAJPUR("দিনাজপুর শিক্ষা বোর্ড", "Dinajpur Board"),
    MYMENSINGH("ময়মনসিংহ শিক্ষা বোর্ড", "Mymensingh Board"),
    MADRASAH("বাংলাদেশ মাদরাসা শিক্ষা বোর্ড", "Madrasah Education Board"),
    TECHNICAL("বাংলাদেশ কারিগরি শিক্ষা বোর্ড", "Technical Education Board");

    fun label(lang: AppLanguage): String = AppCopy.pick(lang, bn, en)
}

enum class QuestionType(
    val bn: String,
    val en: String,
    val defaultMarks: Double,
) {
    MCQ("বহুনির্বাচনি (MCQ)", "Multiple Choice (MCQ)", 1.0),
    SHORT_ANSWER("সংক্ষিপ্ত প্রশ্ন", "Short Answer", 2.0),
    BROAD_DESCRIPTIVE("রচনামূলক / বর্ণনামূলক", "Broad / Descriptive", 5.0),
    FILL_IN_BLANKS("শূন্যস্থান পূরণ", "Fill in the Blanks", 1.0),
    TRUE_FALSE("সত্য / মিথ্যা", "True or False", 1.0),
    MATCHING("মিলকরণ", "Matching Questions", 4.0),
    CREATIVE("সৃজনশীল প্রশ্ন (CQ)", "Creative Question (CQ)", 10.0),
    MATHEMATICAL("গাণিতিক সমস্যা", "Mathematical Problem", 4.0),
    GRAMMAR("ব্যাকরণ / Grammar", "Grammar Question", 2.0),
    COMPREHENSION("অনুচ্ছেদভিত্তিক প্রশ্ন", "Comprehension-Based", 5.0),
    PRACTICAL_APPLICATION("ব্যবহারিক ও প্রয়োগমূলক", "Practical & Application", 5.0),
    MODEL_TEST("মডেল টেস্ট প্রশ্ন", "Model Test Question", 5.0);

    fun label(lang: AppLanguage): String = AppCopy.pick(lang, bn, en)
}

enum class DifficultyLevel(val bn: String, val en: String) {
    EASY("সহজ", "Easy"),
    MEDIUM("মধ্যম", "Medium"),
    HARD("কঠিন", "Hard");

    fun label(lang: AppLanguage): String = AppCopy.pick(lang, bn, en)
}

enum class BloomLevel(val bn: String, val en: String) {
    KNOWLEDGE("ক — জ্ঞানমূলক", "Knowledge (K)"),
    COMPREHENSION("খ — অনুধাবনমূলক", "Comprehension (C)"),
    APPLICATION("গ — প্রয়োগমূলক", "Application (A)"),
    HIGHER_ORDER("ঘ — উচ্চতর দক্ষতা", "Higher-Order Thinking (H)");

    fun label(lang: AppLanguage): String = AppCopy.pick(lang, bn, en)
}

enum class ExamType(val bn: String, val en: String) {
    CLASS_TEST("শ্রেণি পরীক্ষা (CT)", "Class Test"),
    HALF_YEARLY("অর্ধবার্ষিক পরীক্ষা", "Half-Yearly Exam"),
    ANNUAL("বার্ষিক পরীক্ষা", "Annual Exam"),
    PRE_TEST("প্রাক-নির্বাচনী (Pre-Test)", "Pre-Test Exam"),
    TEST_EXAM("নির্বাচনী পরীক্ষা (Test)", "Test Exam"),
    MODEL_TEST("মডেল টেস্ট", "Model Test"),
    BOARD_PREP("বোর্ড প্রস্তুতি", "Board Preparation");

    fun label(lang: AppLanguage): String = AppCopy.pick(lang, bn, en)
}

enum class PageSizeOption(val bn: String, val en: String, val widthPt: Int, val heightPt: Int) {
    A4("A4 (২১০×২৯৭ মি.মি.)", "A4 (210×297 mm)", 595, 842),
    LEGAL("Legal (২১৬×৩৫৬ মি.মি.)", "Legal (216×356 mm)", 612, 1008);

    fun label(lang: AppLanguage): String = AppCopy.pick(lang, bn, en)
}

enum class PageOrientation(val bn: String, val en: String) {
    PORTRAIT("লম্বালম্বি (Portrait)", "Portrait"),
    LANDSCAPE("আড়াআড়ি (Landscape)", "Landscape");

    fun label(lang: AppLanguage): String = AppCopy.pick(lang, bn, en)
}

enum class DocumentMode(val bn: String, val en: String) {
    QUESTION_PAPER("শুধু প্রশ্নপত্র", "Question Paper Only"),
    ANSWER_SHEET("শুধু উত্তরপত্র", "Answer Sheet Only"),
    WITH_ANSWERS("উত্তরসহ প্রশ্নপত্র", "Question Paper with Answers");

    fun label(lang: AppLanguage): String = AppCopy.pick(lang, bn, en)
}

enum class PaperSet(val bn: String, val en: String) {
    SET_A("সেট ক (Set A)", "Set A"),
    SET_B("সেট খ (Set B)", "Set B"),
    SET_C("সেট গ (Set C)", "Set C");

    fun label(lang: AppLanguage): String = AppCopy.pick(lang, bn, en)
}

data class CreativeSubQuestion(
    val labelBn: String,
    val labelEn: String,
    val bloomLevel: BloomLevel,
    val questionText: String,
    val answerText: String,
    val marks: Double,
)

data class GeneratedQuestionDraft(
    val classLevel: Int,
    val subjectName: String,
    val textbookName: String,
    val chapterName: String,
    val topic: String,
    val questionType: QuestionType,
    val difficulty: DifficultyLevel,
    val bloomLevel: BloomLevel,
    val marks: Double,
    val stemText: String,
    val options: List<String> = emptyList(),
    val creativeParts: List<CreativeSubQuestion> = emptyList(),
    val correctAnswer: String = "",
    val explanation: String = "",
    val sourceReference: String = "",
    val isAiSample: Boolean = true,
)
