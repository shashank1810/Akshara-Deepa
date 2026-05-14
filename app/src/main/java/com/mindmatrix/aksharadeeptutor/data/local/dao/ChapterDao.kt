package com.mindmatrix.aksharadeeptutor.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mindmatrix.aksharadeeptutor.data.local.entity.ChapterEntity
import com.mindmatrix.aksharadeeptutor.data.local.entity.UnitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {

    @Query("SELECT * FROM units WHERE subject_id = :subjectId ORDER BY order_index ASC")
    fun getUnitsBySubject(subjectId: Int): Flow<List<UnitEntity>>

    @Query("SELECT * FROM chapters WHERE unit_id = :unitId ORDER BY order_index ASC")
    fun getChaptersByUnit(unitId: Int): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE subject_id = :subjectId ORDER BY order_index ASC")
    fun getChaptersBySubject(subjectId: Int): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE id = :chapterId")
    suspend fun getChapterById(chapterId: Int): ChapterEntity?

    @Query("UPDATE chapters SET is_completed = :isCompleted WHERE id = :chapterId")
    suspend fun toggleChapterCompleted(chapterId: Int, isCompleted: Boolean)

    /**
     * Progress Velocity: completion percentage per subject.
     * Returns a Float between 0.0 and 100.0.
     */
    @Query(
        """
        SELECT CASE 
            WHEN COUNT(c.id) = 0 THEN 0.0
            ELSE (CAST(SUM(CASE WHEN c.is_completed = 1 THEN 1 ELSE 0 END) AS FLOAT) 
                  / COUNT(c.id)) * 100.0
        END
        FROM chapters c
        WHERE c.subject_id = :subjectId
        """
    )
    fun getProgressVelocity(subjectId: Int): Flow<Float>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllUnits(units: List<UnitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllChapters(chapters: List<ChapterEntity>)

    @Query("SELECT COUNT(*) FROM chapters WHERE subject_id = :subjectId")
    suspend fun getChapterCountForSubject(subjectId: Int): Int

    @Query("SELECT COUNT(*) FROM chapters WHERE subject_id = :subjectId AND is_completed = 1")
    suspend fun getCompletedChapterCountForSubject(subjectId: Int): Int
}
