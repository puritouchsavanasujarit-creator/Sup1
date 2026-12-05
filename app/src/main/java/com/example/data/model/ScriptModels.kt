package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class BranchContext(val code: String, val labelTh: String) {
  ALL("ALL", "ทั้งหมด"),
  GENERAL("GENERAL", "กลาง"),
  PMF("PMF", "สาขา PMF"),
  UB("UB", "สาขา UB"),
}

data class ScriptCategory(
  val id: Int,
  val code: String,
  val titleTh: String,
  val titleEn: String,
  val descriptionTh: String,
  val isInternalOnly: Boolean = false,
)

@Entity(tableName = "scripts")
data class ScriptEntity(
  @PrimaryKey val id: String,
  val categoryId: Int,
  val situation: String,
  val scriptText: String,
  val keywords: String,
  val branchCode: String = "GENERAL",
  val needsVerification: Boolean = false,
  val verificationNote: String = "",
  val agentTip: String = "",
  val isInternalTeam: Boolean = false,
  val isFavorite: Boolean = false,
  val isCustom: Boolean = false,
  val copyCount: Int = 0,
  val lastCopiedAt: Long = 0L,
)
