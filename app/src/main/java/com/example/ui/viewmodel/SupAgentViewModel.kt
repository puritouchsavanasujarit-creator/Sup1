package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.BranchContext
import com.example.data.model.ScriptCategory
import com.example.data.model.ScriptEntity
import com.example.data.repository.ScriptRepository
import com.example.data.seed.ScriptSeedData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderBuilderState(
  val branch: String = "PMF",
  val senderNamePhone: String = "",
  val recipientNamePhone: String = "",
  val deliveryAddress: String = "",
  val deliveryDate: String = "",
  val deliveryTime: String = "",
  val itemName: String = "เซตปิ่นโตผลไม้พร้อมทาน Size M",
  val quantityText: String = "1",
  val unitPriceText: String = "",
  val shippingFeeText: String = "",
  val discountText: String = "",
  val ribbonColor: String = "ทอง",
  val cardMessage: String = "",
  val receiptType: String = "ไม่ต้องการ",
  val taxCompanyName: String = "",
  val taxId: String = "",
  val taxAddress: String = "",
  val taxEmail: String = "",
) {
  val quantity: Int
    get() = quantityText.toIntOrNull()?.coerceAtLeast(1) ?: 1

  val unitPrice: Int
    get() = unitPriceText.toIntOrNull()?.coerceAtLeast(0) ?: 0

  val itemsSubtotal: Int
    get() = unitPrice * quantity

  val shippingFee: Int
    get() = shippingFeeText.toIntOrNull()?.coerceAtLeast(0) ?: 0

  val discount: Int
    get() = discountText.toIntOrNull()?.coerceAtLeast(0) ?: 0

  val grandTotal: Int
    get() = (itemsSubtotal + shippingFee - discount).coerceAtLeast(0)
}

data class ScriptFilterState(
  val query: String = "",
  val selectedCategoryId: Int? = null,
  val branchContext: BranchContext = BranchContext.ALL,
  val onlyNeedsVerification: Boolean = false,
  val onlyFavorites: Boolean = false,
  val includeInternalTeam: Boolean = true,
)

data class SupAgentUiState(
  val isLoading: Boolean = true,
  val categories: List<ScriptCategory> = ScriptSeedData.categories,
  val allScripts: List<ScriptEntity> = emptyList(),
  val filteredScripts: List<ScriptEntity> = emptyList(),
  val verificationScripts: List<ScriptEntity> = emptyList(),
  val internalScripts: List<ScriptEntity> = emptyList(),
  val recentScripts: List<ScriptEntity> = emptyList(),
  val categoryCounts: Map<Int, Int> = emptyMap(),
  val filter: ScriptFilterState = ScriptFilterState(),
  val orderState: OrderBuilderState = OrderBuilderState(),
)

class SupAgentViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: ScriptRepository

  private val filterState = MutableStateFlow(ScriptFilterState())
  private val orderState = MutableStateFlow(OrderBuilderState())
  private val isSeeded = MutableStateFlow(false)

  init {
    val db = AppDatabase.getInstance(application)
    repository = ScriptRepository(db.scriptDao())
    viewModelScope.launch {
      repository.ensureSeeded()
      isSeeded.value = true
    }
  }

  val uiState: StateFlow<SupAgentUiState> =
    combine(repository.allScripts, filterState, orderState, isSeeded) {
        scripts,
        filter,
        order,
        seeded ->
        val filtered = applyFilters(scripts, filter)
        val counts = scripts.groupingBy { it.categoryId }.eachCount()
        SupAgentUiState(
          isLoading = !seeded && scripts.isEmpty(),
          categories = ScriptSeedData.categories,
          allScripts = scripts,
          filteredScripts = filtered,
          verificationScripts = scripts.filter { it.needsVerification },
          internalScripts = scripts.filter { it.isInternalTeam },
          recentScripts =
            scripts
              .filter { it.lastCopiedAt > 0L }
              .sortedByDescending { it.lastCopiedAt }
              .take(8),
          categoryCounts = counts,
          filter = filter,
          orderState = order,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SupAgentUiState(),
      )

  private fun applyFilters(
    scripts: List<ScriptEntity>,
    filter: ScriptFilterState,
  ): List<ScriptEntity> {
    val q = filter.query.trim().lowercase()
    return scripts.filter { script ->
      val matchesCategory =
        filter.selectedCategoryId == null || script.categoryId == filter.selectedCategoryId
      val matchesBranch =
        when (filter.branchContext) {
          BranchContext.ALL -> true
          BranchContext.GENERAL -> script.branchCode == BranchContext.GENERAL.code
          BranchContext.PMF ->
            script.branchCode == BranchContext.PMF.code ||
              script.branchCode == BranchContext.GENERAL.code
          BranchContext.UB ->
            script.branchCode == BranchContext.UB.code ||
              script.branchCode == BranchContext.GENERAL.code
        }
      val matchesVerify = !filter.onlyNeedsVerification || script.needsVerification
      val matchesFav = !filter.onlyFavorites || script.isFavorite
      val matchesInternal = filter.includeInternalTeam || !script.isInternalTeam
      val matchesQuery =
        q.isEmpty() ||
          script.id.lowercase().contains(q) ||
          script.situation.lowercase().contains(q) ||
          script.scriptText.lowercase().contains(q) ||
          script.keywords.lowercase().contains(q)

      matchesCategory &&
        matchesBranch &&
        matchesVerify &&
        matchesFav &&
        matchesInternal &&
        matchesQuery
    }
  }

  fun updateQuery(query: String) {
    filterState.update { it.copy(query = query) }
  }

  fun selectCategory(categoryId: Int?) {
    filterState.update { it.copy(selectedCategoryId = categoryId) }
  }

  fun setBranchContext(branch: BranchContext) {
    filterState.update { it.copy(branchContext = branch) }
  }

  fun toggleOnlyVerification() {
    filterState.update { it.copy(onlyNeedsVerification = !it.onlyNeedsVerification) }
  }

  fun toggleOnlyFavorites() {
    filterState.update { it.copy(onlyFavorites = !it.onlyFavorites) }
  }

  fun toggleIncludeInternal() {
    filterState.update { it.copy(includeInternalTeam = !it.includeInternalTeam) }
  }

  fun clearAllFilters() {
    filterState.value = ScriptFilterState()
  }

  fun toggleFavorite(script: ScriptEntity) {
    viewModelScope.launch { repository.toggleFavorite(script.id, script.isFavorite) }
  }

  fun recordScriptCopied(scriptId: String) {
    viewModelScope.launch { repository.recordCopy(scriptId) }
  }

  fun addCustomScript(
    categoryId: Int,
    situation: String,
    scriptText: String,
    keywords: String,
    branchCode: String,
    needsVerification: Boolean,
    verificationNote: String,
    agentTip: String,
  ) {
    viewModelScope.launch {
      repository.addCustomScript(
        categoryId = categoryId,
        situation = situation,
        scriptText = scriptText,
        keywords = keywords,
        branchCode = branchCode,
        needsVerification = needsVerification,
        verificationNote = verificationNote,
        agentTip = agentTip,
      )
    }
  }

  fun deleteCustomScript(id: String) {
    viewModelScope.launch { repository.deleteCustomScript(id) }
  }

  fun updateOrderState(transform: (OrderBuilderState) -> OrderBuilderState) {
    orderState.update(transform)
  }

  fun resetOrderState() {
    orderState.value = OrderBuilderState()
  }

  fun buildIntakeMessage(): String {
    val o = orderState.value
    val base =
      buildString {
        appendLine("สรุปข้อมูลรับออเดอร์ (สาขา ${o.branch})")
        appendLine("• ผู้สั่ง: ${o.senderNamePhone.ifBlank { "[ระบุชื่อ-เบอร์ผู้สั่ง]" }}")
        appendLine("• ผู้รับ: ${o.recipientNamePhone.ifBlank { "[ระบุชื่อ-เบอร์ผู้รับ]" }}")
        appendLine("• ที่อยู่จัดส่ง: ${o.deliveryAddress.ifBlank { "[ระบุที่อยู่จัดส่ง]" }}")
        appendLine(
          "• วัน/เวลาจัดส่ง: ${o.deliveryDate.ifBlank { "[วันที่]" }} เวลา ${o.deliveryTime.ifBlank { "[เวลา]" }}"
        )
        appendLine("• สินค้า: ${o.itemName.ifBlank { "[ชื่อเซต]" }} x ${o.quantity} ชุด")
        appendLine("• สีโบว์: ${o.ribbonColor.ifBlank { "-" }}")
        appendLine("• ข้อความการ์ด: ${o.cardMessage.ifBlank { "-" }}")
        append("• เอกสาร/ใบเสร็จ: ${o.receiptType}")
        if (o.receiptType.contains("ใบกำกับภาษี")) {
          appendLine()
          appendLine("  - ชื่อบริษัท: ${o.taxCompanyName.ifBlank { "[ชื่อบริษัท]" }}")
          appendLine("  - เลขผู้เสียภาษี: ${o.taxId.ifBlank { "[13 หลัก]" }}")
          appendLine("  - ที่อยู่: ${o.taxAddress.ifBlank { "[ที่อยู่บริษัท]" }}")
          append("  - อีเมล: ${o.taxEmail.ifBlank { "[อีเมล]" }}")
        }
      }
    return base
  }

  fun buildOrderSummaryMessage(): String {
    val o = orderState.value
    return buildString {
      appendLine("ทางร้านขอสรุปยอดนะคะ")
      appendLine(
        "• ${o.itemName.ifBlank { "ชุดผลไม้" }} ${o.quantity} ชุด = ${formatBaht(o.itemsSubtotal)} บาท"
      )
      appendLine("• ค่าจัดส่ง = ${formatBaht(o.shippingFee)} บาท")
      appendLine("• ส่วนลด = ${formatBaht(o.discount)} บาท")
      appendLine("• ยอดรวมทั้งหมด = ${formatBaht(o.grandTotal)} บาท")
      if (o.deliveryDate.isNotBlank() || o.deliveryTime.isNotBlank()) {
        appendLine(
          "จัดส่งวันที่ ${o.deliveryDate.ifBlank { "-" }} เวลา ${o.deliveryTime.ifBlank { "-" }} (สาขา ${o.branch})"
        )
      }
      append("ลูกค้าสะดวกชำระค่าสินค้าช่องทางไหนดีคะ")
    }
  }

  companion object {
    fun formatBaht(amount: Int): String = "%,d".format(amount)

    fun extractPlaceholders(text: String): List<String> {
      val regex = Regex("\\[([^\\[\\]]+)]")
      return regex.findAll(text).map { it.groupValues[1] }.distinct().toList()
    }
  }
}
