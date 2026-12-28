package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.ui.graphics.vector.ImageVector

object Routes {
  const val LOGIN = "login"
  const val REGISTER = "register"

  const val HOME = "home"
  const val TRANSACTIONS = "transactions"
  const val STATISTICS = "statistics"
  const val BUDGET = "budget"
  const val PROFILE = "profile"

  const val TRANSACTION_FORM = "transaction_form"
  const val ARG_TX_ID = "txId"
  const val ARG_DEFAULT_TYPE = "defaultType"
  const val TRANSACTION_FORM_ROUTE =
    "$TRANSACTION_FORM?$ARG_TX_ID={$ARG_TX_ID}&$ARG_DEFAULT_TYPE={$ARG_DEFAULT_TYPE}"

  fun transactionForm(txId: Long = -1L, defaultType: String = "EXPENSE"): String =
    "$TRANSACTION_FORM?$ARG_TX_ID=$txId&$ARG_DEFAULT_TYPE=$defaultType"
}

data class BottomNavItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

val MainNavItems: List<BottomNavItem> = listOf(
  BottomNavItem(
    route = Routes.HOME,
    label = "Trang chủ",
    selectedIcon = Icons.Rounded.Home,
    unselectedIcon = Icons.Outlined.Home,
  ),
  BottomNavItem(
    route = Routes.TRANSACTIONS,
    label = "Giao dịch",
    selectedIcon = Icons.Rounded.ReceiptLong,
    unselectedIcon = Icons.Outlined.ReceiptLong,
  ),
  BottomNavItem(
    route = Routes.STATISTICS,
    label = "Thống kê",
    selectedIcon = Icons.Rounded.BarChart,
    unselectedIcon = Icons.Outlined.BarChart,
  ),
  BottomNavItem(
    route = Routes.BUDGET,
    label = "Ngân sách",
    selectedIcon = Icons.Rounded.AccountBalanceWallet,
    unselectedIcon = Icons.Outlined.AccountBalanceWallet,
  ),
  BottomNavItem(
    route = Routes.PROFILE,
    label = "Cá nhân",
    selectedIcon = Icons.Rounded.Person,
    unselectedIcon = Icons.Outlined.Person,
  ),
)
