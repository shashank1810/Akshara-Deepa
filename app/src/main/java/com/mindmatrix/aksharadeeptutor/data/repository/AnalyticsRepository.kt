package com.mindmatrix.aksharadeeptutor.data.repository

import com.mindmatrix.aksharadeeptutor.data.local.dao.QuizResultDao
import com.mindmatrix.aksharadeeptutor.data.local.dao.SubjectDao
import com.mindmatrix.aksharadeeptutor.domain.model.SubjectMastery
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class AnalyticsRepository(
    private val subjectDao: SubjectDao,
    private val quizResultDao: QuizResultDao
) {
    /**
     * Gets mastery levels across all subjects for the radar chart.
     * Returns a Flow of SubjectMastery list that updates in real-time
     * as new quiz results are added.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun getSubjectMasteries(): Flow<List<SubjectMastery>> {
        return subjectDao.getAllSubjects().flatMapLatest { subjects ->
            if (subjects.isEmpty()) return@flatMapLatest flowOf(emptyList())

            val flows = subjects.map { subject ->
                quizResultDao.getAverageMastery(subject.id).map { mastery ->
                    SubjectMastery(
                        subjectId = subject.id,
                        subjectName = subject.name,
                        iconEmoji = subject.iconEmoji,
                        masteryPercentage = mastery
                    )
                }
            }
            combine(flows) { it.toList() }
        }
    }
}
