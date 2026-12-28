package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.entity.TransactionEntity
import com.example.ui.theme.FinanceTheme
import com.example.util.Categories
import com.example.util.Formatters
import com.example.util.TransactionType

@Composable
fun MonthSelectorBar(
  yearMonth: String,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(
        onClick = onPreviousMonth,
        modifier = Modifier.testTag("month_prev_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
          contentDescription = "Tháng trước",
          tint = MaterialTheme.colorScheme.primary,
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.CalendarMonth,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = Formatters.formatMonthYear(yearMonth),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      IconButton(
        onClick = onNextMonth,
        modifier = Modifier.testTag("month_next_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = "Tháng sau",
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
fun TransactionRowCard(
  transaction: TransactionEntity,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  showActions: Boolean = false,
  onDeleteClick: (() -> Unit)? = null,
  showDate: Boolean = false,
) {
  val category = Categories.findById(transaction.categoryId)
  val isIncome = transaction.type == TransactionType.INCOME
  val amountColor = if (isIncome) FinanceTheme.colors.income else FinanceTheme.colors.expense
  val signedAmount = if (isIncome) transaction.amount else -transaction.amount

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag("transaction_item_${transaction.id}"),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 12.dp, end = if (showActions) 4.dp else 14.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(category.containerColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = category.icon,
          contentDescription = category.name,
          tint = category.color,
          modifier = Modifier.size(22.dp),
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = category.name,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        val subtitleParts = buildList {
          if (transaction.note.isNotBlank()) add(transaction.note)
          if (showDate) add(Formatters.formatDate(transaction.dateEpochDay))
        }
        val subtitleText = if (subtitleParts.isNotEmpty()) {
          subtitleParts.joinToString(" • ")
        } else {
          if (isIncome) "Khoản thu" else "Khoản chi"
        }
        Text(
          text = subtitleText,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      Text(
        text = Formatters.formatVnd(signedAmount, showPlusSign = true),
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = amountColor,
        maxLines = 1,
      )

      if (showActions && onDeleteClick != null) {
        IconButton(
          onClick = onClick,
          modifier = Modifier.testTag("edit_tx_${transaction.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = "Sửa giao dịch",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(19.dp),
          )
        }
        IconButton(
          onClick = onDeleteClick,
          modifier = Modifier.testTag("delete_tx_${transaction.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "Xóa giao dịch",
            tint = FinanceTheme.colors.expense,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}

@Composable
fun EmptyStateCard(
  title: String,
  description: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onActionClick: (() -> Unit)? = null,
  showIllustration: Boolean = true,
) {
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_empty_wallet)
  } else {
    null
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      if (showIllustration) {
        AsyncImage(
          model = R.drawable.img_empty_wallet,
          contentDescription = "Ví trống",
          placeholder = previewPainter,
          error = previewPainter,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(132.dp)
            .clip(CircleShape),
        )
        Spacer(modifier = Modifier.height(14.dp))
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (actionLabel != null && onActionClick != null) {
        Spacer(modifier = Modifier.height(16.dp))
        Button(
          onClick = onActionClick,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.testTag("empty_state_action_button"),
        ) {
          Text(text = actionLabel)
        }
      }
    }
  }
}

@Composable
fun ConfirmDeleteDialog(
  transaction: TransactionEntity,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  val category = Categories.findById(transaction.categoryId)
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Xác nhận xóa giao dịch") },
    text = {
      Text(
        "Bạn có chắc muốn xóa khoản \"${category.name}\" trị giá ${Formatters.formatVnd(transaction.amount)} vào ngày ${Formatters.formatDate(transaction.dateEpochDay)}?"
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(
          containerColor = FinanceTheme.colors.expense,
        ),
        modifier = Modifier.testTag("confirm_delete_button"),
      ) {
        Text("Xóa")
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("cancel_delete_button"),
      ) {
        Text("Hủy")
      }
    },
  )
}
