package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AppSettings
import com.example.data.local.entity.UserEntity
import com.example.data.repository.ExpenseRepository
import com.example.ui.navigation.MainNavItems
import com.example.ui.navigation.Routes
import com.example.ui.screens.BudgetScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.TransactionFormScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.MainFinanceViewModel
import com.example.ui.viewmodel.SessionState
import com.example.util.BudgetNotifier
import com.example.util.TransactionType

@Composable
fun StudentExpenseRoot(
  appViewModel: AppViewModel,
  expenseRepository: ExpenseRepository,
) {
  val sessionState by appViewModel.sessionState.collectAsStateWithLifecycle()
  val settings by appViewModel.settings.collectAsStateWithLifecycle()

  when (val state = sessionState) {
    SessionState.Loading -> {
      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator()
      }
    }

    SessionState.Unauthenticated -> {
      val authNav = rememberNavController()
      NavHost(
        navController = authNav,
        startDestination = Routes.LOGIN,
      ) {
        composable(Routes.LOGIN) {
          LoginScreen(
            onLogin = appViewModel::login,
            onNavigateToRegister = {
              authNav.navigate(Routes.REGISTER) {
                launchSingleTop = true
              }
            },
          )
        }
        composable(Routes.REGISTER) {
          RegisterScreen(
            onRegister = appViewModel::register,
            onNavigateBackToLogin = { authNav.popBackStack() },
          )
        }
      }
    }

    is SessionState.Authenticated -> {
      AuthenticatedAppShell(
        user = state.user,
        settings = settings,
        appViewModel = appViewModel,
        expenseRepository = expenseRepository,
      )
    }
  }
}

