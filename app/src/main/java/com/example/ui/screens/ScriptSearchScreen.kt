package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BranchContext
import com.example.data.model.ScriptEntity
import com.example.data.seed.ScriptSeedData
import com.example.ui.components.ScriptCard
import com.example.ui.components.categoryIcon
import com.example.ui.theme.VerifyAmber
import com.example.ui.theme.VerifyAmberContainer
import com.example.ui.viewmodel.SupAgentUiState

@Composable
fun ScriptSearchScreen(
  uiState: SupAgentUiState,
  onQueryChange: (String) -> Unit,
  onSelectCategory: (Int?) -> Unit,
  onSelectBranch: (BranchContext) -> Unit,
  onToggleOnlyVerify: () -> Unit,
  onToggleOnlyFavorites: () -> Unit,
  onToggleIncludeInternal: () -> Unit,
  onClearFilters: () -> Unit,
  onScriptClick: (ScriptEntity) -> Unit,
  onCopyScript: (ScriptEntity) -> Unit,
  onToggleFavorite: (ScriptEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val categoryMap = uiState.categories.associateBy { it.id }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
    ) {
      // Hero Banner
      item(key = "hero_banner") {
        BoutiqueHeroCard(
          totalScripts = uiState.allScripts.size,
          verifyCount = uiState.verificationScripts.size,
          categoryCount = uiState.categories.size,
        )
      }

      // Search Input
      item(key = "search_bar") {
        OutlinedTextField(
          value = uiState.filter.query,
          onValueChange = onQueryChange,
          placeholder = {
            Text(
              text = "ค้นหาคำสำคัญ เช่น ค่าส่ง, สมัครสมาชิก, สินค้าหมด, S001",
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = "ค้นหา",
              tint = MaterialTheme.colorScheme.primary,
            )
          },
          trailingIcon = {
            if (uiState.filter.query.isNotEmpty()) {
              IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "ล้างคำค้นหา",
                )
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surface,
              unfocusedContainerColor = MaterialTheme.colorScheme.surface,
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier = Modifier.fillMaxWidth().testTag("script_search_input"),
        )
      }

      // Quick Keywords Strip
      item(key = "quick_keywords") {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          items(ScriptSeedData.quickKeywords) { kw ->
            val isSelected = uiState.filter.query.equals(kw, ignoreCase = true)
            AssistChip(
              onClick = { onQueryChange(if (isSelected) "" else kw) },
              label = { Text(kw, style = MaterialTheme.typography.labelMedium) },
              colors =
                AssistChipDefaults.assistChipColors(
                  containerColor =
                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                ),
            )
          }
        }
      }

      // Branch & QA Filters
      item(key = "branch_and_qa_filters") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            items(BranchContext.entries) { branch ->
              FilterChip(
                selected = uiState.filter.branchContext == branch,
                onClick = { onSelectBranch(branch) },
                label = { Text(branch.labelTh) },
                modifier = Modifier.testTag("branch_filter_${branch.code}"),
              )
            }
            item {
              FilterChip(
                selected = uiState.filter.onlyNeedsVerification,
                onClick = onToggleOnlyVerify,
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = VerifyAmber,
                    modifier = Modifier.size(16.dp),
                  )
                },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = VerifyAmberContainer,
                    selectedLabelColor = VerifyAmber,
                  ),
                label = { Text("ตรวจก่อนส่ง") },
                modifier = Modifier.testTag("filter_verify_chip"),
              )
            }
            item {
              FilterChip(
                selected = uiState.filter.onlyFavorites,
                onClick = onToggleOnlyFavorites,
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                label = { Text("รายการโปรด") },
                modifier = Modifier.testTag("filter_favorites_chip"),
              )
            }
            item {
              FilterChip(
                selected = uiState.filter.includeInternalTeam,
                onClick = onToggleIncludeInternal,
                label = { Text("รวมงานภายในทีม") },
              )
            }
          }

          // 15-Category Horizontal Strip
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            item {
              FilterChip(
                selected = uiState.filter.selectedCategoryId == null,
                onClick = { onSelectCategory(null) },
                label = { Text("ทุกหมวด (${uiState.allScripts.size})") },
              )
            }
            items(uiState.categories, key = { it.id }) { category ->
              val count = uiState.categoryCounts[category.id] ?: 0
              FilterChip(
                selected = uiState.filter.selectedCategoryId == category.id,
                onClick = {
                  onSelectCategory(
                    if (uiState.filter.selectedCategoryId == category.id) null else category.id
                  )
                },
                leadingIcon = {
                  Icon(
                    imageVector = categoryIcon(category.id),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                label = { Text("${category.code} ${category.titleTh} ($count)") },
                modifier = Modifier.testTag("category_chip_${category.id}"),
              )
            }
          }
        }
      }

      // Result count header
      item(key = "result_count") {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        ) {
          Text(
            text = "พบ ${uiState.filteredScripts.size} สคริปต์",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (
            uiState.filter.query.isNotEmpty() ||
              uiState.filter.selectedCategoryId != null ||
              uiState.filter.branchContext != BranchContext.ALL ||
              uiState.filter.onlyNeedsVerification ||
              uiState.filter.onlyFavorites
          ) {
            OutlinedButton(
              onClick = onClearFilters,
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
              Text("ล้างตัวกรอง", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }

      if (uiState.filteredScripts.isEmpty() && !uiState.isLoading) {
        item(key = "empty_state") {
          EmptySearchState(onReset = onClearFilters)
        }
      } else {
        items(uiState.filteredScripts, key = { it.id }) { script ->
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
}

@Composable
private fun BoutiqueHeroCard(
  totalScripts: Int,
  verifyCount: Int,
  categoryCount: Int,
) {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(148.dp)
        .clip(RoundedCornerShape(22.dp))
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_hero_boutique),
      contentDescription = "ภาพตัวอย่างกระเช้าผลไม้พรีเมียม",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.horizontalGradient(
              colors =
                listOf(
                  Color(0xE80D4430),
                  Color(0xC4135D43),
                  Color(0x55135D43),
                )
            )
          )
    )
    Column(
      verticalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxSize().padding(18.dp),
    ) {
      Column {
        Text(
          text = "คลังสคริปต์ SupAgent",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )
        Text(
          text = "ค้นหาคำตอบลูกค้า แยกสาขา PMF / UB และจุดตรวจ QA",
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.9f),
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HeroStatPill(label = "$totalScripts สคริปต์")
        HeroStatPill(label = "$categoryCount หมวดหมู่")
        HeroStatPill(label = "$verifyCount จุดต้องตรวจ")
      }
    }
  }
}

@Composable
private fun HeroStatPill(label: String) {
  Surface(
    color = Color.White.copy(alpha = 0.18f),
    shape = RoundedCornerShape(10.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      color = Color.White,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun EmptySearchState(onReset: () -> Unit) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(20.dp),
    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(28.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.SearchOff,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(44.dp),
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = "ไม่พบสคริปต์ที่ตรงกับคำค้นหา",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "ลองเปลี่ยนคำค้นหา เลือกสาขาเป็น 'ทั้งหมด' หรือล้างตัวกรอง",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(14.dp))
      OutlinedButton(onClick = onReset, shape = RoundedCornerShape(12.dp)) {
        Text("แสดงสคริปต์ทั้งหมด")
      }
    }
  }
}
