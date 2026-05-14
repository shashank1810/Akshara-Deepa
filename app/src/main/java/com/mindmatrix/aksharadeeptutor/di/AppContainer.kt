package com.mindmatrix.aksharadeeptutor.di

import android.content.Context
import com.mindmatrix.aksharadeeptutor.data.local.AppDatabase
import com.mindmatrix.aksharadeeptutor.data.repository.AnalyticsRepository
import com.mindmatrix.aksharadeeptutor.data.repository.QuizRepository
import com.mindmatrix.aksharadeeptutor.data.repository.SyllabusRepository

/**
 * Manual dependency injection container.
 * Provides singleton instances of database, DAOs, and repositories.
 */
class AppContainer(context: Context) {

    private val database: AppDatabase = AppDatabase.getInstance(context)

    // DAOs
    private val subjectDao = database.subjectDao()
    private val chapterDao = database.chapterDao()
    private val questionDao = database.questionDao()
    private val quizResultDao = database.quizResultDao()

    // Repositories
    val syllabusRepository: SyllabusRepository by lazy {
        SyllabusRepository(subjectDao, chapterDao, questionDao)
    }

    val quizRepository: QuizRepository by lazy {
        QuizRepository(questionDao, quizResultDao, chapterDao)
    }

    val analyticsRepository: AnalyticsRepository by lazy {
        AnalyticsRepository(subjectDao, quizResultDao)
    }
}