@Composable
private fun AuthenticatedAppShell(
  user: UserEntity,
  settings: AppSettings,
  appViewModel: AppViewModel,
  expenseRepository: ExpenseRepository,
) {
  val context = LocalContext.current
  val financeViewModel: MainFinanceViewModel = viewModel(
    key = "finance_vm_${user.id}",
    factory = MainFinanceViewModel.Factory(user.id, expenseRepository),
  )

  var hasNotifPermission by remember {
    mutableStateOf(BudgetNotifier.hasNotificationPermission(context))
  }
  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    hasNotifPermission = granted
  }

  // Xin quyền thông báo trên Android 13+ nếu người dùng bật tính năng thông báo
  LaunchedEffect(Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      settings.notificationsEnabled &&
      !BudgetNotifier.hasNotificationPermission(context)
    ) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  fun requestNotifPermission() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route
  val isMainTab = MainNavItems.any { it.route == currentRoute }
  val showFab = currentRoute in setOf(Routes.HOME, Routes.TRANSACTIONS, Routes.BUDGET)

  val selectedYearMonth by financeViewModel.selectedYearMonth.collectAsStateWithLifecycle()
  val summary by financeViewModel.monthlySummary.collectAsStateWithLifecycle()
  val recentTransactions by financeViewModel.recentTransactions.collectAsStateWithLifecycle()
  val searchQuery by financeViewModel.searchQuery.collectAsStateWithLifecycle()
  val typeFilter by financeViewModel.typeFilter.collectAsStateWithLifecycle()
  val groupedTransactions by financeViewModel.groupedTransactions.collectAsStateWithLifecycle()
  val statsCategoryType by financeViewModel.statsCategoryType.collectAsStateWithLifecycle()
  val expenseBreakdown by financeViewModel.expenseBreakdown.collectAsStateWithLifecycle()
  val incomeBreakdown by financeViewModel.incomeBreakdown.collectAsStateWithLifecycle()
  val monthlyComparison by financeViewModel.monthlyComparison.collectAsStateWithLifecycle()
  val totalTxCount by financeViewModel.totalTransactionCount.collectAsStateWithLifecycle()

  fun navigateToTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      containerColor = MaterialTheme.colorScheme.background,
      bottomBar = {
        if (isMainTab && !useNavRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
          ) {
            MainNavItems.forEach { item ->
              val selected = currentRoute == item.route
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = {
                  Text(
                    text = item.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                modifier = Modifier.testTag("nav_tab_${item.route}"),
              )
            }
          }
        }
      },
      floatingActionButton = {
        if (showFab) {
          FloatingActionButton(
            onClick = {
              navController.navigate(Routes.transactionForm(defaultType = TransactionType.EXPENSE))
            },
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            modifier = Modifier
              .size(58.dp)
              .testTag("fab_add_transaction"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = "Thêm giao dịch mới",
              modifier = Modifier.size(28.dp),
            )
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (isMainTab && useNavRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            MainNavItems.forEach { item ->
              val selected = currentRoute == item.route
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label) },
                modifier = Modifier.testTag("rail_tab_${item.route}"),
              )
            }
          }
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxSize(),
          contentAlignment = Alignment.TopCenter,
        ) {
          NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier
              .widthIn(max = 720.dp)
              .fillMaxSize(),
          ) {
            composable(Routes.HOME) {
              HomeScreen(
                user = user,
                summary = summary,
                recentTransactions = recentTransactions,
                onPreviousMonth = financeViewModel::selectPreviousMonth,
                onNextMonth = financeViewModel::selectNextMonth,
                onQuickAdd = { defaultType ->
                  navController.navigate(Routes.transactionForm(defaultType = defaultType))
                },
                onEditTransaction = { txId ->
                  navController.navigate(Routes.transactionForm(txId = txId))
                },
                onNavigateToTransactions = { navigateToTab(Routes.TRANSACTIONS) },
                onNavigateToStatistics = { navigateToTab(Routes.STATISTICS) },
                onNavigateToBudget = { navigateToTab(Routes.BUDGET) },
                onNavigateToProfile = { navigateToTab(Routes.PROFILE) },
              )
            }

            composable(Routes.TRANSACTIONS) {
              TransactionsScreen(
                yearMonth = selectedYearMonth,
                searchQuery = searchQuery,
                typeFilter = typeFilter,
                dayGroups = groupedTransactions,
                onPreviousMonth = financeViewModel::selectPreviousMonth,
                onNextMonth = financeViewModel::selectNextMonth,
                onSearchQueryChange = financeViewModel::setSearchQuery,
                onTypeFilterChange = financeViewModel::setTypeFilter,
                onAddTransaction = {
                  navController.navigate(Routes.transactionForm(defaultType = TransactionType.EXPENSE))
                },
                onEditTransaction = { txId ->
                  navController.navigate(Routes.transactionForm(txId = txId))
                },
                onDeleteTransaction = { txId ->
                  financeViewModel.deleteTransaction(txId)
                },
              )
            }

            composable(Routes.STATISTICS) {
              StatisticsScreen(
                summary = summary,
                selectedCategoryType = statsCategoryType,
                expenseBreakdown = expenseBreakdown,
                incomeBreakdown = incomeBreakdown,
                monthlyComparison = monthlyComparison,
                onPreviousMonth = financeViewModel::selectPreviousMonth,
                onNextMonth = financeViewModel::selectNextMonth,
                onSelectCategoryType = financeViewModel::setStatsCategoryType,
                onAddTransaction = {
                  navController.navigate(Routes.transactionForm(defaultType = TransactionType.EXPENSE))
                },
              )
            }

            composable(Routes.BUDGET) {
              BudgetScreen(
                summary = summary,
                topExpenseCategories = expenseBreakdown,
                onPreviousMonth = financeViewModel::selectPreviousMonth,
                onNextMonth = financeViewModel::selectNextMonth,
                onSaveBudgetLimit = { limit, onDone ->
                  financeViewModel.saveBudgetLimit(limit, onDone)
                },
                onRequestNotificationPermission = ::requestNotifPermission,
                hasNotificationPermission = hasNotifPermission,
              )
            }

            composable(Routes.PROFILE) {
              ProfileScreen(
                user = user,
                totalTransactionCount = totalTxCount,
                settings = settings,
                hasNotificationPermission = hasNotifPermission,
                onToggleDarkMode = appViewModel::setDarkMode,
                onToggleNotifications = appViewModel::setNotificationsEnabled,
                onToggleAlert80 = appViewModel::setAlert80Enabled,
                onToggleAlert100 = appViewModel::setAlert100Enabled,
                onRequestNotificationPermission = ::requestNotifPermission,
                onChangePassword = { current, newPass ->
                  appViewModel.changePassword(user.id, current, newPass)
                },
                onUpdateFullName = { newName ->
                  appViewModel.updateFullName(user.id, newName)
                },
                onLogout = appViewModel::logout,
              )
            }

            composable(
              route = Routes.TRANSACTION_FORM_ROUTE,
              arguments = listOf(
                navArgument(Routes.ARG_TX_ID) {
                  type = NavType.LongType
                  defaultValue = -1L
                },
                navArgument(Routes.ARG_DEFAULT_TYPE) {
                  type = NavType.StringType
                  defaultValue = TransactionType.EXPENSE
                },
              ),
            ) { entry ->
              val txIdArg = entry.arguments?.getLong(Routes.ARG_TX_ID) ?: -1L
              val defaultTypeArg = entry.arguments?.getString(Routes.ARG_DEFAULT_TYPE)
                ?: TransactionType.EXPENSE
              TransactionFormScreen(
                editingTxId = txIdArg.takeIf { it > 0L },
                defaultType = defaultTypeArg,
                loadTransaction = financeViewModel::getTransactionById,
                onSave = financeViewModel::saveTransaction,
                onDelete = financeViewModel::deleteTransaction,
                onNavigateBack = { navController.popBackStack() },
              )
            }
          }
        }
      }
    }
  }
}
