package com.mindmatrix.aksharadeeptutor.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mindmatrix.aksharadeeptutor.data.local.dao.ChapterDao
import com.mindmatrix.aksharadeeptutor.data.local.dao.QuestionDao
import com.mindmatrix.aksharadeeptutor.data.local.dao.QuizResultDao
import com.mindmatrix.aksharadeeptutor.data.local.dao.SubjectDao
import com.mindmatrix.aksharadeeptutor.data.local.entity.ChapterEntity
import com.mindmatrix.aksharadeeptutor.data.local.entity.QuestionEntity
import com.mindmatrix.aksharadeeptutor.data.local.entity.QuizResultEntity
import com.mindmatrix.aksharadeeptutor.data.local.entity.SubjectEntity
import com.mindmatrix.aksharadeeptutor.data.local.entity.UnitEntity
import com.mindmatrix.aksharadeeptutor.data.seeder.DatabaseSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        SubjectEntity::class,
        UnitEntity::class,
        ChapterEntity::class,
        QuestionEntity::class,
        QuizResultEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun subjectDao(): SubjectDao
    abstract fun chapterDao(): ChapterDao
    abstract fun questionDao(): QuestionDao
    abstract fun quizResultDao(): QuizResultDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "akshara_deep_tutor.db"
            )
                .addCallback(SeedDatabaseCallback(context))
                .fallbackToDestructiveMigration()
                .build()
        }

        /**
         * RoomDatabase.Callback that seeds the database on first creation.
         * This ensures all syllabus and question data is available offline
         * from the very first launch.
         */
        private class SeedDatabaseCallback(
            private val context: Context
        ) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        DatabaseSeeder.seed(context, database)
                    }
                }
            }
        }
    }
}
