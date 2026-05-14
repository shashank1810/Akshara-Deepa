package com.mindmatrix.aksharadeeptutor.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapter_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("chapter_id")]
)
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "chapter_id")
    val chapterId: Int,

    @ColumnInfo(name = "question_text")
    val questionText: String,

    @ColumnInfo(name = "option_a")
    val optionA: String,

    @ColumnInfo(name = "option_b")
    val optionB: String,

    @ColumnInfo(name = "option_c")
    val optionC: String,

    @ColumnInfo(name = "option_d")
    val optionD: String,

    @ColumnInfo(name = "correct_option_index")
    val correctOptionIndex: Int,

    @ColumnInfo(name = "explanation")
    val explanation: String
)
