package com.mindmatrix.aksharadeeptutor.`data`.local.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.mindmatrix.aksharadeeptutor.`data`.local.entity.QuestionEntity
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class QuestionDao_Impl(
  __db: RoomDatabase,
) : QuestionDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfQuestionEntity: EntityInsertAdapter<QuestionEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfQuestionEntity = object : EntityInsertAdapter<QuestionEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `questions` (`id`,`chapter_id`,`question_text`,`option_a`,`option_b`,`option_c`,`option_d`,`correct_option_index`,`explanation`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: QuestionEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindLong(2, entity.chapterId.toLong())
        statement.bindText(3, entity.questionText)
        statement.bindText(4, entity.optionA)
        statement.bindText(5, entity.optionB)
        statement.bindText(6, entity.optionC)
        statement.bindText(7, entity.optionD)
        statement.bindLong(8, entity.correctOptionIndex.toLong())
        statement.bindText(9, entity.explanation)
      }
    }
  }

  public override suspend fun insertAll(questions: List<QuestionEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfQuestionEntity.insert(_connection, questions)
  }

  public override suspend fun getRandomQuestions(chapterId: Int, limit: Int): List<QuestionEntity> {
    val _sql: String = "SELECT * FROM questions WHERE chapter_id = ? ORDER BY RANDOM() LIMIT ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, chapterId.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, limit.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfChapterId: Int = getColumnIndexOrThrow(_stmt, "chapter_id")
        val _columnIndexOfQuestionText: Int = getColumnIndexOrThrow(_stmt, "question_text")
        val _columnIndexOfOptionA: Int = getColumnIndexOrThrow(_stmt, "option_a")
        val _columnIndexOfOptionB: Int = getColumnIndexOrThrow(_stmt, "option_b")
        val _columnIndexOfOptionC: Int = getColumnIndexOrThrow(_stmt, "option_c")
        val _columnIndexOfOptionD: Int = getColumnIndexOrThrow(_stmt, "option_d")
        val _columnIndexOfCorrectOptionIndex: Int = getColumnIndexOrThrow(_stmt,
            "correct_option_index")
        val _columnIndexOfExplanation: Int = getColumnIndexOrThrow(_stmt, "explanation")
        val _result: MutableList<QuestionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: QuestionEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpChapterId: Int
          _tmpChapterId = _stmt.getLong(_columnIndexOfChapterId).toInt()
          val _tmpQuestionText: String
          _tmpQuestionText = _stmt.getText(_columnIndexOfQuestionText)
          val _tmpOptionA: String
          _tmpOptionA = _stmt.getText(_columnIndexOfOptionA)
          val _tmpOptionB: String
          _tmpOptionB = _stmt.getText(_columnIndexOfOptionB)
          val _tmpOptionC: String
          _tmpOptionC = _stmt.getText(_columnIndexOfOptionC)
          val _tmpOptionD: String
          _tmpOptionD = _stmt.getText(_columnIndexOfOptionD)
          val _tmpCorrectOptionIndex: Int
          _tmpCorrectOptionIndex = _stmt.getLong(_columnIndexOfCorrectOptionIndex).toInt()
          val _tmpExplanation: String
          _tmpExplanation = _stmt.getText(_columnIndexOfExplanation)
          _item =
              QuestionEntity(_tmpId,_tmpChapterId,_tmpQuestionText,_tmpOptionA,_tmpOptionB,_tmpOptionC,_tmpOptionD,_tmpCorrectOptionIndex,_tmpExplanation)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getQuestionsByIds(questionIds: List<Int>): List<QuestionEntity> {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT * FROM questions WHERE id IN (")
    val _inputSize: Int = questionIds.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: Int in questionIds) {
          _stmt.bindLong(_argIndex, _item.toLong())
          _argIndex++
        }
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfChapterId: Int = getColumnIndexOrThrow(_stmt, "chapter_id")
        val _columnIndexOfQuestionText: Int = getColumnIndexOrThrow(_stmt, "question_text")
        val _columnIndexOfOptionA: Int = getColumnIndexOrThrow(_stmt, "option_a")
        val _columnIndexOfOptionB: Int = getColumnIndexOrThrow(_stmt, "option_b")
        val _columnIndexOfOptionC: Int = getColumnIndexOrThrow(_stmt, "option_c")
        val _columnIndexOfOptionD: Int = getColumnIndexOrThrow(_stmt, "option_d")
        val _columnIndexOfCorrectOptionIndex: Int = getColumnIndexOrThrow(_stmt,
            "correct_option_index")
        val _columnIndexOfExplanation: Int = getColumnIndexOrThrow(_stmt, "explanation")
        val _result: MutableList<QuestionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item_1: QuestionEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpChapterId: Int
          _tmpChapterId = _stmt.getLong(_columnIndexOfChapterId).toInt()
          val _tmpQuestionText: String
          _tmpQuestionText = _stmt.getText(_columnIndexOfQuestionText)
          val _tmpOptionA: String
          _tmpOptionA = _stmt.getText(_columnIndexOfOptionA)
          val _tmpOptionB: String
          _tmpOptionB = _stmt.getText(_columnIndexOfOptionB)
          val _tmpOptionC: String
          _tmpOptionC = _stmt.getText(_columnIndexOfOptionC)
          val _tmpOptionD: String
          _tmpOptionD = _stmt.getText(_columnIndexOfOptionD)
          val _tmpCorrectOptionIndex: Int
          _tmpCorrectOptionIndex = _stmt.getLong(_columnIndexOfCorrectOptionIndex).toInt()
          val _tmpExplanation: String
          _tmpExplanation = _stmt.getText(_columnIndexOfExplanation)
          _item_1 =
              QuestionEntity(_tmpId,_tmpChapterId,_tmpQuestionText,_tmpOptionA,_tmpOptionB,_tmpOptionC,_tmpOptionD,_tmpCorrectOptionIndex,_tmpExplanation)
          _result.add(_item_1)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getQuestionCountForChapter(chapterId: Int): Int {
    val _sql: String = "SELECT COUNT(*) FROM questions WHERE chapter_id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, chapterId.toLong())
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
