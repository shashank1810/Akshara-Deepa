package com.mindmatrix.aksharadeeptutor.data.seeder

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mindmatrix.aksharadeeptutor.data.local.AppDatabase
import com.mindmatrix.aksharadeeptutor.data.local.entity.ChapterEntity
import com.mindmatrix.aksharadeeptutor.data.local.entity.QuestionEntity
import com.mindmatrix.aksharadeeptutor.data.local.entity.SubjectEntity
import com.mindmatrix.aksharadeeptutor.data.local.entity.UnitEntity

/**
 * Seeds the Room database from local JSON assets on first launch.
 * Reads syllabus.json and questions.json from the assets folder,
 * parses them with Gson, and inserts all entities inside a transaction.
 */
object DatabaseSeeder {

    private const val TAG = "DatabaseSeeder"

    suspend fun seed(context: Context, database: AppDatabase) {
        try {
            seedSyllabus(context, database)
            seedQuestions(context, database)
            Log.d(TAG, "Database seeding completed successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error seeding database", e)
        }
    }

    private suspend fun seedSyllabus(context: Context, database: AppDatabase) {
        val json = context.assets.open("syllabus.json")
            .bufferedReader()
            .use { it.readText() }

        val gson = Gson()
        val type = object : TypeToken<List<SyllabusJson>>() {}.type
        val syllabusData: List<SyllabusJson> = gson.fromJson(json, type)

        val subjects = mutableListOf<SubjectEntity>()
        val units = mutableListOf<UnitEntity>()
        val chapters = mutableListOf<ChapterEntity>()

        for (subject in syllabusData) {
            subjects.add(
                SubjectEntity(
                    id = subject.id,
                    name = subject.name,
                    iconEmoji = subject.iconEmoji
                )
            )
            for (unit in subject.units) {
                units.add(
                    UnitEntity(
                        id = unit.id,
                        subjectId = subject.id,
                        name = unit.name,
                        orderIndex = unit.orderIndex
                    )
                )
                for (chapter in unit.chapters) {
                    chapters.add(
                        ChapterEntity(
                            id = chapter.id,
                            unitId = unit.id,
                            subjectId = subject.id,
                            name = chapter.name,
                            isCompleted = false,
                            orderIndex = chapter.orderIndex
                        )
                    )
                }
            }
        }

        database.subjectDao().insertAll(subjects)
        database.chapterDao().insertAllUnits(units)
        database.chapterDao().insertAllChapters(chapters)

        Log.d(TAG, "Seeded ${subjects.size} subjects, ${units.size} units, ${chapters.size} chapters")
    }

    private suspend fun seedQuestions(context: Context, database: AppDatabase) {
        val json = context.assets.open("questions.json")
            .bufferedReader()
            .use { it.readText() }

        val gson = Gson()
        val type = object : TypeToken<List<QuestionJson>>() {}.type
        val questionsData: List<QuestionJson> = gson.fromJson(json, type)

        val questions = questionsData.map { q ->
            QuestionEntity(
                chapterId = q.chapterId,
                questionText = q.questionText,
                optionA = q.options[0],
                optionB = q.options[1],
                optionC = q.options[2],
                optionD = q.options[3],
                correctOptionIndex = q.correctOptionIndex,
                explanation = q.explanation
            )
        }

        database.questionDao().insertAll(questions)
        Log.d(TAG, "Seeded ${questions.size} questions")
    }

    // --- JSON data classes for parsing ---

    data class SyllabusJson(
        val id: Int,
        val name: String,
        val iconEmoji: String,
        val units: List<UnitJson>
    )

    data class UnitJson(
        val id: Int,
        val name: String,
        val orderIndex: Int,
        val chapters: List<ChapterJson>
    )

    data class ChapterJson(
        val id: Int,
        val name: String,
        val orderIndex: Int
    )

    data class QuestionJson(
        val chapterId: Int,
        val questionText: String,
        val options: List<String>,
        val correctOptionIndex: Int,
        val explanation: String
    )
}
