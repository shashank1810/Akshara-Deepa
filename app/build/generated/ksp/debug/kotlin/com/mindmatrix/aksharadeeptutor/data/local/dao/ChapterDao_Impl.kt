package com.mindmatrix.aksharadeeptutor.`data`.local.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.mindmatrix.aksharadeeptutor.`data`.local.entity.ChapterEntity
import com.mindmatrix.aksharadeeptutor.`data`.local.entity.UnitEntity
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Float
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
public class ChapterDao_Impl(
  __db: RoomDatabase,
) : ChapterDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfUnitEntity: EntityInsertAdapter<UnitEntity>

  private val __insertAdapterOfChapterEntity: EntityInsertAdapter<ChapterEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfUnitEntity = object : EntityInsertAdapter<UnitEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `units` (`id`,`subject_id`,`name`,`order_index`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: UnitEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindLong(2, entity.subjectId.toLong())
        statement.bindText(3, entity.name)
        statement.bindLong(4, entity.orderIndex.toLong())
      }
    }
    this.__insertAdapterOfChapterEntity = object : EntityInsertAdapter<ChapterEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `chapters` (`id`,`unit_id`,`subject_id`,`name`,`is_completed`,`order_index`) VALUES (?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ChapterEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindLong(2, entity.unitId.toLong())
        statement.bindLong(3, entity.subjectId.toLong())
        statement.bindText(4, entity.name)
        val _tmp: Int = if (entity.isCompleted) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindLong(6, entity.orderIndex.toLong())
      }
    }
  }

  public override suspend fun insertAllUnits(units: List<UnitEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfUnitEntity.insert(_connection, units)
  }

  public override suspend fun insertAllChapters(chapters: List<ChapterEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfChapterEntity.insert(_connection, chapters)
  }

  public override fun getUnitsBySubject(subjectId: Int): Flow<List<UnitEntity>> {
    val _sql: String = "SELECT * FROM units WHERE subject_id = ? ORDER BY order_index ASC"
    return createFlow(__db, false, arrayOf("units")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subject_id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfOrderIndex: Int = getColumnIndexOrThrow(_stmt, "order_index")
        val _result: MutableList<UnitEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: UnitEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpSubjectId: Int
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId).toInt()
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpOrderIndex: Int
          _tmpOrderIndex = _stmt.getLong(_columnIndexOfOrderIndex).toInt()
          _item = UnitEntity(_tmpId,_tmpSubjectId,_tmpName,_tmpOrderIndex)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getChaptersByUnit(unitId: Int): Flow<List<ChapterEntity>> {
    val _sql: String = "SELECT * FROM chapters WHERE unit_id = ? ORDER BY order_index ASC"
    return createFlow(__db, false, arrayOf("chapters")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, unitId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUnitId: Int = getColumnIndexOrThrow(_stmt, "unit_id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subject_id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "is_completed")
        val _columnIndexOfOrderIndex: Int = getColumnIndexOrThrow(_stmt, "order_index")
        val _result: MutableList<ChapterEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ChapterEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpUnitId: Int
          _tmpUnitId = _stmt.getLong(_columnIndexOfUnitId).toInt()
          val _tmpSubjectId: Int
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId).toInt()
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIsCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp != 0
          val _tmpOrderIndex: Int
          _tmpOrderIndex = _stmt.getLong(_columnIndexOfOrderIndex).toInt()
          _item =
              ChapterEntity(_tmpId,_tmpUnitId,_tmpSubjectId,_tmpName,_tmpIsCompleted,_tmpOrderIndex)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getChaptersBySubject(subjectId: Int): Flow<List<ChapterEntity>> {
    val _sql: String = "SELECT * FROM chapters WHERE subject_id = ? ORDER BY order_index ASC"
    return createFlow(__db, false, arrayOf("chapters")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUnitId: Int = getColumnIndexOrThrow(_stmt, "unit_id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subject_id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "is_completed")
        val _columnIndexOfOrderIndex: Int = getColumnIndexOrThrow(_stmt, "order_index")
        val _result: MutableList<ChapterEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ChapterEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpUnitId: Int
          _tmpUnitId = _stmt.getLong(_columnIndexOfUnitId).toInt()
          val _tmpSubjectId: Int
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId).toInt()
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIsCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp != 0
          val _tmpOrderIndex: Int
          _tmpOrderIndex = _stmt.getLong(_columnIndexOfOrderIndex).toInt()
          _item =
              ChapterEntity(_tmpId,_tmpUnitId,_tmpSubjectId,_tmpName,_tmpIsCompleted,_tmpOrderIndex)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getChapterById(chapterId: Int): ChapterEntity? {
    val _sql: String = "SELECT * FROM chapters WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, chapterId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUnitId: Int = getColumnIndexOrThrow(_stmt, "unit_id")
        val _columnIndexOfSubjectId: Int = getColumnIndexOrThrow(_stmt, "subject_id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "is_completed")
        val _columnIndexOfOrderIndex: Int = getColumnIndexOrThrow(_stmt, "order_index")
        val _result: ChapterEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpUnitId: Int
          _tmpUnitId = _stmt.getLong(_columnIndexOfUnitId).toInt()
          val _tmpSubjectId: Int
          _tmpSubjectId = _stmt.getLong(_columnIndexOfSubjectId).toInt()
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIsCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp != 0
          val _tmpOrderIndex: Int
          _tmpOrderIndex = _stmt.getLong(_columnIndexOfOrderIndex).toInt()
          _result =
              ChapterEntity(_tmpId,_tmpUnitId,_tmpSubjectId,_tmpName,_tmpIsCompleted,_tmpOrderIndex)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getProgressVelocity(subjectId: Int): Flow<Float> {
    val _sql: String = """
        |
        |        SELECT CASE 
        |            WHEN COUNT(c.id) = 0 THEN 0.0
        |            ELSE (CAST(SUM(CASE WHEN c.is_completed = 1 THEN 1 ELSE 0 END) AS FLOAT) 
        |                  / COUNT(c.id)) * 100.0
        |        END
        |        FROM chapters c
        |        WHERE c.subject_id = ?
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("chapters")) { _connection ->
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

  public override suspend fun getChapterCountForSubject(subjectId: Int): Int {
    val _sql: String = "SELECT COUNT(*) FROM chapters WHERE subject_id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId.toLong())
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

  public override suspend fun getCompletedChapterCountForSubject(subjectId: Int): Int {
    val _sql: String = "SELECT COUNT(*) FROM chapters WHERE subject_id = ? AND is_completed = 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, subjectId.toLong())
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

  public override suspend fun toggleChapterCompleted(chapterId: Int, isCompleted: Boolean) {
    val _sql: String = "UPDATE chapters SET is_completed = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: Int = if (isCompleted) 1 else 0
        _stmt.bindLong(_argIndex, _tmp.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, chapterId.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
