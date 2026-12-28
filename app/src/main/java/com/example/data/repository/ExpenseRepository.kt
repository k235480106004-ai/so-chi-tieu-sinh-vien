package com.example.data.repository

import android.content.Context
import com.example.data.local.SessionPreferences
import com.example.data.local.dao.BudgetDao
import com.example.data.local.dao.TransactionDao
import com.example.data.local.entity.BudgetEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.BudgetAlertState
import com.example.data.model.CategoryBreakdown
import com.example.data.model.MonthlyComparisonPoint
import com.example.data.model.MonthlySummary
import com.example.data.model.computeBudgetStatus
import com.example.util.BudgetNotifier
import com.example.util.Categories
import com.example.util.DateUtils
import com.example.util.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ExpenseRepository(
  private val context: Context,
  private val transactionDao: TransactionDao,
  private val budgetDao: BudgetDao,
  private val preferences: SessionPreferences,
) {
  fun observeTransactionsByMonth(
    userId: Long,
    yearMonth: String,
  ): Flow<List<TransactionEntity>> {
    val (start, end) = DateUtils.monthEpochDayRange(yearMonth)
    return transactionDao.observeByMonth(userId, start, end)
  }

  fun observeAllTransactions(userId: Long): Flow<List<TransactionEntity>> =
    transactionDao.observeAllForUser(userId)

  fun observeTransactionCount(userId: Long): Flow<Int> =
    transactionDao.observeCountForUser(userId)

  fun observeBudget(userId: Long, yearMonth: String): Flow<BudgetEntity?> =
    budgetDao.observeBudget(userId, yearMonth)

  fun observeMonthlySummary(
    userId: Long,
    yearMonth: String,
  ): Flow<MonthlySummary> {
    return combine(
      observeTransactionsByMonth(userId, yearMonth),
      observeBudget(userId, yearMonth),
    ) { transactions, budget ->
      val income = transactions
        .filter { it.type == TransactionType.INCOME }
        .sumOf { it.amount }
      val expense = transactions
        .filter { it.type == TransactionType.EXPENSE }
        .sumOf { it.amount }
      val (ratio, remaining, state) = computeBudgetStatus(expense, budget)
      MonthlySummary(
        yearMonth = yearMonth,
        totalIncome = income,
        totalExpense = expense,
        balance = income - expense,
        budgetLimit = budget?.limitAmount?.takeIf { it > 0L },
        budgetProgress = ratio,
        budgetRemaining = remaining,
        alertState = state,
      )
    }
  }

  fun observeRecentMonthsComparison(
    userId: Long,
    endYearMonth: String,
    monthCount: Int = 6,
  ): Flow<List<MonthlyComparisonPoint>> {
    val months = DateUtils.recentMonths(endYearMonth, monthCount)
    val startEpoch = DateUtils.monthEpochDayRange(months.first()).first
    val endEpoch = DateUtils.monthEpochDayRange(months.last()).second
    return transactionDao.observeAllForUser(userId).map { all ->
      val inRange = all.filter { it.dateEpochDay in startEpoch..endEpoch }
      val grouped = inRange.groupBy { DateUtils.epochDayToYearMonth(it.dateEpochDay) }
      months.map { ym ->
        val list = grouped[ym].orEmpty()
        MonthlyComparisonPoint(
          yearMonth = ym,
          income = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
          expense = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
        )
      }
    }
  }

  suspend fun getTransactionById(id: Long, userId: Long): TransactionEntity? =
    withContext(Dispatchers.IO) {
      transactionDao.getById(id, userId)
    }

  suspend fun addTransaction(
    userId: Long,
    type: String,
    amount: Long,
    categoryId: String,
    dateEpochDay: Long,
    note: String,
  ): Long = withContext(Dispatchers.IO) {
    val now = System.currentTimeMillis()
    val tx = TransactionEntity(
      userId = userId,
      type = type,
      amount = amount,
      categoryId = categoryId,
      dateEpochDay = dateEpochDay,
      note = note.trim(),
      createdAt = now,
      updatedAt = now,
    )
    val id = transactionDao.insert(tx)
    if (type == TransactionType.EXPENSE) {
      checkAndTriggerBudgetAlert(userId, DateUtils.epochDayToYearMonth(dateEpochDay))
    }
    id
  }

  suspend fun updateTransaction(
    userId: Long,
    id: Long,
    type: String,
    amount: Long,
    categoryId: String,
    dateEpochDay: Long,
    note: String,
  ) = withContext(Dispatchers.IO) {
    val existing = transactionDao.getById(id, userId) ?: return@withContext
    val oldMonth = DateUtils.epochDayToYearMonth(existing.dateEpochDay)
    val newMonth = DateUtils.epochDayToYearMonth(dateEpochDay)
    val updated = existing.copy(
      type = type,
      amount = amount,
      categoryId = categoryId,
      dateEpochDay = dateEpochDay,
      note = note.trim(),
      updatedAt = System.currentTimeMillis(),
    )
    transactionDao.update(updated)
    checkAndTriggerBudgetAlert(userId, newMonth)
    if (oldMonth != newMonth) {
      syncBudgetFlagsWithoutNotify(userId, oldMonth)
    }
  }

  suspend fun deleteTransaction(id: Long, userId: Long) = withContext(Dispatchers.IO) {
    val existing = transactionDao.getById(id, userId) ?: return@withContext
    val month = DateUtils.epochDayToYearMonth(existing.dateEpochDay)
    transactionDao.deleteById(id, userId)
    syncBudgetFlagsWithoutNotify(userId, month)
  }

  suspend fun saveBudgetLimit(
    userId: Long,
    yearMonth: String,
    limitAmount: Long,
  ) = withContext(Dispatchers.IO) {
    val existing = budgetDao.getBudget(userId, yearMonth)
    val entity = BudgetEntity(
      id = existing?.id ?: 0L,
      userId = userId,
      yearMonth = yearMonth,
      limitAmount = limitAmount,
      alert80Notified = false,
      alert100Notified = false,
    )
    budgetDao.upsert(entity)
    checkAndTriggerBudgetAlert(userId, yearMonth)
  }

  private suspend fun syncBudgetFlagsWithoutNotify(userId: Long, yearMonth: String) {
    val budget = budgetDao.getBudget(userId, yearMonth) ?: return
    val spent = getMonthlyExpenseTotal(userId, yearMonth)
    val limit = budget.limitAmount
    if (limit <= 0L) return
    val is80 = spent >= (limit * 0.8)
    val is100 = spent >= limit
    budgetDao.updateAlertFlags(
      userId = userId,
      yearMonth = yearMonth,
      alert80 = budget.alert80Notified && is80,
      alert100 = budget.alert100Notified && is100,
    )
  }

  private suspend fun checkAndTriggerBudgetAlert(userId: Long, yearMonth: String) {
    val budget = budgetDao.getBudget(userId, yearMonth) ?: return
    val limit = budget.limitAmount
    if (limit <= 0L) return
    val spent = getMonthlyExpenseTotal(userId, yearMonth)
    val settings = preferences.settingsFlow.first()

    val ratio = spent.toDouble() / limit.toDouble()
    var flag80 = budget.alert80Notified
    var flag100 = budget.alert100Notified

    if (spent >= limit) {
      if (!flag100 && settings.notificationsEnabled && settings.alert100Enabled) {
        BudgetNotifier.notifyExceededLimit(context, yearMonth, spent, limit)
        flag100 = true
        flag80 = true
      }
    } else if (ratio >= 0.8) {
      flag100 = false
      if (!flag80 && settings.notificationsEnabled && settings.alert80Enabled) {
        BudgetNotifier.notifyNearLimit(context, yearMonth, spent, limit)
        flag80 = true
      }
    } else {
      flag80 = false
      flag100 = false
    }

    if (flag80 != budget.alert80Notified || flag100 != budget.alert100Notified) {
      budgetDao.updateAlertFlags(userId, yearMonth, flag80, flag100)
    }
  }

  private suspend fun getMonthlyExpenseTotal(userId: Long, yearMonth: String): Long {
    val (start, end) = DateUtils.monthEpochDayRange(yearMonth)
    return transactionDao.getByDateRange(userId, start, end)
      .filter { it.type == TransactionType.EXPENSE }
      .sumOf { it.amount }
  }

  companion object {
    fun buildCategoryBreakdown(
      transactions: List<TransactionEntity>,
      type: String,
    ): List<CategoryBreakdown> {
      val filtered = transactions.filter { it.type == type }
      val total = filtered.sumOf { it.amount }
      if (total <= 0L) return emptyList()
      return filtered
        .groupBy { it.categoryId }
        .map { (categoryId, list) ->
          val amount = list.sumOf { it.amount }
          CategoryBreakdown(
            category = Categories.findById(categoryId),
            amount = amount,
            percentage = (amount.toFloat() / total.toFloat()) * 100f,
            transactionCount = list.size,
          )
        }
        .sortedByDescending { it.amount }
    }
  }
}
