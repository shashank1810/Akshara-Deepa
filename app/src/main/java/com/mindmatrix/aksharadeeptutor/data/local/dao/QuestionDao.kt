package com.mindmatrix.aksharadeeptutor.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mindmatrix.aksharadeeptutor.data.local.entity.QuestionEntity

@Dao
interface QuestionDao {

    /**
     * Fetches [limit] random questions for a given chapter.
     * Uses ORDER BY RANDOM() for randomization.
     */
    @Query("SELECT * FROM questions WHERE chapter_id = :chapterId ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomQuestions(chapterId: Int, limit: Int = 5): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE id IN (:questionIds)")
    suspend fun getQuestionsByIds(questionIds: List<Int>): List<QuestionEntity>

    @Query("SELECT COUNT(*) FROM questions WHERE chapter_id = :chapterId")
    suspend fun getQuestionCountForChapter(chapterId: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuestionEntity>)
}
