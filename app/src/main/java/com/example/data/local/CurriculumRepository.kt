package com.example.data.local

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.model.BloomLevel
import com.example.model.DifficultyLevel
import com.example.model.EducationLevel
import com.example.model.ExamType
import com.example.model.GeneratedQuestionDraft
import com.example.model.PaperSet
import com.example.model.QuestionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class CurriculumRepository(private val db: AppDatabase) {

    val subjects: Flow<List<SubjectEntity>> = db.subjectDao().observeAll()
    val textbooks: Flow<List<TextbookEntity>> = db.textbookDao().observeAll()
    val chapters: Flow<List<ChapterEntity>> = db.chapterDao().observeAll()
    val questions: Flow<List<QuestionEntity>> = db.questionDao().observeAll()
    val papers: Flow<List<QuestionPaperEntity>> = db.questionPaperDao().observeAll()
    val collections: Flow<List<CollectionEntity>> = db.collectionDao().observeAll()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        CurriculumSeeder.seedIfEmpty(db)
    }

    suspend fun addSubject(
        classLevel: Int,
        nameBn: String,
        nameEn: String,
        category: String,
    ): Long = withContext(Dispatchers.IO) {
        db.subjectDao().insert(
            SubjectEntity(
                classLevel = classLevel,
                nameBn = nameBn.trim(),
                nameEn = nameEn.trim().ifBlank { nameBn.trim() },
                category = category.trim().ifBlank { "Custom" },
                isCustom = true,
            )
        )
    }

    suspend fun addTextbook(textbook: TextbookEntity): Long = withContext(Dispatchers.IO) {
        db.textbookDao().insert(textbook)
    }

    suspend fun updateTextbook(textbook: TextbookEntity) = withContext(Dispatchers.IO) {
        db.textbookDao().update(textbook)
    }

    suspend fun deleteTextbook(textbook: TextbookEntity) = withContext(Dispatchers.IO) {
        db.textbookDao().delete(textbook)
    }

    suspend fun touchTextbookUsed(id: Long) = withContext(Dispatchers.IO) {
        db.textbookDao().touchLastUsed(id)
    }

    suspend fun addChapter(chapter: ChapterEntity): Long = withContext(Dispatchers.IO) {
        db.chapterDao().insert(chapter)
    }

    suspend fun updateChapter(chapter: ChapterEntity) = withContext(Dispatchers.IO) {
        db.chapterDao().update(chapter)
    }

    suspend fun deleteChapter(chapter: ChapterEntity) = withContext(Dispatchers.IO) {
        db.chapterDao().delete(chapter)
    }

    suspend fun saveQuestion(question: QuestionEntity): Long = withContext(Dispatchers.IO) {
        db.questionDao().insert(question)
    }

    suspend fun saveDraftsToBank(
        drafts: List<GeneratedQuestionDraft>,
        collectionName: String,
        examType: ExamType,
    ): List<Long> = withContext(Dispatchers.IO) {
        val entities = drafts.map { draft ->
            QuestionEntity(
                classLevel = draft.classLevel,
                educationLevel = EducationLevel.forClass(draft.classLevel).name,
                subjectName = draft.subjectName,
                textbookName = draft.textbookName,
                chapterName = draft.chapterName,
                topic = draft.topic,
                questionType = draft.questionType.name,
                difficulty = draft.difficulty.name,
                bloomLevel = draft.bloomLevel.name,
                examType = examType.name,
                marks = draft.marks,
                stemText = draft.stemText,
                optionsJoined = QuestionSerialization.encodeOptions(draft.options),
                creativePartsJson = QuestionSerialization.encodeCreativeParts(draft.creativeParts),
                correctAnswer = draft.correctAnswer,
                explanation = draft.explanation,
                sourceReference = draft.sourceReference,
                collectionName = collectionName.ifBlank { "General" },
                isAiGenerated = draft.isAiSample,
            )
        }
        db.questionDao().insertAll(entities)
    }

    suspend fun deleteQuestion(question: QuestionEntity) = withContext(Dispatchers.IO) {
        db.questionDao().delete(question)
    }

    suspend fun duplicateQuestion(question: QuestionEntity): Long = withContext(Dispatchers.IO) {
        db.questionDao().insert(
            question.copy(
                id = 0L,
                stemText = "${question.stemText} (Copy)",
                createdAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun savePaper(paper: QuestionPaperEntity): Long = withContext(Dispatchers.IO) {
        db.questionPaperDao().insert(paper.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deletePaper(paper: QuestionPaperEntity) = withContext(Dispatchers.IO) {
        db.questionPaperDao().delete(paper)
    }

    suspend fun duplicatePaperAsSet(paper: QuestionPaperEntity, targetSet: PaperSet): Long =
        withContext(Dispatchers.IO) {
            val ids = QuestionSerialization.decodeQuestionIds(paper.questionIdsCsv).shuffled()
            db.questionPaperDao().insert(
                paper.copy(
                    id = 0L,
                    title = "${paper.title} (${targetSet.en})",
                    paperSet = targetSet.name,
                    questionIdsCsv = QuestionSerialization.encodeQuestionIds(ids),
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                )
            )
        }

    suspend fun addCollection(name: String, description: String, classLevel: Int, subjectName: String): Long =
        withContext(Dispatchers.IO) {
            db.collectionDao().insert(
                CollectionEntity(
                    name = name.trim(),
                    description = description.trim(),
                    classLevel = classLevel,
                    subjectName = subjectName,
                )
            )
        }

    suspend fun deleteCollection(collection: CollectionEntity) = withContext(Dispatchers.IO) {
        db.collectionDao().delete(collection)
    }

    suspend fun exportQuestionsToCsvUri(context: Context, items: List<QuestionEntity>): Uri =
        withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "exports").apply { mkdirs() }
            val file = File(dir, "question_bank_${System.currentTimeMillis()}.csv")
            val sb = StringBuilder()
            sb.appendLine("Class,Subject,Chapter,Topic,Type,Difficulty,Marks,Question,Options,Answer,Explanation,Source")
            items.forEach { q ->
                fun esc(s: String) = "\"" + s.replace("\"", "\"\"").replace("\n", " ") + "\""
                sb.appendLine(
                    listOf(
                        q.classLevel.toString(),
                        esc(q.subjectName),
                        esc(q.chapterName),
                        esc(q.topic),
                        esc(q.questionType),
                        esc(q.difficulty),
                        q.marks.toString(),
                        esc(q.stemText),
                        esc(QuestionSerialization.decodeOptions(q.optionsJoined).joinToString(" | ")),
                        esc(q.correctAnswer),
                        esc(q.explanation),
                        esc(q.sourceReference),
                    ).joinToString(",")
                )
            }
            file.writeText(sb.toString(), Charsets.UTF_8)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }

    suspend fun exportQuestionsToJsonUri(context: Context, items: List<QuestionEntity>): Uri =
        withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "exports").apply { mkdirs() }
            val file = File(dir, "question_bank_${System.currentTimeMillis()}.json")
            val arr = JSONArray()
            items.forEach { q ->
                arr.put(
                    JSONObject().apply {
                        put("classLevel", q.classLevel)
                        put("subjectName", q.subjectName)
                        put("textbookName", q.textbookName)
                        put("chapterName", q.chapterName)
                        put("topic", q.topic)
                        put("questionType", q.questionType)
                        put("difficulty", q.difficulty)
                        put("bloomLevel", q.bloomLevel)
                        put("marks", q.marks)
                        put("stemText", q.stemText)
                        put("options", JSONArray(QuestionSerialization.decodeOptions(q.optionsJoined)))
                        put("creativePartsJson", q.creativePartsJson)
                        put("correctAnswer", q.correctAnswer)
                        put("explanation", q.explanation)
                        put("sourceReference", q.sourceReference)
                        put("collectionName", q.collectionName)
                    }
                )
            }
            file.writeText(arr.toString(2), Charsets.UTF_8)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }

    suspend fun importQuestionsFromJsonText(jsonText: String): Int = withContext(Dispatchers.IO) {
        val arr = JSONArray(jsonText.trim())
        val imported = mutableListOf<QuestionEntity>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val optsArr = obj.optJSONArray("options")
            val opts = if (optsArr != null) {
                (0 until optsArr.length()).map { optsArr.getString(it) }
            } else emptyList()
            val cls = obj.optInt("classLevel", 9).coerceIn(1, 12)
            imported += QuestionEntity(
                classLevel = cls,
                educationLevel = EducationLevel.forClass(cls).name,
                subjectName = obj.optString("subjectName", "বাংলা"),
                textbookName = obj.optString("textbookName", "Imported Resource"),
                chapterName = obj.optString("chapterName", "Chapter 1"),
                topic = obj.optString("topic", ""),
                questionType = QuestionType.entries.firstOrNull {
                    it.name == obj.optString("questionType")
                }?.name ?: QuestionType.SHORT_ANSWER.name,
                difficulty = DifficultyLevel.entries.firstOrNull {
                    it.name == obj.optString("difficulty")
                }?.name ?: DifficultyLevel.MEDIUM.name,
                bloomLevel = BloomLevel.entries.firstOrNull {
                    it.name == obj.optString("bloomLevel")
                }?.name ?: BloomLevel.KNOWLEDGE.name,
                marks = obj.optDouble("marks", 2.0),
                stemText = obj.optString("stemText", ""),
                optionsJoined = QuestionSerialization.encodeOptions(opts),
                creativePartsJson = obj.optString("creativePartsJson", ""),
                correctAnswer = obj.optString("correctAnswer", ""),
                explanation = obj.optString("explanation", ""),
                sourceReference = obj.optString("sourceReference", "Imported JSON"),
                collectionName = obj.optString("collectionName", "Imported"),
                isAiGenerated = false,
            )
        }
        if (imported.isNotEmpty()) {
            db.questionDao().insertAll(imported)
        }
        imported.size
    }
}
