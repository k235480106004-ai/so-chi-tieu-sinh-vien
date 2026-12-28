package com.example.data.model

import com.example.data.local.entity.BudgetEntity
import com.example.data.local.entity.TransactionEntity
import com.example.util.CategoryInfo

data class MonthlySummary(
  val yearMonth: String,
  val totalIncome: Long,
  val totalExpense: Long,
  val balance: Long,
  val budgetLimit: Long?,
  val budgetProgress: Float,
  val budgetRemaining: Long?,
  val alertState: BudgetAlertState,
)

enum class BudgetAlertState {
  NONE,
  SAFE,
  WARNING_80,
  EXCEEDED_100,
}

data class CategoryBreakdown(
  val category: CategoryInfo,
  val amount: Long,
  val percentage: Float,
  val transactionCount: Int,
)

data class MonthlyComparisonPoint(
  val yearMonth: String,
  val income: Long,
  val expense: Long,
)

data class TransactionDayGroup(
  val epochDay: Long,
  val dayIncome: Long,
  val dayExpense: Long,
  val transactions: List<TransactionEntity>,
)

fun computeBudgetStatus(spent: Long, budget: BudgetEntity?): Triple<Float, Long?, BudgetAlertState> {
  val limit = budget?.limitAmount?.takeIf { it > 0L } ?: return Triple(0f, null, BudgetAlertState.NONE)
  val ratio = spent.toFloat() / limit.toFloat()
  val remaining = limit - spent
  val state = when {
    spent >= limit -> BudgetAlertState.EXCEEDED_100
    ratio >= 0.8f -> BudgetAlertState.WARNING_80
    else -> BudgetAlertState.SAFE
  }
  return Triple(ratio, remaining, state)
}
