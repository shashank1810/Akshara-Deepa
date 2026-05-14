package com.mindmatrix.aksharadeeptutor.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mindmatrix.aksharadeeptutor.data.local.entity.QuizResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizResultDao {

    @Insert
    suspend fun insertResult(result: QuizResultEntity): Long

    @Query("SELECT * FROM quiz_results WHERE chapter_id = :chapterId ORDER BY timestamp DESC")
    fun getResultsByChapter(chapterId: Int): Flow<List<QuizResultEntity>>

    @Query("SELECT * FROM quiz_results WHERE subject_id = :subjectId ORDER BY timestamp DESC")
    fun getResultsBySubject(subjectId: Int): Flow<List<QuizResultEntity>>

    /**
     * Calculates the average mastery (score percentage) for a given subject.
     * Returns 0.0 if no quiz results exist for the subject.
     */
    @Query(
        """
        SELECT CASE 
            WHEN COUNT(*) = 0 THEN 0.0
            ELSE AVG((CAST(score AS FLOAT) / total_questions) * 100.0)
        END
        FROM quiz_results
        WHERE subject_id = :subjectId
        """
    )
    fun getAverageMastery(subjectId: Int): Flow<Float>

    /**
     * Gets the latest quiz result for a specific chapter.
     */
    @Query("SELECT * FROM quiz_results WHERE chapter_id = :chapterId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestResultForChapter(chapterId: Int): QuizResultEntity?

    @Query("SELECT COUNT(*) FROM quiz_results")
    suspend fun getTotalResultCount(): Int
}
