package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ScriptEntity
import com.example.ui.components.ScriptCard
import com.example.ui.theme.InternalIndigo
import com.example.ui.theme.InternalIndigoContainer
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.VerifyAmber
import com.example.ui.theme.VerifyAmberContainer
import com.example.ui.viewmodel.SupAgentUiState

private data class QaRuleItem(val id: String, val title: String, val detail: String)

private val qaChecklistItems =
  listOf(
    QaRuleItem(
      id = "branch",
      title = "แยกบริบทสาขา PMF กับ UB ทุกครั้ง",
      detail = "ตรวจสอบว่าลูกค้าสั่งหรือรับสินค้าที่สาขา PMF หรือ UB เพื่อป้องกันการส่งแผนที่ ค่าส่ง หรือบัญชีรับเงินผิดสาขา",
    ),
    QaRuleItem(
      id = "verify",
      title = "ตรวจราคา โปรโมชัน ค่าส่ง และเงื่อนไขล่าสุด",
      detail = "ข้อความที่มีแถบสีอำพัน 'ตรวจข้อมูลก่อนส่ง' มีหลายเวอร์ชันในแชทเดิม ต้องยืนยันข้อมูลปัจจุบันก่อนกดส่งเสมอ",
    ),
    QaRuleItem(
      id = "stock",
      title = "แจ้งลูกค้าและรอคอนเฟิร์มก่อนเปลี่ยนผลไม้หมดสต็อก",
      detail = "ห้ามเปลี่ยนผลไม้แทนโดยพลการ ต้องเสนอทางเลือก (เช่น เชอรี่หมดเปลี่ยนเป็นบลูเบอร์รี่) ให้ลูกค้ายืนยันก่อน",
    ),
    QaRuleItem(
      id = "privacy",
      title = "ไม่บันทึกเบอร์โทร/ที่อยู่ลูกค้าไว้ใน Script กลาง",
      detail = "ใช้ช่อง [ชื่อ-เบอร์] เป็นเทมเพลตแทนข้อมูลจริง เพื่อความปลอดภัยข้อมูลส่วนบุคคลของลูกค้า",
    ),
  )

@Composable
fun QaGuidelinesScreen(
  uiState: SupAgentUiState,
  onScriptClick: (ScriptEntity) -> Unit,
  onCopyScript: (ScriptEntity) -> Unit,
  onToggleFavorite: (ScriptEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val categoryMap = uiState.categories.associateBy { it.id }
  val checkedMap = remember { mutableStateMapOf<String, Boolean>() }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
    ) {
      item(key = "qa_header") {
        Column {
          Text(
            text = "ศูนย์ควบคุม QA & งานภายในทีม",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "ตรวจสอบความถูกต้องก่อนตอบลูกค้า และคู่มือส่งมอบกะสำหรับ SupAgent",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // KPI Strip
      item(key = "qa_kpis") {
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          QaStatCard(
            title = "ต้องตรวจก่อนส่ง",
            value = "${uiState.verificationScripts.size}",
            containerColor = VerifyAmberContainer,
            accentColor = VerifyAmber,
            modifier = Modifier.weight(1f),
          )
          QaStatCard(
            title = "งานภายในทีม",
            value = "${uiState.internalScripts.size}",
            containerColor = InternalIndigoContainer,
            accentColor = InternalIndigo,
            modifier = Modifier.weight(1f),
          )
          QaStatCard(
            title = "รายการโปรด",
            value = "${uiState.allScripts.count { it.isFavorite }}",
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Recently Copied Strip
      if (uiState.recentScripts.isNotEmpty()) {
        item(key = "recent_header") {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.History,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "สคริปต์ที่คัดลอกล่าสุด",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
          }
        }
        item(key = "recent_row") {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.recentScripts, key = { "recent_${it.id}" }) { script ->
              Card(
                onClick = { onCopyScript(script) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.width(220.dp),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text(
                      text = script.id,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    Icon(
                      imageVector = Icons.Rounded.ContentCopy,
                      contentDescription = "คัดลอกซ้ำ",
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(15.dp),
                    )
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = script.situation,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      // Interactive Pre-send QA Checklist
      item(key = "qa_checklist") {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "เช็กลิสต์ QA ประจำกะ (แตะเพื่อติ๊กตรวจสอบ)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
              )
            }

            qaChecklistItems.forEach { item ->
              val checked = checkedMap[item.id] == true
              Surface(
                onClick = { checkedMap[item.id] = !checked },
                color =
                  if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                  else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("qa_check_${item.id}"),
              ) {
                Row(
                  verticalAlignment = Alignment.Top,
                  modifier = Modifier.padding(12.dp),
                ) {
                  Icon(
                    imageVector =
                      if (checked) Icons.Rounded.CheckCircle
                      else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (checked) SafeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text(
                      text = item.title,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = item.detail,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Internal Team Operation Scripts (Category 15)
      item(key = "internal_title") {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(top = 6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Groups,
            contentDescription = null,
            tint = InternalIndigo,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "หมวด 15 • งานภายในทีม SupAgent",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = InternalIndigo,
          )
        }
      }

      items(uiState.internalScripts, key = { "internal_${it.id}" }) { script ->
        ScriptCard(
          script = script,
          category = categoryMap[script.categoryId],
          onCardClick = { onScriptClick(script) },
          onCopyClick = { onCopyScript(script) },
          onFavoriteClick = { onToggleFavorite(script) },
        )
      }

      // Verify Before Send Section
      item(key = "verify_title") {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(top = 6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = VerifyAmber,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "สคริปต์ที่ต้องตรวจสอบข้อมูลปัจจุบันก่อนใช้ (${uiState.verificationScripts.size})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = VerifyAmber,
          )
        }
      }

      items(uiState.verificationScripts, key = { "verify_${it.id}" }) { script ->
        ScriptCard(
          script = script,
          category = categoryMap[script.categoryId],
          onCardClick = { onScriptClick(script) },
          onCopyClick = { onCopyScript(script) },
          onFavoriteClick = { onToggleFavorite(script) },
        )
      }
    }
  }
}

@Composable
private fun QaStatCard(
  title: String,
  value: String,
  containerColor: androidx.compose.ui.graphics.Color,
  accentColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(16.dp),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = accentColor,
      )
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = accentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
