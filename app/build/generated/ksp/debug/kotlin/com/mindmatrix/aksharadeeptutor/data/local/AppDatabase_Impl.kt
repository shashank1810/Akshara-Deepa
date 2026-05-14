package com.mindmatrix.aksharadeeptutor.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.mindmatrix.aksharadeeptutor.`data`.local.dao.ChapterDao
import com.mindmatrix.aksharadeeptutor.`data`.local.dao.ChapterDao_Impl
import com.mindmatrix.aksharadeeptutor.`data`.local.dao.QuestionDao
import com.mindmatrix.aksharadeeptutor.`data`.local.dao.QuestionDao_Impl
import com.mindmatrix.aksharadeeptutor.`data`.local.dao.QuizResultDao
import com.mindmatrix.aksharadeeptutor.`data`.local.dao.QuizResultDao_Impl
import com.mindmatrix.aksharadeeptutor.`data`.local.dao.SubjectDao
import com.mindmatrix.aksharadeeptutor.`data`.local.dao.SubjectDao_Impl
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppDatabase_Impl : AppDatabase() {
  private val _subjectDao: Lazy<SubjectDao> = lazy {
    SubjectDao_Impl(this)
  }

  private val _chapterDao: Lazy<ChapterDao> = lazy {
    ChapterDao_Impl(this)
  }

  private val _questionDao: Lazy<QuestionDao> = lazy {
    QuestionDao_Impl(this)
  }

  private val _quizResultDao: Lazy<QuizResultDao> = lazy {
    QuizResultDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "59ace582ed8dcb07a822f733c1ea5549", "00e66092bec4e1962c417a481db4d4c8") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `subjects` (`id` INTEGER NOT NULL, `name` TEXT NOT NULL, `icon_emoji` TEXT NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `units` (`id` INTEGER NOT NULL, `subject_id` INTEGER NOT NULL, `name` TEXT NOT NULL, `order_index` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`subject_id`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_units_subject_id` ON `units` (`subject_id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `chapters` (`id` INTEGER NOT NULL, `unit_id` INTEGER NOT NULL, `subject_id` INTEGER NOT NULL, `name` TEXT NOT NULL, `is_completed` INTEGER NOT NULL, `order_index` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`unit_id`) REFERENCES `units`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`subject_id`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_chapters_unit_id` ON `chapters` (`unit_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_chapters_subject_id` ON `chapters` (`subject_id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `questions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `chapter_id` INTEGER NOT NULL, `question_text` TEXT NOT NULL, `option_a` TEXT NOT NULL, `option_b` TEXT NOT NULL, `option_c` TEXT NOT NULL, `option_d` TEXT NOT NULL, `correct_option_index` INTEGER NOT NULL, `explanation` TEXT NOT NULL, FOREIGN KEY(`chapter_id`) REFERENCES `chapters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_questions_chapter_id` ON `questions` (`chapter_id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `quiz_results` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `chapter_id` INTEGER NOT NULL, `subject_id` INTEGER NOT NULL, `score` INTEGER NOT NULL, `total_questions` INTEGER NOT NULL, `time_taken_ms` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, FOREIGN KEY(`chapter_id`) REFERENCES `chapters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`subject_id`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_quiz_results_chapter_id` ON `quiz_results` (`chapter_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_quiz_results_subject_id` ON `quiz_results` (`subject_id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '59ace582ed8dcb07a822f733c1ea5549')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `subjects`")
        connection.execSQL("DROP TABLE IF EXISTS `units`")
        connection.execSQL("DROP TABLE IF EXISTS `chapters`")
        connection.execSQL("DROP TABLE IF EXISTS `questions`")
        connection.execSQL("DROP TABLE IF EXISTS `quiz_results`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsSubjects: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSubjects.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSubjects.put("icon_emoji", TableInfo.Column("icon_emoji", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSubjects: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSubjects: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSubjects: TableInfo = TableInfo("subjects", _columnsSubjects, _foreignKeysSubjects,
            _indicesSubjects)
        val _existingSubjects: TableInfo = read(connection, "subjects")
        if (!_infoSubjects.equals(_existingSubjects)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |subjects(com.mindmatrix.aksharadeeptutor.data.local.entity.SubjectEntity).
              | Expected:
              |""".trimMargin() + _infoSubjects + """
              |
              | Found:
              |""".trimMargin() + _existingSubjects)
        }
        val _columnsUnits: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsUnits.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUnits.put("subject_id", TableInfo.Column("subject_id", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUnits.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUnits.put("order_index", TableInfo.Column("order_index", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysUnits: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysUnits.add(TableInfo.ForeignKey("subjects", "CASCADE", "NO ACTION",
            listOf("subject_id"), listOf("id")))
        val _indicesUnits: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesUnits.add(TableInfo.Index("index_units_subject_id", false, listOf("subject_id"),
            listOf("ASC")))
        val _infoUnits: TableInfo = TableInfo("units", _columnsUnits, _foreignKeysUnits,
            _indicesUnits)
        val _existingUnits: TableInfo = read(connection, "units")
        if (!_infoUnits.equals(_existingUnits)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |units(com.mindmatrix.aksharadeeptutor.data.local.entity.UnitEntity).
              | Expected:
              |""".trimMargin() + _infoUnits + """
              |
              | Found:
              |""".trimMargin() + _existingUnits)
        }
        val _columnsChapters: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsChapters.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsChapters.put("unit_id", TableInfo.Column("unit_id", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsChapters.put("subject_id", TableInfo.Column("subject_id", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsChapters.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsChapters.put("is_completed", TableInfo.Column("is_completed", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsChapters.put("order_index", TableInfo.Column("order_index", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysChapters: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysChapters.add(TableInfo.ForeignKey("units", "CASCADE", "NO ACTION",
            listOf("unit_id"), listOf("id")))
        _foreignKeysChapters.add(TableInfo.ForeignKey("subjects", "CASCADE", "NO ACTION",
            listOf("subject_id"), listOf("id")))
        val _indicesChapters: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesChapters.add(TableInfo.Index("index_chapters_unit_id", false, listOf("unit_id"),
            listOf("ASC")))
        _indicesChapters.add(TableInfo.Index("index_chapters_subject_id", false,
            listOf("subject_id"), listOf("ASC")))
        val _infoChapters: TableInfo = TableInfo("chapters", _columnsChapters, _foreignKeysChapters,
            _indicesChapters)
        val _existingChapters: TableInfo = read(connection, "chapters")
        if (!_infoChapters.equals(_existingChapters)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |chapters(com.mindmatrix.aksharadeeptutor.data.local.entity.ChapterEntity).
              | Expected:
              |""".trimMargin() + _infoChapters + """
              |
              | Found:
              |""".trimMargin() + _existingChapters)
        }
        val _columnsQuestions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsQuestions.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsQuestions.put("chapter_id", TableInfo.Column("chapter_id", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsQuestions.put("question_text", TableInfo.Column("question_text", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsQuestions.put("option_a", TableInfo.Column("option_a", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsQuestions.put("option_b", TableInfo.Column("option_b", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsQuestions.put("option_c", TableInfo.Column("option_c", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsQuestions.put("option_d", TableInfo.Column("option_d", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsQuestions.put("correct_option_index", TableInfo.Column("correct_option_index",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsQuestions.put("explanation", TableInfo.Column("explanation", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysQuestions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysQuestions.add(TableInfo.ForeignKey("chapters", "CASCADE", "NO ACTION",
            listOf("chapter_id"), listOf("id")))
        val _indicesQuestions: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesQuestions.add(TableInfo.Index("index_questions_chapter_id", false,
            listOf("chapter_id"), listOf("ASC")))
        val _infoQuestions: TableInfo = TableInfo("questions", _columnsQuestions,
            _foreignKeysQuestions, _indicesQuestions)
        val _existingQuestions: TableInfo = read(connection, "questions")
        if (!_infoQuestions.equals(_existingQuestions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |questions(com.mindmatrix.aksharadeeptutor.data.local.entity.QuestionEntity).
              | Expected:
              |""".trimMargin() + _infoQuestions + """
              |
              | Found:
              |""".trimMargin() + _existingQuestions)
        }
        val _columnsQuizResults: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsQuizResults.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsQuizResults.put("chapter_id", TableInfo.Column("chapter_id", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsQuizResults.put("subject_id", TableInfo.Column("subject_id", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsQuizResults.put("score", TableInfo.Column("score", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsQuizResults.put("total_questions", TableInfo.Column("total_questions", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsQuizResults.put("time_taken_ms", TableInfo.Column("time_taken_ms", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsQuizResults.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysQuizResults: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysQuizResults.add(TableInfo.ForeignKey("chapters", "CASCADE", "NO ACTION",
            listOf("chapter_id"), listOf("id")))
        _foreignKeysQuizResults.add(TableInfo.ForeignKey("subjects", "CASCADE", "NO ACTION",
            listOf("subject_id"), listOf("id")))
        val _indicesQuizResults: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesQuizResults.add(TableInfo.Index("index_quiz_results_chapter_id", false,
            listOf("chapter_id"), listOf("ASC")))
        _indicesQuizResults.add(TableInfo.Index("index_quiz_results_subject_id", false,
            listOf("subject_id"), listOf("ASC")))
        val _infoQuizResults: TableInfo = TableInfo("quiz_results", _columnsQuizResults,
            _foreignKeysQuizResults, _indicesQuizResults)
        val _existingQuizResults: TableInfo = read(connection, "quiz_results")
        if (!_infoQuizResults.equals(_existingQuizResults)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |quiz_results(com.mindmatrix.aksharadeeptutor.data.local.entity.QuizResultEntity).
              | Expected:
              |""".trimMargin() + _infoQuizResults + """
              |
              | Found:
              |""".trimMargin() + _existingQuizResults)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "subjects", "units", "chapters",
        "questions", "quiz_results")
  }

  public override fun clearAllTables() {
    super.performClear(true, "subjects", "units", "chapters", "questions", "quiz_results")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(SubjectDao::class, SubjectDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ChapterDao::class, ChapterDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(QuestionDao::class, QuestionDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(QuizResultDao::class, QuizResultDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun subjectDao(): SubjectDao = _subjectDao.value

  public override fun chapterDao(): ChapterDao = _chapterDao.value

  public override fun questionDao(): QuestionDao = _questionDao.value

  public override fun quizResultDao(): QuizResultDao = _quizResultDao.value
}
