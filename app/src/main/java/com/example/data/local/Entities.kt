package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.BloomLevel
import com.example.model.DifficultyLevel
import com.example.model.DocumentMode
import com.example.model.EducationLevel
import com.example.model.ExamType
import com.example.model.PageOrientation
import com.example.model.PageSizeOption
import com.example.model.PaperSet
import com.example.model.QuestionType

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val classLevel: Int,
    val nameBn: String,
    val nameEn: String,
    val category: String,
    val isCustom: Boolean = false,
)

@Entity(tableName = "textbooks")
data class TextbookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val classLevel: Int,
    val subjectName: String,
    val titleBn: String,
    val titleEn: String,
    val edition: String,
    val boardName: String,
    val sourceKind: String, // "NCTB_SAMPLE", "UPLOADED_PDF", "SCANNED_IMAGE", "MANUAL_CUSTOM"
    val localPdfPath: String = "",
    val attachmentUri: String = "",
    val totalPages: Int = 0,
    val isSampleStarter: Boolean = true,
    val lastUsedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val textbookId: Long,
    val chapterNumber: Int,
    val titleBn: String,
    val titleEn: String,
    val topicsCsv: String,
    val contentText: String,
    val pageRange: String = "",
    val isUserProvided: Boolean = false,
)

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val classLevel: Int,
    val educationLevel: String = EducationLevel.forClass(classLevel).name,
    val subjectName: String,
    val textbookName: String,
    val chapterName: String,
    val topic: String = "",
    val questionType: String = QuestionType.MCQ.name,
    val difficulty: String = DifficultyLevel.MEDIUM.name,
    val bloomLevel: String = BloomLevel.KNOWLEDGE.name,
    val examType: String = ExamType.HALF_YEARLY.name,
    val marks: Double = 1.0,
    val stemText: String,
    val optionsJoined: String = "", // Separated by "\n|||\n"
    val creativePartsJson: String = "", // Serialized JSON array of CreativeSubQuestion
    val correctAnswer: String = "",
    val explanation: String = "",
    val sourceReference: String = "",
    val collectionName: String = "General",
    val isAiGenerated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "question_papers")
data class QuestionPaperEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val institutionName: String,
    val institutionLogoUri: String = "",
    val examName: String,
    val boardName: String,
    val classLevel: Int,
    val subjectName: String,
    val academicYear: String,
    val examDate: String,
    val durationText: String,
    val targetTotalMarks: Double,
    val paperLanguageCode: String = "bn",
    val showStudentFields: Boolean = true,
    val documentMode: String = DocumentMode.QUESTION_PAPER.name,
    val paperSet: String = PaperSet.SET_A.name,
    val pageSize: String = PageSizeOption.A4.name,
    val orientation: String = PageOrientation.PORTRAIT.name,
    val fontSizeSp: Int = 11,
    val lineSpacingMultiplier: Float = 1.35f,
    val marginDp: Int = 36,
    val showMarksPerQuestion: Boolean = true,
    val headerNote: String = "",
    val footerNote: String = "",
    val questionIdsCsv: String = "",
    val customMarksMap: String = "", // "id1:2.0,id2:10.0"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val classLevel: Int = 0,
    val subjectName: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
