package com.mindmatrix.aksharadeeptutor.`data`.local.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.mindmatrix.aksharadeeptutor.`data`.local.entity.SubjectEntity
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class SubjectDao_Impl(
  __db: RoomDatabase,
) : SubjectDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfSubjectEntity: EntityInsertAdapter<SubjectEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfSubjectEntity = object : EntityInsertAdapter<SubjectEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `subjects` (`id`,`name`,`icon_emoji`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SubjectEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.iconEmoji)
      }
    }
  }

  public override suspend fun insertAll(subjects: List<SubjectEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSubjectEntity.insert(_connection, subjects)
  }

  public override fun getAllSubjects(): Flow<List<SubjectEntity>> {
    val _sql: String = "SELECT * FROM subjects ORDER BY id ASC"
    return createFlow(__db, false, arrayOf("subjects")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIconEmoji: Int = getColumnIndexOrThrow(_stmt, "icon_emoji")
        val _result: MutableList<SubjectEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SubjectEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIconEmoji: String
          _tmpIconEmoji = _stmt.getText(_columnIndexOfIconEmoji)
          _item = SubjectEntity(_tmpId,_tmpName,_tmpIconEmoji)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSubjectById(subjectId: Int): SubjectEntity? {
    val _sql: String = "SELECT * FROM subjects WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIconEmoji: Int = getColumnIndexOrThrow(_stmt, "icon_emoji")
        val _result: SubjectEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIconEmoji: String
          _tmpIconEmoji = _stmt.getText(_columnIndexOfIconEmoji)
          _result = SubjectEntity(_tmpId,_tmpName,_tmpIconEmoji)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM subjects"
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
