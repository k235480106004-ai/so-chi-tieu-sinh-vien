package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.UserEntity
import com.example.data.model.BudgetAlertState
import com.example.data.model.MonthlySummary
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.FinanceTheme
import com.example.util.Formatters
import com.example.util.TransactionType

@Composable
fun HomeScreen(
  user: UserEntity,
  summary: MonthlySummary,
  recentTransactions: List<TransactionEntity>,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onQuickAdd: (String) -> Unit,
  onEditTransaction: (Long) -> Unit,
  onNavigateToTransactions: () -> Unit,
  onNavigateToStatistics: () -> Unit,
  onNavigateToBudget: () -> Unit,
  onNavigateToProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val previewAvatar = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_student_avatar)
  } else {
    null
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Header chào sinh viên
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Xin chào,",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = user.fullName,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Surface(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onNavigateToProfile)
            .testTag("home_avatar_button"),
          shape = CircleShape,
          border = BorderStroke(2.dp, MaterialTheme.colorScheme.primaryContainer),
        ) {
          AsyncImage(
            model = R.drawable.img_student_avatar,
            contentDescription = "Mở trang cá nhân",
            placeholder = previewAvatar,
            error = previewAvatar,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }

    // Chọn tháng
    item {
      MonthSelectorBar(
        yearMonth = summary.yearMonth,
        onPreviousMonth = onPreviousMonth,
        onNextMonth = onNextMonth,
      )
    }

    // Thẻ Hero Số dư + Thu / Chi
    item {
      BalanceHeroCard(summary = summary)
    }

    // Thẻ ngân sách tháng còn lại
    item {
      BudgetSnapshotCard(
        summary = summary,
        onClick = onNavigateToBudget,
      )
    }

    // Thao tác nhanh
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        QuickActionChip(
          label = "Thêm chi",
          icon = Icons.Rounded.Remove,
          tint = FinanceTheme.colors.expense,
          container = FinanceTheme.colors.expenseContainer,
          onClick = { onQuickAdd(TransactionType.EXPENSE) },
          modifier = Modifier
            .weight(1f)
            .testTag("home_quick_expense"),
        )
        QuickActionChip(
          label = "Thêm thu",
          icon = Icons.Rounded.Add,
          tint = FinanceTheme.colors.income,
          container = FinanceTheme.colors.incomeContainer,
          onClick = { onQuickAdd(TransactionType.INCOME) },
          modifier = Modifier
            .weight(1f)
            .testTag("home_quick_income"),
        )
        QuickActionChip(
          label = "Thống kê",
          icon = Icons.Rounded.BarChart,
          tint = MaterialTheme.colorScheme.secondary,
          container = MaterialTheme.colorScheme.secondaryContainer,
          onClick = onNavigateToStatistics,
          modifier = Modifier
            .weight(1f)
            .testTag("home_quick_stats"),
        )
      }
    }

    // Tiêu đề giao dịch gần đây
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Giao dịch gần đây",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        if (recentTransactions.isNotEmpty()) {
          TextButton(
            onClick = onNavigateToTransactions,
            modifier = Modifier.testTag("home_view_all_tx"),
          ) {
            Text("Xem tất cả")
          }
        }
      }
    }

    if (recentTransactions.isEmpty()) {
      item {
        EmptyStateCard(
          title = "Chưa có giao dịch trong tháng này",
          description = "Nhấn nút \"+\" bên dưới để ghi lại khoản thu hoặc chi đầu tiên của bạn.",
          actionLabel = "Thêm giao dịch ngay",
          onActionClick = { onQuickAdd(TransactionType.EXPENSE) },
        )
      }
    } else {
      items(recentTransactions, key = { it.id }) { tx ->
        TransactionRowCard(
          transaction = tx,
          onClick = { onEditTransaction(tx.id) },
          showDate = true,
        )
      }
    }
  }
}

@Composable
private fun BalanceHeroCard(summary: MonthlySummary) {
  val heroBrush = Brush.linearGradient(
    colors = listOf(FinanceTheme.colors.heroStart, FinanceTheme.colors.heroEnd),
  )

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(26.dp))
      .background(heroBrush)
      .padding(20.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
        text = "Số dư tháng ${summary.yearMonth.takeLast(2)}/${summary.yearMonth.take(4)}",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White.copy(alpha = 0.88f),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = Formatters.formatVnd(summary.balance),
        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(18.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        HeroMiniMetric(
          label = "Tổng thu",
          amount = Formatters.formatVnd(summary.totalIncome),
          icon = Icons.AutoMirrored.Rounded.TrendingUp,
          modifier = Modifier.weight(1f),
        )
        HeroMiniMetric(
          label = "Tổng chi",
          amount = Formatters.formatVnd(summary.totalExpense),
          icon = Icons.AutoMirrored.Rounded.TrendingDown,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun HeroMiniMetric(
  label: String,
  amount: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = Color.White.copy(alpha = 0.16f),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(32.dp)
          .clip(CircleShape)
          .background(Color.White.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(18.dp),
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = Color.White.copy(alpha = 0.85f),
        )
        Text(
          text = amount,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun BudgetSnapshotCard(
  summary: MonthlySummary,
  onClick: () -> Unit,
) {
  val limit = summary.budgetLimit
  val (statusColor, statusContainer, badgeText) = when (summary.alertState) {
    BudgetAlertState.EXCEEDED_100 -> Triple(
      FinanceTheme.colors.expense,
      FinanceTheme.colors.expenseContainer,
      "Đã vượt hạn mức!",
    )
    BudgetAlertState.WARNING_80 -> Triple(
      FinanceTheme.colors.warning,
      FinanceTheme.colors.warningContainer,
      "Sắp chạm hạn mức",
    )
    BudgetAlertState.SAFE -> Triple(
      FinanceTheme.colors.income,
      FinanceTheme.colors.incomeContainer,
      "Trong tầm kiểm soát",
    )
    BudgetAlertState.NONE -> Triple(
      MaterialTheme.colorScheme.primary,
      MaterialTheme.colorScheme.primaryContainer,
      "Chưa đặt hạn mức",
    )
  }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(22.dp))
      .clickable(onClick = onClick)
      .testTag("home_budget_card"),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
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
            imageVector = if (summary.alertState == BudgetAlertState.WARNING_80 || summary.alertState == BudgetAlertState.EXCEEDED_100) {
              Icons.Rounded.WarningAmber
            } else {
              Icons.Rounded.AccountBalanceWallet
            },
            contentDescription = null,
            tint = statusColor,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = "Ngân sách còn lại",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = statusContainer,
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = statusColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (limit == null) {
        Text(
          text = "Nhấn để thiết lập hạn mức chi tiêu tháng giúp kiểm soát tài chính tốt hơn.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        val remaining = summary.budgetRemaining ?: 0L
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Text(
            text = if (remaining >= 0L) Formatters.formatVnd(remaining) else "Vượt ${Formatters.formatVnd(-remaining)}",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = if (remaining >= 0L) MaterialTheme.colorScheme.onSurface else FinanceTheme.colors.expense,
          )
          Text(
            text = "/ ${Formatters.formatVnd(limit)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
          progress = { summary.budgetProgress.coerceIn(0f, 1f) },
          color = statusColor,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
          strokeCap = StrokeCap.Round,
          modifier = Modifier
            .fillMaxWidth()
            .height(9.dp)
            .clip(CircleShape),
        )
      }
    }
  }
}

@Composable
private fun QuickActionChip(
  label: String,
  icon: ImageVector,
  tint: Color,
  container: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .background(container),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = tint,
          modifier = Modifier.size(20.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}
