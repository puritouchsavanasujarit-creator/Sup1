package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.ScriptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScriptDao {
  @Query("SELECT * FROM scripts ORDER BY categoryId ASC, id ASC")
  fun getAllScripts(): Flow<List<ScriptEntity>>

  @Query("SELECT COUNT(*) FROM scripts")
  suspend fun getScriptCount(): Int

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAll(scripts: List<ScriptEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertScript(script: ScriptEntity)

  @Query("UPDATE scripts SET isFavorite = :isFavorite WHERE id = :id")
  suspend fun updateFavorite(id: String, isFavorite: Boolean)

  @Query("UPDATE scripts SET copyCount = copyCount + 1, lastCopiedAt = :timestamp WHERE id = :id")
  suspend fun markCopied(id: String, timestamp: Long)

  @Query("DELETE FROM scripts WHERE id = :id AND isCustom = 1")
  suspend fun deleteCustomScript(id: String)
}
