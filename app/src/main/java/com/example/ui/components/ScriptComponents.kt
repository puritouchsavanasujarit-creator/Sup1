package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalMall
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Loyalty
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ScriptCategory
import com.example.data.model.ScriptEntity
import com.example.ui.theme.InternalIndigo
import com.example.ui.theme.InternalIndigoContainer
import com.example.ui.theme.PmfBadge
import com.example.ui.theme.PmfBadgeContainer
import com.example.ui.theme.UbBadge
import com.example.ui.theme.UbBadgeContainer
import com.example.ui.theme.VerifyAmber
import com.example.ui.theme.VerifyAmberContainer
import com.example.ui.viewmodel.SupAgentViewModel

fun categoryIcon(categoryId: Int): ImageVector =
  when (categoryId) {
    1 -> Icons.Rounded.LocalMall
    2 -> Icons.Rounded.Sell
    3 -> Icons.Rounded.AutoAwesome
    4 -> Icons.Rounded.CardGiftcard
    5 -> Icons.AutoMirrored.Rounded.Assignment
    6 -> Icons.Rounded.FactCheck
    7 -> Icons.Rounded.AccountBalanceWallet
    8 -> Icons.Rounded.LocalShipping
    9 -> Icons.Rounded.Storefront
    10 -> Icons.AutoMirrored.Rounded.ReceiptLong
    11 -> Icons.Rounded.Loyalty
    12 -> Icons.Rounded.SwapHoriz
    13 -> Icons.Rounded.SupportAgent
    14 -> Icons.Rounded.AcUnit
    15 -> Icons.Rounded.Groups
    else -> Icons.Rounded.Inventory2
  }

