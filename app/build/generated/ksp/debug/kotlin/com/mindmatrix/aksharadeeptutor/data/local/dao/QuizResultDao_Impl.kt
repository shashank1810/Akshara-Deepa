package com.mindmatrix.aksharadeeptutor.`data`.local.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.mindmatrix.aksharadeeptutor.`data`.local.entity.QuizResultEntity
import javax.`annotation`.processing.Generated
import kotlin.Float
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class QuizResultDao_Impl(
  __db: RoomDatabase,
) : QuizResultDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfQuizResultEntity: EntityInsertAdapter<QuizResultEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfQuizResultEntity = object : EntityInsertAdapter<QuizResultEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `quiz_results` (`id`,`chapter_id`,`subject_id`,`score`,`total_questions`,`time_taken_ms`,`timestamp`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: QuizResultEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindLong(2, entity.chapterId.toLong())
        statement.bindLong(3, entity.subjectId.toLong())
        statement.bindLong(4, entity.score.toLong())
        statement.bindLong(5, entity.totalQuestions.toLong())
        statement.bindLong(6, entity.timeTakenMs)
        statement.bindLong(7, entity.timestamp)
      }
    }
  }

  public override suspend fun insertResult(result: QuizResultEntity): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfQuizResultEntity.insertAndReturnId(_connection, result)
    _result
  }

  public override fun getResultsByChapter(chapterId: Int): Flow<List<QuizResultEntity>> {
    val _sql: String = "SELECT * FROM quiz_results WHERE chapter_id = ? ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("quiz_results")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, chapterId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfChapterId: Int = getColumnIndexOrThrow(_stmt, "chapter_id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subject_id")
        val _columnIndexOfScore: Int = getColumnIndexOrThrow(_stmt, "score")
        val _columnIndexOfTotalQuestions: Int = getColumnIndexOrThrow(_stmt, "total_questions")
        val _columnIndexOfTimeTakenMs: Int = getColumnIndexOrThrow(_stmt, "time_taken_ms")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<QuizResultEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: QuizResultEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpChapterId: Int
          _tmpChapterId = _stmt.getLong(_columnIndexOfChapterId).toInt()
          val _tmpSubjectId: Int
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId).toInt()
          val _tmpScore: Int
          _tmpScore = _stmt.getLong(_columnIndexOfScore).toInt()
          val _tmpTotalQuestions: Int
          _tmpTotalQuestions = _stmt.getLong(_columnIndexOfTotalQuestions).toInt()
          val _tmpTimeTakenMs: Long
          _tmpTimeTakenMs = _stmt.getLong(_columnIndexOfTimeTakenMs)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item =
              QuizResultEntity(_tmpId,_tmpChapterId,_tmpSubjectId,_tmpScore,_tmpTotalQuestions,_tmpTimeTakenMs,_tmpTimestamp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getResultsBySubject(subjectId: Int): Flow<List<QuizResultEntity>> {
    val _sql: String = "SELECT * FROM quiz_results WHERE subject_id = ? ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("quiz_results")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfChapterId: Int = getColumnIndexOrThrow(_stmt, "chapter_id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subject_id")
        val _columnIndexOfScore: Int = getColumnIndexOrThrow(_stmt, "score")
        val _columnIndexOfTotalQuestions: Int = getColumnIndexOrThrow(_stmt, "total_questions")
        val _columnIndexOfTimeTakenMs: Int = getColumnIndexOrThrow(_stmt, "time_taken_ms")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<QuizResultEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: QuizResultEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpChapterId: Int
          _tmpChapterId = _stmt.getLong(_columnIndexOfChapterId).toInt()
          val _tmpSubjectId: Int
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId).toInt()
          val _tmpScore: Int
          _tmpScore = _stmt.getLong(_columnIndexOfScore).toInt()
          val _tmpTotalQuestions: Int
          _tmpTotalQuestions = _stmt.getLong(_columnIndexOfTotalQuestions).toInt()
          val _tmpTimeTakenMs: Long
          _tmpTimeTakenMs = _stmt.getLong(_columnIndexOfTimeTakenMs)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item =
              QuizResultEntity(_tmpId,_tmpChapterId,_tmpSubjectId,_tmpScore,_tmpTotalQuestions,_tmpTimeTakenMs,_tmpTimestamp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAverageMastery(subjectId: Int): Flow<Float> {
    val _sql: String = """
        |
        |        SELECT CASE 
        |            WHEN COUNT(*) = 0 THEN 0.0
        |            ELSE AVG((CAST(score AS FLOAT) / total_questions) * 100.0)
        |        END
        |        FROM quiz_results
        |        WHERE subject_id = ?
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("quiz_results")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId.toLong())
        val _result: Float
        if (_stmt.step()) {
          val _tmp: Float
          _tmp = _stmt.getDouble(0).toFloat()
          _result = _tmp
        } else {
          _result = 0f
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getLatestResultForChapter(chapterId: Int): QuizResultEntity? {
    val _sql: String =
        "SELECT * FROM quiz_results WHERE chapter_id = ? ORDER BY timestamp DESC LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, chapterId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfChapterId: Int = getColumnIndexOrThrow(_stmt, "chapter_id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subject_id")
        val _columnIndexOfScore: Int = getColumnIndexOrThrow(_stmt, "score")
        val _columnIndexOfTotalQuestions: Int = getColumnIndexOrThrow(_stmt, "total_questions")
        val _columnIndexOfTimeTakenMs: Int = getColumnIndexOrThrow(_stmt, "time_taken_ms")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: QuizResultEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpChapterId: Int
          _tmpChapterId = _stmt.getLong(_columnIndexOfChapterId).toInt()
          val _tmpSubjectId: Int
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId).toInt()
          val _tmpScore: Int
          _tmpScore = _stmt.getLong(_columnIndexOfScore).toInt()
          val _tmpTotalQuestions: Int
          _tmpTotalQuestions = _stmt.getLong(_columnIndexOfTotalQuestions).toInt()
          val _tmpTimeTakenMs: Long
          _tmpTimeTakenMs = _stmt.getLong(_columnIndexOfTimeTakenMs)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _result =
              QuizResultEntity(_tmpId,_tmpChapterId,_tmpSubjectId,_tmpScore,_tmpTotalQuestions,_tmpTimeTakenMs,_tmpTimestamp)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getTotalResultCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM quiz_results"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
