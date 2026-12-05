package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.ScriptEntity
import com.example.ui.components.AddCustomScriptDialog
import com.example.ui.components.ScriptDetailBottomSheet
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.OrderToolsScreen
import com.example.ui.screens.QaGuidelinesScreen
import com.example.ui.screens.ScriptSearchScreen
import com.example.ui.viewmodel.SupAgentViewModel
import kotlinx.coroutines.launch

const val ROUTE_SEARCH = "search"
const val ROUTE_CATEGORIES = "categories"
const val ROUTE_ORDER = "order"
const val ROUTE_QA = "qa"

private data class NavDestinationItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val navItems =
  listOf(
    NavDestinationItem(
      route = ROUTE_SEARCH,
      label = "ค้นหา",
      selectedIcon = Icons.Filled.Search,
      unselectedIcon = Icons.Outlined.Search,
      testTag = "nav_search",
    ),
    NavDestinationItem(
      route = ROUTE_CATEGORIES,
      label = "15 หมวด",
      selectedIcon = Icons.Filled.GridView,
      unselectedIcon = Icons.Outlined.GridView,
      testTag = "nav_categories",
    ),
    NavDestinationItem(
      route = ROUTE_ORDER,
      label = "รับออเดอร์",
      selectedIcon = Icons.AutoMirrored.Filled.Assignment,
      unselectedIcon = Icons.AutoMirrored.Outlined.Assignment,
      testTag = "nav_order",
    ),
    NavDestinationItem(
      route = ROUTE_QA,
      label = "QA & ทีม",
      selectedIcon = Icons.Filled.VerifiedUser,
      unselectedIcon = Icons.Outlined.VerifiedUser,
      testTag = "nav_qa",
    ),
  )

@Suppress("DEPRECATION")
@Composable
fun SupAgentApp(viewModel: SupAgentViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val currentRoute = currentDestination?.route ?: ROUTE_SEARCH

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val clipboardManager = LocalClipboardManager.current

  var selectedScript by remember { mutableStateOf<ScriptEntity?>(null) }
  var showAddDialog by remember { mutableStateOf(false) }

  fun copyToClipboard(message: String, textToCopy: String, scriptId: String? = null) {
    clipboardManager.setText(AnnotatedString(textToCopy))
    if (scriptId != null) {
      viewModel.recordScriptCopied(scriptId)
    }
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message)
    }
  }

  fun navigateToTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 680.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      floatingActionButton = {
        if (currentRoute == ROUTE_SEARCH) {
          FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.testTag("add_script_fab"),
          ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = "เพิ่มสคริปต์ใหม่")
          }
        }
      },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            navItems.forEach { item ->
              val selected =
                currentDestination?.hierarchy?.any { it.route == item.route } == true
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets(top = 8.dp)),
          ) {
            navItems.forEach { item ->
              val selected =
                currentDestination?.hierarchy?.any { it.route == item.route } == true
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          NavHost(
            navController = navController,
            startDestination = ROUTE_SEARCH,
            modifier = Modifier.fillMaxSize(),
          ) {
            composable(ROUTE_SEARCH) {
              ScriptSearchScreen(
                uiState = uiState,
                onQueryChange = viewModel::updateQuery,
                onSelectCategory = viewModel::selectCategory,
                onSelectBranch = viewModel::setBranchContext,
                onToggleOnlyVerify = viewModel::toggleOnlyVerification,
                onToggleOnlyFavorites = viewModel::toggleOnlyFavorites,
                onToggleIncludeInternal = viewModel::toggleIncludeInternal,
                onClearFilters = viewModel::clearAllFilters,
                onScriptClick = { selectedScript = it },
                onCopyScript = { script ->
                  val prefix =
                    if (script.needsVerification) "คัดลอก ${script.id} แล้ว (อย่าลืมตรวจข้อมูลล่าสุดก่อนส่ง)"
                    else "คัดลอกสคริปต์ ${script.id} แล้ว"
                  copyToClipboard(prefix, script.scriptText, script.id)
                },
                onToggleFavorite = viewModel::toggleFavorite,
              )
            }

            composable(ROUTE_CATEGORIES) {
              CategoriesScreen(
                uiState = uiState,
                onCategorySelected = { categoryId ->
                  viewModel.selectCategory(categoryId)
                  navigateToTab(ROUTE_SEARCH)
                },
              )
            }

            composable(ROUTE_ORDER) {
              OrderToolsScreen(
                orderState = uiState.orderState,
                intakePreview = viewModel.buildIntakeMessage(),
                summaryPreview = viewModel.buildOrderSummaryMessage(),
                onUpdateOrder = viewModel::updateOrderState,
                onResetOrder = viewModel::resetOrderState,
                onCopyText = { label, text -> copyToClipboard(label, text) },
              )
            }

            composable(ROUTE_QA) {
              QaGuidelinesScreen(
                uiState = uiState,
                onScriptClick = { selectedScript = it },
                onCopyScript = { script ->
                  copyToClipboard("คัดลอกสคริปต์ ${script.id} แล้ว", script.scriptText, script.id)
                },
                onToggleFavorite = viewModel::toggleFavorite,
              )
            }
          }
        }
      }
    }

    val activeScript = selectedScript?.let { current ->
      uiState.allScripts.find { it.id == current.id } ?: current
    }
    if (activeScript != null) {
      val category = uiState.categories.find { it.id == activeScript.categoryId }
      ScriptDetailBottomSheet(
        script = activeScript,
        category = category,
        onDismiss = { selectedScript = null },
        onCopyFinal = { finalText ->
          val msg =
            if (activeScript.needsVerification)
              "คัดลอก ${activeScript.id} แล้ว (อย่าลืมตรวจข้อมูลล่าสุดก่อนส่ง)"
            else "คัดลอกสคริปต์ ${activeScript.id} แล้ว"
          copyToClipboard(msg, finalText, activeScript.id)
          selectedScript = null
        },
        onToggleFavorite = { viewModel.toggleFavorite(activeScript) },
        onDeleteCustom =
          if (activeScript.isCustom) {
            {
              viewModel.deleteCustomScript(activeScript.id)
              selectedScript = null
              scope.launch { snackbarHostState.showSnackbar("ลบสคริปต์ ${activeScript.id} แล้ว") }
            }
          } else null,
      )
    }

    if (showAddDialog) {
      AddCustomScriptDialog(
        categories = uiState.categories,
        onDismiss = { showAddDialog = false },
        onSave = {
          categoryId,
          situation,
          scriptText,
          keywords,
          branchCode,
          needsVerification,
          verificationNote,
          agentTip ->
          viewModel.addCustomScript(
            categoryId = categoryId,
            situation = situation,
            scriptText = scriptText,
            keywords = keywords,
            branchCode = branchCode,
            needsVerification = needsVerification,
            verificationNote = verificationNote,
            agentTip = agentTip,
          )
          showAddDialog = false
          scope.launch { snackbarHostState.showSnackbar("บันทึกสคริปต์ใหม่เรียบร้อยแล้ว") }
        },
      )
    }
  }
}
