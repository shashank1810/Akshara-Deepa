package com.mindmatrix.aksharadeeptutor.data.repository

import com.mindmatrix.aksharadeeptutor.data.local.dao.ChapterDao
import com.mindmatrix.aksharadeeptutor.data.local.dao.QuestionDao
import com.mindmatrix.aksharadeeptutor.data.local.dao.SubjectDao
import com.mindmatrix.aksharadeeptutor.data.local.entity.ChapterEntity
import com.mindmatrix.aksharadeeptutor.domain.model.Chapter
import com.mindmatrix.aksharadeeptutor.domain.model.Subject
import com.mindmatrix.aksharadeeptutor.domain.model.Unit
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class SyllabusRepository(
    private val subjectDao: SubjectDao,
    private val chapterDao: ChapterDao,
    private val questionDao: QuestionDao
) {
    /**
     * Gets all subjects with their real-time progress velocity.
     */
    fun getSubjectsWithProgress(): Flow<List<Subject>> {
        return subjectDao.getAllSubjects().flatMapLatest { subjects ->
            if (subjects.isEmpty()) return@flatMapLatest flowOf(emptyList())

            val flows = subjects.map { subjectEntity ->
                chapterDao.getProgressVelocity(subjectEntity.id).map { velocity ->
                    Subject(
                        id = subjectEntity.id,
                        name = subjectEntity.name,
                        iconEmoji = subjectEntity.iconEmoji,
                        progressVelocity = velocity
                    )
                }
            }
            combine(flows) { it.toList() }
        }
    }

    /**
     * Gets units with their chapters for a specific subject.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun getUnitsWithChapters(subjectId: Int): Flow<List<Unit>> {
        return chapterDao.getUnitsBySubject(subjectId).flatMapLatest { units ->
            if (units.isEmpty()) return@flatMapLatest flowOf(emptyList())

            val flows = units.map { unitEntity ->
                chapterDao.getChaptersByUnit(unitEntity.id).map { chapters ->
                    Unit(
                        id = unitEntity.id,
                        subjectId = unitEntity.subjectId,
                        name = unitEntity.name,
                        orderIndex = unitEntity.orderIndex,
                        chapters = chapters.map { it.toDomain() }
                    )
                }
            }
            combine(flows) { it.toList() }
        }
    }

    suspend fun toggleChapter(chapterId: Int, isCompleted: Boolean) {
        chapterDao.toggleChapterCompleted(chapterId, isCompleted)
    }

    suspend fun getQuestionCountForChapter(chapterId: Int): Int {
        return questionDao.getQuestionCountForChapter(chapterId)
    }

    private fun ChapterEntity.toDomain() = Chapter(
        id = id,
        unitId = unitId,
        subjectId = subjectId,
        name = name,
        isCompleted = isCompleted,
        orderIndex = orderIndex
    )
}
