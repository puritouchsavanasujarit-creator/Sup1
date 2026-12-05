package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.OrderBuilderState
import com.example.ui.viewmodel.SupAgentViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrderToolsScreen(
  orderState: OrderBuilderState,
  intakePreview: String,
  summaryPreview: String,
  onUpdateOrder: ((OrderBuilderState) -> OrderBuilderState) -> Unit,
  onResetOrder: () -> Unit,
  onCopyText: (label: String, text: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
    ) {
      item(key = "header") {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "รับออเดอร์ & คำนวณสรุปยอด",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "โครงสร้างข้อมูลหมวด 05 และสูตรสรุปยอดหมวด 06",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          OutlinedButton(
            onClick = onResetOrder,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("ล้างฟอร์ม", style = MaterialTheme.typography.labelMedium)
          }
        }
      }

      item(key = "mode_switch") {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            modifier = Modifier.testTag("tab_order_intake"),
          ) {
            Text("05 ฟอร์มรับออเดอร์")
          }
          SegmentedButton(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            modifier = Modifier.testTag("tab_order_summary"),
          ) {
            Text("06 คำนวณสรุปยอด")
          }
        }
      }

      if (selectedTab == 0) {
        item(key = "intake_form") {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              verticalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.padding(16.dp),
            ) {
              Text(
                text = "สาขาที่รับผิดชอบ (แยกบริบท PMF / UB)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("PMF", "UB").forEach { branch ->
                  FilterChip(
                    selected = orderState.branch == branch,
                    onClick = { onUpdateOrder { it.copy(branch = branch) } },
                    label = { Text("สาขา $branch") },
                  )
                }
              }

              OutlinedTextField(
                value = orderState.senderNamePhone,
                onValueChange = { v -> onUpdateOrder { it.copy(senderNamePhone = v) } },
                label = { Text("ผู้สั่ง (ชื่อ / เบอร์โทร)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              )
              OutlinedTextField(
                value = orderState.recipientNamePhone,
                onValueChange = { v -> onUpdateOrder { it.copy(recipientNamePhone = v) } },
                label = { Text("ผู้รับ (ชื่อ / เบอร์โทร)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              )
              OutlinedTextField(
                value = orderState.deliveryAddress,
                onValueChange = { v -> onUpdateOrder { it.copy(deliveryAddress = v) } },
                label = { Text("ที่อยู่จัดส่ง / จุดฝากรับ") },
                minLines = 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                OutlinedTextField(
                  value = orderState.deliveryDate,
                  onValueChange = { v -> onUpdateOrder { it.copy(deliveryDate = v) } },
                  label = { Text("วันจัดส่ง") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                  value = orderState.deliveryTime,
                  onValueChange = { v -> onUpdateOrder { it.copy(deliveryTime = v) } },
                  label = { Text("เวลาจัดส่ง") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f),
                )
              }
              OutlinedTextField(
                value = orderState.itemName,
                onValueChange = { v -> onUpdateOrder { it.copy(itemName = v) } },
                label = { Text("สินค้า (ชื่อเซต / รายการ)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                OutlinedTextField(
                  value = orderState.quantityText,
                  onValueChange = { v ->
                    onUpdateOrder { it.copy(quantityText = v.filter(Char::isDigit)) }
                  },
                  label = { Text("จำนวน (ชุด)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                  value = orderState.ribbonColor,
                  onValueChange = { v -> onUpdateOrder { it.copy(ribbonColor = v) } },
                  label = { Text("สีโบว์") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f),
                )
              }
              OutlinedTextField(
                value = orderState.cardMessage,
                onValueChange = { v -> onUpdateOrder { it.copy(cardMessage = v) } },
                label = { Text("ข้อความในการ์ดอวยพร") },
                minLines = 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              )

              Text(
                text = "ใบเสร็จ / ใบกำกับภาษี (หมวด 10)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                listOf("ไม่ต้องการ", "ใบเสร็จแนบสินค้า", "e-Receipt ทางอีเมล", "ใบกำกับภาษี")
                  .forEach { option ->
                    FilterChip(
                      selected = orderState.receiptType == option,
                      onClick = { onUpdateOrder { it.copy(receiptType = option) } },
                      label = { Text(option) },
                    )
                  }
              }

              if (orderState.receiptType == "ใบกำกับภาษี") {
                OutlinedTextField(
                  value = orderState.taxCompanyName,
                  onValueChange = { v -> onUpdateOrder { it.copy(taxCompanyName = v) } },
                  label = { Text("ชื่อบริษัท / นิติบุคคล") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                  value = orderState.taxId,
                  onValueChange = { v -> onUpdateOrder { it.copy(taxId = v) } },
                  label = { Text("เลขประจำตัวผู้เสียภาษี (13 หลัก)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                  value = orderState.taxAddress,
                  onValueChange = { v -> onUpdateOrder { it.copy(taxAddress = v) } },
                  label = { Text("ที่อยู่บริษัท") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                  value = orderState.taxEmail,
                  onValueChange = { v -> onUpdateOrder { it.copy(taxEmail = v) } },
                  label = { Text("อีเมลรับเอกสาร") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }
        }

        item(key = "intake_preview") {
          PreviewCopyBox(
            title = "ข้อความข้อมูลออเดอร์พร้อมส่ง",
            content = intakePreview,
            buttonLabel = "คัดลอกข้อมูลรับออเดอร์",
            testTag = "copy_order_intake_btn",
            onCopy = { onCopyText("คัดลอกข้อมูลรับออเดอร์แล้ว", intakePreview) },
          )
        }
      } else {
        item(key = "calculator_form") {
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
                  imageVector = Icons.Rounded.Calculate,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "เครื่องคิดยอดสรุปออเดอร์ (หมวด 06)",
                  style = MaterialTheme.typography.titleMedium,
                )
              }

              OutlinedTextField(
                value = orderState.itemName,
                onValueChange = { v -> onUpdateOrder { it.copy(itemName = v) } },
                label = { Text("ชื่อชุดผลไม้ / รายการ") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              )

              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                OutlinedTextField(
                  value = orderState.quantityText,
                  onValueChange = { v ->
                    onUpdateOrder { it.copy(quantityText = v.filter(Char::isDigit)) }
                  },
                  label = { Text("จำนวนชุด") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                  value = orderState.unitPriceText,
                  onValueChange = { v ->
                    onUpdateOrder { it.copy(unitPriceText = v.filter(Char::isDigit)) }
                  },
                  label = { Text("ราคาต่อชุด (บาท)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1.4f).testTag("unit_price_input"),
                )
              }

              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                OutlinedTextField(
                  value = orderState.shippingFeeText,
                  onValueChange = { v ->
                    onUpdateOrder { it.copy(shippingFeeText = v.filter(Char::isDigit)) }
                  },
                  label = { Text("ค่าจัดส่ง (บาท)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f).testTag("shipping_fee_input"),
                )
                OutlinedTextField(
                  value = orderState.discountText,
                  onValueChange = { v ->
                    onUpdateOrder { it.copy(discountText = v.filter(Char::isDigit)) }
                  },
                  label = { Text("ส่วนลด (บาท)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f).testTag("discount_input"),
                )
              }

              HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

              Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                  modifier = Modifier.padding(16.dp),
                ) {
                  Text(
                    text = "ยอดรวมสุทธิทั้งหมด",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                  Text(
                    text = "${SupAgentViewModel.formatBaht(orderState.grandTotal)} บาท",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("grand_total_text"),
                  )
                }
              }
            }
          }
        }

        item(key = "summary_preview") {
          PreviewCopyBox(
            title = "Script สรุปยอดสำหรับส่งลูกค้า",
            content = summaryPreview,
            buttonLabel = "คัดลอกสรุปยอดส่งลูกค้า",
            testTag = "copy_order_summary_btn",
            onCopy = { onCopyText("คัดลอกข้อความสรุปยอดแล้ว", summaryPreview) },
          )
        }
      }

      // Quick Reference Reminders (Categories 08 & 14)
      item(key = "quick_reference") {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors =
            CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ),
        ) {
          Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp),
          ) {
            Text(
              text = "ข้อมูลอ้างอิงด่วนสำหรับ Agent",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(verticalAlignment = Alignment.Top) {
              Icon(
                imageVector = Icons.Rounded.LocalShipping,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text =
                  "ขนส่งต่างจังหวัด (หมวด 08): ใช้รถห้องเย็น Inter Express ระยะเวลาจัดส่ง 2–3 วันหลังส่งมอบให้ขนส่ง",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Row(verticalAlignment = Alignment.Top) {
              Icon(
                imageVector = Icons.Rounded.AcUnit,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text =
                  "การดูแลสินค้า (หมวด 14): เก็บในตู้เย็นอุณหภูมิ 1–5°C และห้ามวางในห้องแอร์นานเกิน 3–4 ชั่วโมง",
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

@Composable
private fun PreviewCopyBox(
  title: String,
  content: String,
  buttonLabel: String,
  testTag: String,
  onCopy: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = content,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(12.dp),
        )
      }
      Spacer(modifier = Modifier.height(12.dp))
      Button(
        onClick = onCopy,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(testTag),
      ) {
        Icon(
          imageVector = Icons.Rounded.ContentCopy,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(buttonLabel, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
