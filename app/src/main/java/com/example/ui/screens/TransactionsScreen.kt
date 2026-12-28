package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.TransactionDayGroup
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.FinanceTheme
import com.example.ui.viewmodel.TypeFilter
import com.example.util.Formatters

@Composable
fun TransactionsScreen(
  yearMonth: String,
  searchQuery: String,
  typeFilter: TypeFilter,
  dayGroups: List<TransactionDayGroup>,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onTypeFilterChange: (TypeFilter) -> Unit,
  onAddTransaction: () -> Unit,
  onEditTransaction: (Long) -> Unit,
  onDeleteTransaction: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  var pendingDeleteTx by remember { mutableStateOf<TransactionEntity?>(null) }

  pendingDeleteTx?.let { tx ->
    ConfirmDeleteDialog(
      transaction = tx,
      onConfirm = {
        onDeleteTransaction(tx.id)
        pendingDeleteTx = null
      },
      onDismiss = { pendingDeleteTx = null },
    )
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
  ) {
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = "Giao dịch",
      style = MaterialTheme.typography.headlineMedium,
      color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(modifier = Modifier.height(12.dp))

    MonthSelectorBar(
      yearMonth = yearMonth,
      onPreviousMonth = onPreviousMonth,
      onNextMonth = onNextMonth,
    )
    Spacer(modifier = Modifier.height(10.dp))

    OutlinedTextField(
      value = searchQuery,
      onValueChange = onSearchQueryChange,
      placeholder = { Text("Tìm theo ghi chú, danh mục, số tiền...") },
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = "Tìm kiếm",
          modifier = Modifier.size(20.dp),
        )
      },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(
            onClick = { onSearchQueryChange("") },
            modifier = Modifier.testTag("clear_search_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Xóa từ khóa tìm kiếm",
            )
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("transactions_search_input"),
    )

    Spacer(modifier = Modifier.height(6.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      TypeFilter.entries.forEach { filter ->
        FilterChip(
          selected = typeFilter == filter,
          onClick = { onTypeFilterChange(filter) },
          label = { Text(filter.label) },
          modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}"),
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    if (dayGroups.isEmpty()) {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
      ) {
        item {
          EmptyStateCard(
            title = if (searchQuery.isBlank() && typeFilter == TypeFilter.ALL) {
              "Tháng này chưa có giao dịch"
            } else {
              "Không tìm thấy giao dịch phù hợp"
            },
            description = if (searchQuery.isBlank() && typeFilter == TypeFilter.ALL) {
              "Hãy bắt đầu ghi chép các khoản thu chi để theo dõi dòng tiền rõ ràng hơn."
            } else {
              "Thử thay đổi bộ lọc hoặc từ khóa tìm kiếm khác."
            },
            actionLabel = if (searchQuery.isBlank() && typeFilter == TypeFilter.ALL) "Thêm giao dịch" else null,
            onActionClick = if (searchQuery.isBlank() && typeFilter == TypeFilter.ALL) onAddTransaction else null,
          )
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        dayGroups.forEach { group ->
          item(key = "header_${group.epochDay}") {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = Formatters.formatDateGroupHeader(group.epochDay),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (group.dayIncome > 0L) {
                  Text(
                    text = Formatters.formatVnd(group.dayIncome, showPlusSign = true),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = FinanceTheme.colors.income,
                  )
                }
                if (group.dayExpense > 0L) {
                  Text(
                    text = Formatters.formatVnd(-group.dayExpense),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = FinanceTheme.colors.expense,
                  )
                }
              }
            }
          }

          items(group.transactions, key = { it.id }) { tx ->
            TransactionRowCard(
              transaction = tx,
              onClick = { onEditTransaction(tx.id) },
              showActions = true,
              onDeleteClick = { pendingDeleteTx = tx },
            )
          }
        }
      }
    }
  }
}
