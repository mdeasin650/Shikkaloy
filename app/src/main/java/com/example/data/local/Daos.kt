package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY classLevel ASC, id ASC")
    fun observeAll(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE classLevel = :classLevel ORDER BY id ASC")
    fun observeByClass(classLevel: Int): Flow<List<SubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subject: SubjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(subjects: List<SubjectEntity>)

    @Query("SELECT COUNT(*) FROM subjects")
    suspend fun count(): Int
}

@Dao
interface TextbookDao {
    @Query("SELECT * FROM textbooks ORDER BY lastUsedAt DESC, classLevel ASC")
    fun observeAll(): Flow<List<TextbookEntity>>

    @Query("SELECT * FROM textbooks WHERE id = :id")
    suspend fun getById(id: Long): TextbookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(textbook: TextbookEntity): Long

    @Update
    suspend fun update(textbook: TextbookEntity)

    @Delete
    suspend fun delete(textbook: TextbookEntity)

    @Query("UPDATE textbooks SET lastUsedAt = :timestamp WHERE id = :id")
    suspend fun touchLastUsed(id: Long, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM textbooks")
    suspend fun count(): Int
}

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters ORDER BY textbookId ASC, chapterNumber ASC")
    fun observeAll(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE textbookId = :textbookId ORDER BY chapterNumber ASC")
    fun observeByTextbook(textbookId: Long): Flow<List<ChapterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chapter: ChapterEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(chapters: List<ChapterEntity>)

    @Update
    suspend fun update(chapter: ChapterEntity)

    @Delete
    suspend fun delete(chapter: ChapterEntity)
}

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<QuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(question: QuestionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuestionEntity>): List<Long>

    @Update
    suspend fun update(question: QuestionEntity)

    @Delete
    suspend fun delete(question: QuestionEntity)

    @Query("DELETE FROM questions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun count(): Int
}

@Dao
interface QuestionPaperDao {
    @Query("SELECT * FROM question_papers ORDER BY updatedAt DESC, id DESC")
    fun observeAll(): Flow<List<QuestionPaperEntity>>

    @Query("SELECT * FROM question_papers WHERE id = :id")
    suspend fun getById(id: Long): QuestionPaperEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(paper: QuestionPaperEntity): Long

    @Update
    suspend fun update(paper: QuestionPaperEntity)

    @Delete
    suspend fun delete(paper: QuestionPaperEntity)

    @Query("SELECT COUNT(*) FROM question_papers")
    suspend fun count(): Int
}

@Dao
interface CollectionDao {
    @Query("SELECT * FROM collections ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CollectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(collection: CollectionEntity): Long

    @Delete
    suspend fun delete(collection: CollectionEntity)

    @Query("SELECT COUNT(*) FROM collections")
    suspend fun count(): Int
}
