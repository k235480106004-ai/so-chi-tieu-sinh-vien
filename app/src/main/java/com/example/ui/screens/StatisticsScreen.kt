package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryBreakdown
import com.example.data.model.MonthlyComparisonPoint
import com.example.data.model.MonthlySummary
import com.example.ui.components.CategoryDonutChartCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.IncomeExpenseSummaryChartCard
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.MonthlyComparisonBarChartCard
import com.example.util.TransactionType

@Composable
fun StatisticsScreen(
  summary: MonthlySummary,
  selectedCategoryType: String,
  expenseBreakdown: List<CategoryBreakdown>,
  incomeBreakdown: List<CategoryBreakdown>,
  monthlyComparison: List<MonthlyComparisonPoint>,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onSelectCategoryType: (String) -> Unit,
  onAddTransaction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val activeBreakdown = if (selectedCategoryType == TransactionType.INCOME) {
    incomeBreakdown
  } else {
    expenseBreakdown
  }
  val hasAnyData = summary.totalIncome > 0L || summary.totalExpense > 0L
  val hasComparisonData = monthlyComparison.any { it.income > 0L || it.expense > 0L }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Text(
        text = "Thống kê",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    item {
      MonthSelectorBar(
        yearMonth = summary.yearMonth,
        onPreviousMonth = onPreviousMonth,
        onNextMonth = onNextMonth,
      )
    }

    item {
      IncomeExpenseSummaryChartCard(
        income = summary.totalIncome,
        expense = summary.totalExpense,
      )
    }

    // Chuyển đổi biểu đồ danh mục Chi tiêu / Thu nhập
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        FilterChip(
          selected = selectedCategoryType == TransactionType.EXPENSE,
          onClick = { onSelectCategoryType(TransactionType.EXPENSE) },
          label = { Text("Cơ cấu chi tiêu") },
          modifier = Modifier.testTag("stats_filter_expense"),
        )
        FilterChip(
          selected = selectedCategoryType == TransactionType.INCOME,
          onClick = { onSelectCategoryType(TransactionType.INCOME) },
          label = { Text("Cơ cấu thu nhập") },
          modifier = Modifier.testTag("stats_filter_income"),
        )
      }
    }

    item {
      if (activeBreakdown.isEmpty()) {
        EmptyStateCard(
          title = if (selectedCategoryType == TransactionType.INCOME) {
            "Chưa có dữ liệu thu nhập"
          } else {
            "Chưa có dữ liệu chi tiêu"
          },
          description = "Biểu đồ tròn phân bổ theo danh mục sẽ hiển thị khi bạn thêm giao dịch trong tháng này.",
          actionLabel = if (!hasAnyData) "Thêm giao dịch đầu tiên" else null,
          onActionClick = if (!hasAnyData) onAddTransaction else null,
        )
      } else {
        CategoryDonutChartCard(
          title = if (selectedCategoryType == TransactionType.INCOME) {
            "Thu nhập theo danh mục"
          } else {
            "Chi tiêu theo danh mục"
          },
          centerLabel = if (selectedCategoryType == TransactionType.INCOME) "Tổng thu" else "Tổng chi",
          breakdowns = activeBreakdown,
        )
      }
    }

    item {
      if (hasComparisonData) {
        MonthlyComparisonBarChartCard(points = monthlyComparison)
      } else {
        EmptyStateCard(
          title = "Chưa có dữ liệu so sánh",
          description = "Biểu đồ cột so sánh thu chi giữa 6 tháng gần đây sẽ xuất hiện khi có giao dịch.",
          showIllustration = false,
        )
      }
    }

    item {
      Spacer(modifier = Modifier.height(4.dp))
    }
  }
}
