package com.mindmatrix.aksharadeeptutor.domain.model

data class Subject(
    val id: Int,
    val name: String,
    val iconEmoji: String,
    val progressVelocity: Float = 0f,
    val totalChapters: Int = 0,
    val completedChapters: Int = 0
)

data class Unit(
    val id: Int,
    val subjectId: Int,
    val name: String,
    val orderIndex: Int,
    val chapters: List<Chapter> = emptyList(),
    val isExpanded: Boolean = false
)

data class Chapter(
    val id: Int,
    val unitId: Int,
    val subjectId: Int,
    val name: String,
    val isCompleted: Boolean = false,
    val orderIndex: Int,
    val questionCount: Int = 0
)

data class Question(
    val id: Int,
    val chapterId: Int,
    val questionText: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)

data class QuizResult(
    val id: Int = 0,
    val chapterId: Int,
    val subjectId: Int,
    val score: Int,
    val totalQuestions: Int,
    val timeTakenMs: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val scorePercentage: Float = if (totalQuestions > 0) (score.toFloat() / totalQuestions) * 100f else 0f
)

data class SubjectMastery(
    val subjectId: Int,
    val subjectName: String,
    val iconEmoji: String,
    val masteryPercentage: Float
)

data class GapArea(
    val chapterId: Int,
    val chapterName: String,
    val subjectName: String,
    val scorePercentage: Float,
    val message: String
)
