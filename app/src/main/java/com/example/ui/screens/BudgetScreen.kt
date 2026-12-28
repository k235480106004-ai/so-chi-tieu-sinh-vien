package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.BudgetAlertState
import com.example.data.model.CategoryBreakdown
import com.example.data.model.MonthlySummary
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonthSelectorBar
import com.example.ui.theme.FinanceTheme
import com.example.util.Formatters
import com.example.util.Validation

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetScreen(
  summary: MonthlySummary,
  topExpenseCategories: List<CategoryBreakdown>,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onSaveBudgetLimit: (Long, () -> Unit) -> Unit,
  onRequestNotificationPermission: () -> Unit,
  hasNotificationPermission: Boolean,
  modifier: Modifier = Modifier,
) {
  var limitDigits by remember(summary.yearMonth, summary.budgetLimit) {
    mutableStateOf(summary.budgetLimit?.toString().orEmpty())
  }
  var inputError by remember { mutableStateOf<String?>(null) }
  var savedMessage by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(summary.yearMonth) {
    inputError = null
    savedMessage = null
  }

  val statusColor = when (summary.alertState) {
    BudgetAlertState.EXCEEDED_100 -> FinanceTheme.colors.expense
    BudgetAlertState.WARNING_80 -> FinanceTheme.colors.warning
    BudgetAlertState.SAFE -> FinanceTheme.colors.income
    BudgetAlertState.NONE -> MaterialTheme.colorScheme.primary
  }

  val percentDisplay = (summary.budgetProgress * 100f).toInt().coerceAtLeast(0)

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Text(
        text = "Ngân sách tháng",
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

    // Banner cảnh báo 80% hoặc vượt 100%
    if (summary.alertState == BudgetAlertState.WARNING_80 || summary.alertState == BudgetAlertState.EXCEEDED_100) {
      item {
        val isExceeded = summary.alertState == BudgetAlertState.EXCEEDED_100
        val container = if (isExceeded) FinanceTheme.colors.expenseContainer else FinanceTheme.colors.warningContainer
        val content = if (isExceeded) FinanceTheme.colors.expense else FinanceTheme.colors.onWarningContainer
        val icon = if (isExceeded) Icons.Rounded.ErrorOutline else Icons.Rounded.WarningAmber
        val title = if (isExceeded) {
          "Cảnh báo: Đã vượt hạn mức chi tiêu!"
        } else {
          "Cảnh báo: Đã đạt $percentDisplay% hạn mức chi!"
        }
        val body = if (isExceeded) {
          val over = summary.totalExpense - (summary.budgetLimit ?: 0L)
          "Bạn đã chi vượt ${Formatters.formatVnd(over)} so với kế hoạch tháng này."
        } else {
          val rem = summary.budgetRemaining ?: 0L
          "Chỉ còn ${Formatters.formatVnd(rem)} cho phần còn lại của tháng. Hãy cân nhắc chi tiêu hợp lý."
        }

        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .testTag(if (isExceeded) "budget_alert_exceeded" else "budget_alert_80"),
          shape = RoundedCornerShape(20.dp),
          color = container,
          border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = statusColor,
              modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = content,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = content,
              )
            }
          }
        }
      }
    }

    // Thẻ tiến độ hạn mức tháng
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Savings,
                contentDescription = null,
                tint = statusColor,
              )
              Text(
                text = "Tiến độ chi tiêu",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            if (summary.budgetLimit != null) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = statusColor.copy(alpha = 0.14f),
              ) {
                Text(
                  text = "$percentDisplay%",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = statusColor,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
          }

          if (summary.budgetLimit == null) {
            Text(
              text = "Bạn chưa đặt hạn mức chi cho ${Formatters.formatMonthYear(summary.yearMonth)}. Thiết lập ngay bên dưới để nhận cảnh báo khi đạt 80% và khi vượt hạn mức.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            val remaining = summary.budgetRemaining ?: 0L
            LinearProgressIndicator(
              progress = { summary.budgetProgress.coerceIn(0f, 1f) },
              color = statusColor,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
              strokeCap = StrokeCap.Round,
              modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(CircleShape),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              BudgetMetricColumn(
                label = "Hạn mức",
                value = Formatters.formatVnd(summary.budgetLimit),
                valueColor = MaterialTheme.colorScheme.onSurface,
              )
              BudgetMetricColumn(
                label = "Đã chi",
                value = Formatters.formatVnd(summary.totalExpense),
                valueColor = statusColor,
              )
              BudgetMetricColumn(
                label = if (remaining >= 0L) "Còn lại" else "Đã vượt",
                value = Formatters.formatVnd(if (remaining >= 0L) remaining else -remaining),
                valueColor = if (remaining >= 0L) FinanceTheme.colors.income else FinanceTheme.colors.expense,
              )
            }
          }
        }
      }
    }

    // Form đặt / cập nhật hạn mức chi tháng
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = if (summary.budgetLimit == null) "Đặt hạn mức tháng" else "Cập nhật hạn mức tháng",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )

          OutlinedTextField(
            value = limitDigits,
            onValueChange = { raw ->
              limitDigits = raw.filter { it.isDigit() }.take(12)
              inputError = null
              savedMessage = null
            },
            label = { Text("Hạn mức chi tiêu (VNĐ)") },
            placeholder = { Text("Ví dụ: 3000000") },
            suffix = { Text("đ") },
            isError = inputError != null,
            supportingText = {
              val err = inputError
              if (err != null) {
                Text(err)
              } else {
                val parsed = Validation.parseAmountDigits(limitDigits)
                Text(
                  if (parsed != null && parsed > 0L) {
                    "Hạn mức: ${Formatters.formatVnd(parsed)}"
                  } else {
                    "Gợi ý sinh viên: 2.000.000 đ – 5.000.000 đ / tháng"
                  }
                )
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("budget_limit_input"),
          )

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf(2_000_000L, 3_000_000L, 4_000_000L, 5_000_000L).forEach { preset ->
              OutlinedButton(
                onClick = {
                  limitDigits = preset.toString()
                  inputError = null
                  savedMessage = null
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("budget_preset_$preset"),
              ) {
                Text(Formatters.formatVndShort(preset))
              }
            }
          }

          if (savedMessage != null) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = FinanceTheme.colors.income,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = savedMessage.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = FinanceTheme.colors.income,
              )
            }
          }

          Button(
            onClick = {
              val err = Validation.validateAmount(limitDigits)
              if (err != null) {
                inputError = err
                return@Button
              }
              val value = Validation.parseAmountDigits(limitDigits) ?: return@Button
              onSaveBudgetLimit(value) {
                savedMessage = "Đã lưu hạn mức ${Formatters.formatVnd(value)} cho ${Formatters.formatMonthYear(summary.yearMonth)}."
              }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("budget_save_button"),
          ) {
            Text("Lưu hạn mức")
          }

          if (!hasNotificationPermission) {
            OutlinedButton(
              onClick = onRequestNotificationPermission,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("budget_enable_notif_button"),
            ) {
              Text("Cấp quyền thông báo cảnh báo")
            }
          }
        }
      }
    }

    // Top danh mục chi tiêu trong tháng
    item {
      Text(
        text = "Danh mục chi nhiều nhất",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    if (topExpenseCategories.isEmpty()) {
      item {
        EmptyStateCard(
          title = "Chưa có khoản chi nào",
          description = "Danh sách danh mục chi nhiều nhất trong tháng sẽ hiển thị tại đây.",
          showIllustration = false,
        )
      }
    } else {
      items(topExpenseCategories.take(5), key = { it.category.id }) { item ->
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(item.category.containerColor),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = item.category.icon,
                contentDescription = item.category.name,
                tint = item.category.color,
                modifier = Modifier.size(20.dp),
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = item.category.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${item.transactionCount} giao dịch • ${String.format("%.1f", item.percentage)}%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = Formatters.formatVnd(item.amount),
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = FinanceTheme.colors.expense,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun BudgetMetricColumn(
  label: String,
  value: String,
  valueColor: androidx.compose.ui.graphics.Color,
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = valueColor,
    )
  }
}
