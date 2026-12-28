package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.BudgetAlertState
import com.example.data.model.CategoryBreakdown
import com.example.data.model.MonthlyComparisonPoint
import com.example.data.model.MonthlySummary
import com.example.data.model.TransactionDayGroup
import com.example.data.repository.ExpenseRepository
import com.example.util.Categories
import com.example.util.DateUtils
import com.example.util.TransactionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TypeFilter(val label: String) {
  ALL("Tất cả"),
  EXPENSE("Chi tiêu"),
  INCOME("Thu nhập"),
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainFinanceViewModel(
  private val userId: Long,
  private val expenseRepository: ExpenseRepository,
) : ViewModel() {

  private val _selectedYearMonth = MutableStateFlow(DateUtils.currentYearMonth())
  val selectedYearMonth: StateFlow<String> = _selectedYearMonth.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _typeFilter = MutableStateFlow(TypeFilter.ALL)
  val typeFilter: StateFlow<TypeFilter> = _typeFilter.asStateFlow()

  private val _statsCategoryType = MutableStateFlow(TransactionType.EXPENSE)
  val statsCategoryType: StateFlow<String> = _statsCategoryType.asStateFlow()

  val monthlySummary: StateFlow<MonthlySummary> = _selectedYearMonth
    .flatMapLatest { ym -> expenseRepository.observeMonthlySummary(userId, ym) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = MonthlySummary(
        yearMonth = DateUtils.currentYearMonth(),
        totalIncome = 0L,
        totalExpense = 0L,
        balance = 0L,
        budgetLimit = null,
        budgetProgress = 0f,
        budgetRemaining = null,
        alertState = BudgetAlertState.NONE,
      ),
    )

  val monthTransactions: StateFlow<List<TransactionEntity>> = _selectedYearMonth
    .flatMapLatest { ym -> expenseRepository.observeTransactionsByMonth(userId, ym) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val recentTransactions: StateFlow<List<TransactionEntity>> = monthTransactions
    .map { it.take(5) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val groupedTransactions: StateFlow<List<TransactionDayGroup>> = combine(
    monthTransactions,
    _searchQuery,
    _typeFilter,
  ) { list, query, filter ->
    val cleanQuery = query.trim().lowercase()
    val filtered = list.filter { tx ->
      val matchesType = when (filter) {
        TypeFilter.ALL -> true
        TypeFilter.EXPENSE -> tx.type == TransactionType.EXPENSE
        TypeFilter.INCOME -> tx.type == TransactionType.INCOME
      }
      val matchesQuery = if (cleanQuery.isEmpty()) {
        true
      } else {
        val categoryName = Categories.findById(tx.categoryId).name.lowercase()
        tx.note.lowercase().contains(cleanQuery) ||
          categoryName.contains(cleanQuery) ||
          tx.amount.toString().contains(cleanQuery)
      }
      matchesType && matchesQuery
    }

    filtered
      .groupBy { it.dateEpochDay }
      .entries
      .sortedByDescending { it.key }
      .map { (epochDay, dayTxs) ->
        TransactionDayGroup(
          epochDay = epochDay,
          dayIncome = dayTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
          dayExpense = dayTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
          transactions = dayTxs,
        )
      }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyList(),
  )

  val expenseBreakdown: StateFlow<List<CategoryBreakdown>> = monthTransactions
    .map { ExpenseRepository.buildCategoryBreakdown(it, TransactionType.EXPENSE) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val incomeBreakdown: StateFlow<List<CategoryBreakdown>> = monthTransactions
    .map { ExpenseRepository.buildCategoryBreakdown(it, TransactionType.INCOME) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val monthlyComparison: StateFlow<List<MonthlyComparisonPoint>> = _selectedYearMonth
    .flatMapLatest { ym -> expenseRepository.observeRecentMonthsComparison(userId, ym, 6) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val totalTransactionCount: StateFlow<Int> = expenseRepository.observeTransactionCount(userId)
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = 0,
    )

  fun selectPreviousMonth() {
    _selectedYearMonth.value = DateUtils.shiftYearMonth(_selectedYearMonth.value, -1)
  }

  fun selectNextMonth() {
    _selectedYearMonth.value = DateUtils.shiftYearMonth(_selectedYearMonth.value, 1)
  }

  fun selectCurrentMonth() {
    _selectedYearMonth.value = DateUtils.currentYearMonth()
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setTypeFilter(filter: TypeFilter) {
    _typeFilter.value = filter
  }

  fun setStatsCategoryType(type: String) {
    _statsCategoryType.value = type
  }

  suspend fun getTransactionById(id: Long): TransactionEntity? =
    expenseRepository.getTransactionById(id, userId)

  fun saveTransaction(
    editingId: Long?,
    type: String,
    amount: Long,
    categoryId: String,
    dateEpochDay: Long,
    note: String,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      if (editingId != null && editingId > 0L) {
        expenseRepository.updateTransaction(
          userId = userId,
          id = editingId,
          type = type,
          amount = amount,
          categoryId = categoryId,
          dateEpochDay = dateEpochDay,
          note = note,
        )
      } else {
        expenseRepository.addTransaction(
          userId = userId,
          type = type,
          amount = amount,
          categoryId = categoryId,
          dateEpochDay = dateEpochDay,
          note = note,
        )
      }
      _selectedYearMonth.value = DateUtils.epochDayToYearMonth(dateEpochDay)
      onDone()
    }
  }

  fun deleteTransaction(id: Long, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      expenseRepository.deleteTransaction(id, userId)
      onDone()
    }
  }

  fun saveBudgetLimit(limitAmount: Long, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      expenseRepository.saveBudgetLimit(
        userId = userId,
        yearMonth = _selectedYearMonth.value,
        limitAmount = limitAmount,
      )
      onDone()
    }
  }

  class Factory(
    private val userId: Long,
    private val expenseRepository: ExpenseRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return MainFinanceViewModel(userId, expenseRepository) as T
    }
  }
}
