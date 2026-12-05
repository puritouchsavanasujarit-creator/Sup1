package com.example.data.repository

import com.example.data.local.ScriptDao
import com.example.data.model.ScriptEntity
import com.example.data.seed.ScriptSeedData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ScriptRepository(private val scriptDao: ScriptDao) {
  val allScripts: Flow<List<ScriptEntity>> = scriptDao.getAllScripts()

  suspend fun ensureSeeded() {
    withContext(Dispatchers.IO) {
      if (scriptDao.getScriptCount() == 0) {
        scriptDao.insertAll(ScriptSeedData.initialScripts)
      }
    }
  }

  suspend fun toggleFavorite(id: String, currentFavorite: Boolean) {
    scriptDao.updateFavorite(id, !currentFavorite)
  }

  suspend fun recordCopy(id: String) {
    scriptDao.markCopied(id, System.currentTimeMillis())
  }

  suspend fun addCustomScript(
    categoryId: Int,
    situation: String,
    scriptText: String,
    keywords: String,
    branchCode: String,
    needsVerification: Boolean,
    verificationNote: String,
    agentTip: String,
  ) {
    val customId = "C${System.currentTimeMillis().toString().takeLast(5)}"
    val entity =
      ScriptEntity(
        id = customId,
        categoryId = categoryId,
        situation = situation.trim(),
        scriptText = scriptText.trim(),
        keywords = keywords.trim(),
        branchCode = branchCode,
        needsVerification = needsVerification,
        verificationNote = verificationNote.trim(),
        agentTip = agentTip.trim(),
        isInternalTeam = categoryId == 15,
        isCustom = true,
      )
    scriptDao.insertScript(entity)
  }

  suspend fun deleteCustomScript(id: String) {
    scriptDao.deleteCustomScript(id)
  }
}