@Composable
fun BranchBadge(branchCode: String, modifier: Modifier = Modifier) {
  val (label, bg, fg) =
    when (branchCode) {
      "PMF" -> Triple("PMF", PmfBadgeContainer, PmfBadge)
      "UB" -> Triple("UB", UbBadgeContainer, UbBadge)
      else ->
        Triple(
          "กลาง",
          MaterialTheme.colorScheme.surfaceVariant,
          MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
  Surface(
    color = bg,
    shape = RoundedCornerShape(8.dp),
    modifier = modifier,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = fg,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}

@Composable
fun ScriptStatusBadge(script: ScriptEntity, modifier: Modifier = Modifier) {
  when {
    script.isInternalTeam -> {
      Surface(
        color = InternalIndigoContainer,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Groups,
            contentDescription = null,
            tint = InternalIndigo,
            modifier = Modifier.size(13.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "ภายในทีม",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = InternalIndigo,
          )
        }
      }
    }
    script.needsVerification -> {
      Surface(
        color = VerifyAmberContainer,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = VerifyAmber,
            modifier = Modifier.size(13.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "ตรวจข้อมูลก่อนส่ง",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = VerifyAmber,
          )
        }
      }
    }
  }
}

@Composable
fun ScriptCard(
  script: ScriptEntity,
  category: ScriptCategory?,
  onCardClick: () -> Unit,
  onCopyClick: () -> Unit,
  onFavoriteClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onCardClick,
    shape = RoundedCornerShape(18.dp),
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface,
      ),
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (script.needsVerification) VerifyAmber.copy(alpha = 0.28f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier.fillMaxWidth().testTag("script_card_${script.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Top metadata row
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = script.id,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          BranchBadge(branchCode = script.branchCode)
          ScriptStatusBadge(script = script)
        }

        IconButton(
          onClick = onFavoriteClick,
          modifier =
            Modifier.minimumInteractiveComponentSize().testTag("favorite_button_${script.id}"),
        ) {
          Icon(
            imageVector =
              if (script.isFavorite) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = if (script.isFavorite) "นำออกจากรายการโปรด" else "บันทึกเป็นรายการโปรด",
            tint =
              if (script.isFavorite) MaterialTheme.colorScheme.secondary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (category != null) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(top = 2.dp, bottom = 6.dp),
        ) {
          Icon(
            imageVector = categoryIcon(category.id),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "${category.code} ${category.titleTh}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }

      Text(
        text = script.situation,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(8.dp))

      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = script.scriptText,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 4,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(12.dp),
        )
      }

      if (script.needsVerification && script.verificationNote.isNotBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(
            imageVector = Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = VerifyAmber,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = script.verificationNote,
            style = MaterialTheme.typography.bodySmall,
            color = VerifyAmber,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        val placeholders = remember(script.scriptText) {
          SupAgentViewModel.extractPlaceholders(script.scriptText)
        }
        Text(
          text =
            if (placeholders.isNotEmpty()) "แตะเพื่อกรอก ${placeholders.size} ช่องคำ"
            else "แตะเพื่อดูรายละเอียดและคำแนะนำ",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Button(
          onClick = onCopyClick,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          modifier =
            Modifier.minimumInteractiveComponentSize().testTag("copy_button_${script.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = "คัดลอก", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScriptDetailBottomSheet(
  script: ScriptEntity,
  category: ScriptCategory?,
  onDismiss: () -> Unit,
  onCopyFinal: (String) -> Unit,
  onToggleFavorite: () -> Unit,
  onDeleteCustom: (() -> Unit)? = null,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val placeholders = remember(script.id, script.scriptText) {
    SupAgentViewModel.extractPlaceholders(script.scriptText)
  }
  val placeholderValues = remember(script.id) { mutableStateMapOf<String, String>() }

  val renderedScript =
    remember(script.scriptText, placeholderValues.toMap()) {
      var result = script.scriptText
      placeholders.forEach { key ->
        val replacement = placeholderValues[key]
        if (!replacement.isNullOrBlank()) {
          result = result.replace("[$key]", replacement)
        }
      }
      result
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = script.id,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
          BranchBadge(branchCode = script.branchCode)
          ScriptStatusBadge(script = script)
        }
        Row {
          if (script.isCustom && onDeleteCustom != null) {
            IconButton(
              onClick = onDeleteCustom,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "ลบสคริปต์ที่สร้างเอง",
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
          IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector =
                if (script.isFavorite) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = "บันทึกรายการโปรด",
              tint =
                if (script.isFavorite) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (category != null) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "${category.code} • ${category.titleTh} (${category.titleEn})",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = script.situation,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      if (script.needsVerification) {
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          color = VerifyAmberContainer,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, VerifyAmber.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.WarningAmber,
              contentDescription = null,
              tint = VerifyAmber,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "ต้องตรวจสอบข้อมูลปัจจุบันก่อนส่งลูกค้า",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = VerifyAmber,
              )
              if (script.verificationNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = script.verificationNote,
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF78350F),
                )
              }
            }
          }
        }
      }

      if (placeholders.isNotEmpty() && !script.isInternalTeam) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.EditNote,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "กรอกข้อมูลแทนที่ [ช่องว่าง] ก่อนคัดลอก",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        placeholders.forEach { key ->
          OutlinedTextField(
            value = placeholderValues[key] ?: "",
            onValueChange = { placeholderValues[key] = it },
            label = { Text(key) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = if (script.isInternalTeam) "ข้อความแนวทางทีมงาน" else "ตัวอย่างข้อความพร้อมส่ง",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = renderedScript,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(16.dp),
        )
      }

      if (script.agentTip.isNotBlank()) {
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.TipsAndUpdates,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "คำแนะนำสำหรับ Agent",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = script.agentTip,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp),
        ) {
          Text("ปิด")
        }
        Button(
          onClick = { onCopyFinal(renderedScript) },
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
            ),
          modifier =
            Modifier.weight(2f)
              .heightIn(min = 48.dp)
              .testTag("sheet_copy_button_${script.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (script.isInternalTeam) "คัดลอกแนวทาง" else "คัดลอกข้อความนี้",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCustomScriptDialog(
  categories: List<ScriptCategory>,
  onDismiss: () -> Unit,
  onSave:
    (
      categoryId: Int,
      situation: String,
      scriptText: String,
      keywords: String,
      branchCode: String,
      needsVerification: Boolean,
      verificationNote: String,
      agentTip: String,
    ) -> Unit,
) {
  var selectedCategoryId by remember { mutableStateOf(1) }
  var branchCode by remember { mutableStateOf("GENERAL") }
  var situation by remember { mutableStateOf("") }
  var scriptText by remember { mutableStateOf("") }
  var keywords by remember { mutableStateOf("") }
  var needsVerification by remember { mutableStateOf(false) }
  var verificationNote by remember { mutableStateOf("") }
  var agentTip by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "เพิ่มสคริปต์ใหม่ในคลัง",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
      ) {
        Text(
          text = "สาขาที่ใช้งาน",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("GENERAL" to "กลาง", "PMF" to "PMF", "UB" to "UB").forEach { (code, label) ->
            FilterChip(
              selected = branchCode == code,
              onClick = { branchCode = code },
              label = { Text(label) },
            )
          }
        }

        Text(
          text = "หมวดหมู่ (01–15)",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          categories.forEach { cat ->
            FilterChip(
              selected = selectedCategoryId == cat.id,
              onClick = { selectedCategoryId = cat.id },
              label = { Text("${cat.code} ${cat.titleTh}", maxLines = 1) },
            )
          }
        }

        HorizontalDivider()

        OutlinedTextField(
          value = situation,
          onValueChange = { situation = it },
          label = { Text("สถานการณ์ / หัวข้อ *") },
          placeholder = { Text("เช่น ลูกค้าถามโปรโมชั่นส่งฟรี") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
          value = scriptText,
          onValueChange = { scriptText = it },
          label = { Text("ข้อความ Script *") },
          placeholder = { Text("พิมพ์ข้อความตอบลูกค้า (ใส่ [ชื่อช่อง] สำหรับกรอกคำได้)") },
          minLines = 3,
          maxLines = 6,
          modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
          value = keywords,
          onValueChange = { keywords = it },
          label = { Text("คำสำคัญ (คั่นด้วยลูกน้ำ)") },
          placeholder = { Text("เช่น ค่าส่ง, ส่งฟรี, โปร") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Checkbox(
            checked = needsVerification,
            onCheckedChange = { needsVerification = it },
          )
          Text(
            text = "ทำเครื่องหมาย 'ตรวจสอบข้อมูลก่อนส่ง'",
            style = MaterialTheme.typography.bodyMedium,
          )
        }

        if (needsVerification) {
          OutlinedTextField(
            value = verificationNote,
            onValueChange = { verificationNote = it },
            label = { Text("ข้อควรระวังก่อนส่ง") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        OutlinedTextField(
          value = agentTip,
          onValueChange = { agentTip = it },
          label = { Text("คำแนะนำเพิ่มเติมสำหรับ Agent") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (situation.isNotBlank() && scriptText.isNotBlank()) {
            onSave(
              selectedCategoryId,
              situation,
              scriptText,
              keywords,
              branchCode,
              needsVerification,
              verificationNote,
              agentTip,
            )
          }
        },
        enabled = situation.isNotBlank() && scriptText.isNotBlank(),
        modifier = Modifier.testTag("save_custom_script_button"),
      ) {
        Text("บันทึกสคริปต์")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("ยกเลิก")
      }
    },
  )
}
