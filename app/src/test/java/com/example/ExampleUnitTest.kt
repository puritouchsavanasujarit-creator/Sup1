package com.example

import com.example.data.seed.ScriptSeedData
import com.example.ui.viewmodel.OrderBuilderState
import com.example.ui.viewmodel.SupAgentViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun seedData_coversAll15CategoriesAndBranches() {
    assertEquals(15, ScriptSeedData.categories.size)
    val coveredCategoryIds = ScriptSeedData.initialScripts.map { it.categoryId }.toSet()
    assertEquals((1..15).toSet(), coveredCategoryIds)
    assertTrue(ScriptSeedData.initialScripts.any { it.branchCode == "PMF" })
    assertTrue(ScriptSeedData.initialScripts.any { it.branchCode == "UB" })
    assertTrue(ScriptSeedData.initialScripts.any { it.needsVerification })
    assertTrue(ScriptSeedData.initialScripts.any { it.isInternalTeam })
  }

  @Test
  fun placeholderExtraction_andOrderTotalCalculation_workCorrectly() {
    val placeholders =
      SupAgentViewModel.extractPlaceholders("ราคาเริ่มต้น [ราคาเริ่มต้น] บาท สำหรับ [ชื่อผลไม้]")
    assertEquals(listOf("ราคาเริ่มต้น", "ชื่อผลไม้"), placeholders)

    val order =
      OrderBuilderState(
        quantityText = "2",
        unitPriceText = "1500",
        shippingFeeText = "150",
        discountText = "400",
      )
    assertEquals(3000, order.itemsSubtotal)
    assertEquals(2750, order.grandTotal)
  }
}
