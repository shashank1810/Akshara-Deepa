package com.mindmatrix.aksharadeeptutor.data.repository

import com.mindmatrix.aksharadeeptutor.data.local.dao.ChapterDao
import com.mindmatrix.aksharadeeptutor.data.local.dao.QuestionDao
import com.mindmatrix.aksharadeeptutor.data.local.dao.QuizResultDao
import com.mindmatrix.aksharadeeptutor.data.local.entity.QuizResultEntity
import com.mindmatrix.aksharadeeptutor.domain.model.GapArea
import com.mindmatrix.aksharadeeptutor.domain.model.Question
import com.mindmatrix.aksharadeeptutor.domain.model.QuizResult

private const val MASTERY_THRESHOLD = 60f

class QuizRepository(
    private val questionDao: QuestionDao,
    private val quizResultDao: QuizResultDao,
    private val chapterDao: ChapterDao
) {
    /**
     * Fetches 5 random questions for a given chapter.
     * Returns empty list if no questions exist (empty state).
     */
    suspend fun getQuizQuestions(chapterId: Int): List<Question> {
        return questionDao.getRandomQuestions(chapterId, 5).map { entity ->
            Question(
                id = entity.id,
                chapterId = entity.chapterId,
                questionText = entity.questionText,
                options = listOf(entity.optionA, entity.optionB, entity.optionC, entity.optionD),
                correctOptionIndex = entity.correctOptionIndex,
                explanation = entity.explanation
            )
        }
    }

    /**
     * Submits a quiz result and identifies gap areas.
     * A gap area is identified when the score falls below the mastery threshold (60%).
     */
    suspend fun submitQuizResult(result: QuizResult): List<GapArea> {
        val entity = QuizResultEntity(
            chapterId = result.chapterId,
            subjectId = result.subjectId,
            score = result.score,
            totalQuestions = result.totalQuestions,
            timeTakenMs = result.timeTakenMs,
            timestamp = result.timestamp
        )
        quizResultDao.insertResult(entity)

        val gaps = mutableListOf<GapArea>()
        if (result.scorePercentage < MASTERY_THRESHOLD) {
            val chapter = chapterDao.getChapterById(result.chapterId)
            if (chapter != null) {
                gaps.add(
                    GapArea(
                        chapterId = chapter.id,
                        chapterName = chapter.name,
                        subjectName = "",
                        scorePercentage = result.scorePercentage,
                        message = "You scored ${result.scorePercentage.toInt()}% in ${chapter.name}. " +
                                "Review this chapter to strengthen your understanding."
                    )
                )
            }
        }
        return gaps
    }

    suspend fun getQuestionCount(chapterId: Int): Int {
        return questionDao.getQuestionCountForChapter(chapterId)
    }

    suspend fun getQuestionsByIds(ids: List<Int>): List<Question> {
        return questionDao.getQuestionsByIds(ids).map { entity ->
            Question(
                id = entity.id,
                chapterId = entity.chapterId,
                questionText = entity.questionText,
                options = listOf(entity.optionA, entity.optionB, entity.optionC, entity.optionD),
                correctOptionIndex = entity.correctOptionIndex,
                explanation = entity.explanation
            )
        }
    }
}
