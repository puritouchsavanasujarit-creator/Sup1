package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ScriptCategory
import com.example.ui.components.categoryIcon
import com.example.ui.theme.InternalIndigo
import com.example.ui.theme.InternalIndigoContainer
import com.example.ui.theme.VerifyAmber
import com.example.ui.theme.VerifyAmberContainer
import com.example.ui.viewmodel.SupAgentUiState

@Composable
fun CategoriesScreen(
  uiState: SupAgentUiState,
  onCategorySelected: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val customerCategories = uiState.categories.filter { !it.isInternalOnly }
  val internalCategories = uiState.categories.filter { it.isInternalOnly }
  val verifyCounts =
    uiState.allScripts.filter { it.needsVerification }.groupingBy { it.categoryId }.eachCount()

  BoxWithConstraints(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    val isWide = maxWidth >= 580.dp
    val customerRows = if (isWide) customerCategories.chunked(2) else customerCategories.map { listOf(it) }

    LazyColumn(
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize().widthIn(max = 900.dp),
    ) {
      item(key = "header") {
        Column {
          Text(
            text = "โครงสร้างคลัง Script 15 หมวดหมู่",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "แยกหมวดข้อความตอบลูกค้า (01–14) ออกจากแนวทางภายในทีม SupAgent (15)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      item(key = "customer_section_title") {
        Text(
          text = "หมวด 01–14 • สคริปต์ตอบลูกค้า",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      items(customerRows) { rowCats ->
        Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          rowCats.forEach { category ->
            CategoryDirectoryCard(
              category = category,
              totalCount = uiState.categoryCounts[category.id] ?: 0,
              verifyCount = verifyCounts[category.id] ?: 0,
              onClick = { onCategorySelected(category.id) },
              modifier = Modifier.weight(1f),
            )
          }
          if (rowCats.size == 1 && isWide) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }

      if (internalCategories.isNotEmpty()) {
        item(key = "internal_section_title") {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Groups,
              contentDescription = null,
              tint = InternalIndigo,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "หมวด 15 • แนวทางปฏิบัติงานภายในทีม (ไม่ส่งให้ลูกค้า)",
              style = MaterialTheme.typography.titleSmall,
              color = InternalIndigo,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        items(internalCategories, key = { it.id }) { category ->
          CategoryDirectoryCard(
            category = category,
            totalCount = uiState.categoryCounts[category.id] ?: 0,
            verifyCount = verifyCounts[category.id] ?: 0,
            onClick = { onCategorySelected(category.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun CategoryDirectoryCard(
  category: ScriptCategory,
  totalCount: Int,
  verifyCount: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val iconBg =
    if (category.isInternalOnly) InternalIndigoContainer
    else MaterialTheme.colorScheme.primaryContainer
  val iconTint =
    if (category.isInternalOnly) InternalIndigo else MaterialTheme.colorScheme.primary

  Card(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        1.dp,
        if (category.isInternalOnly) InternalIndigo.copy(alpha = 0.25f)
        else MaterialTheme.colorScheme.outlineVariant,
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier.fillMaxWidth().testTag("directory_category_${category.id}"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(14.dp),
    ) {
      Surface(
        color = iconBg,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = categoryIcon(category.id),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp),
          )
        }
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = category.code,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = iconTint,
          )
          Text(
            text = category.titleTh,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = category.descriptionTh,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = "$totalCount สคริปต์",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
          if (verifyCount > 0) {
            Surface(
              color = VerifyAmberContainer,
              shape = RoundedCornerShape(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.WarningAmber,
                  contentDescription = null,
                  tint = VerifyAmber,
                  modifier = Modifier.size(12.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                  text = "ต้องตรวจ $verifyCount",
                  style = MaterialTheme.typography.labelSmall,
                  color = VerifyAmber,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.width(6.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
        contentDescription = "เปิดหมวดหมู่",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(15.dp),
      )
    }
  }
}
