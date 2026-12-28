package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryBreakdown
import com.example.data.model.MonthlyComparisonPoint
import com.example.ui.theme.FinanceTheme
import com.example.util.Formatters
import kotlin.math.max

@Composable
fun CategoryDonutChartCard(
  title: String,
  centerLabel: String,
  breakdowns: List<CategoryBreakdown>,
  modifier: Modifier = Modifier,
) {
  val total = breakdowns.sumOf { it.amount }
  var animateIn by remember(breakdowns) { mutableStateOf(false) }
  LaunchedEffect(breakdowns) { animateIn = true }
  val sweepProgress by animateFloatAsState(
    targetValue = if (animateIn) 1f else 0f,
    animationSpec = tween(durationMillis = 550),
    label = "donut_sweep",
  )

  val trackColor = MaterialTheme.colorScheme.surfaceVariant

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(16.dp))

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(210.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.size(190.dp)) {
          val strokeWidth = 28.dp.toPx()
          val arcDiameter = size.minDimension - strokeWidth
          val topLeft = Offset(
            (size.width - arcDiameter) / 2f,
            (size.height - arcDiameter) / 2f,
          )
          val arcSize = Size(arcDiameter, arcDiameter)

          drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
          )

          if (total > 0L) {
            var startAngle = -90f
            val gap = if (breakdowns.size > 1) 2.5f else 0f
            breakdowns.forEach { item ->
              val rawSweep = (item.amount.toFloat() / total.toFloat()) * 360f * sweepProgress
              val visibleSweep = (rawSweep - gap).coerceAtLeast(1f)
              drawArc(
                color = item.category.color,
                startAngle = startAngle + gap / 2f,
                sweepAngle = visibleSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
              )
              startAngle += rawSweep
            }
          }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = centerLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = Formatters.formatVndShort(total) + " đ",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        breakdowns.forEach { item ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(item.category.containerColor),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = item.category.icon,
                contentDescription = null,
                tint = item.category.color,
                modifier = Modifier.size(18.dp),
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = item.category.name,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = Formatters.formatVnd(item.amount),
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Spacer(modifier = Modifier.height(5.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(trackColor),
                ) {
                  Box(
                    modifier = Modifier
                      .fillMaxWidth((item.percentage / 100f).coerceIn(0f, 1f))
                      .height(6.dp)
                      .clip(CircleShape)
                      .background(item.category.color),
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "${String.format("%.1f", item.percentage)}%",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun IncomeExpenseSummaryChartCard(
  income: Long,
  expense: Long,
  modifier: Modifier = Modifier,
) {
  val maxVal = max(max(income, expense), 1L).toFloat()
  val incomeFraction = (income.toFloat() / maxVal).coerceIn(0f, 1f)
  val expenseFraction = (expense.toFloat() / maxVal).coerceIn(0f, 1f)
  val balance = income - expense

  Surface(
    modifier = modifier.fillMaxWidth(),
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
        Text(
          text = "Tổng quan thu chi",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (balance >= 0) FinanceTheme.colors.incomeContainer else FinanceTheme.colors.expenseContainer,
        ) {
          Text(
            text = "Dư: ${Formatters.formatVnd(balance, showPlusSign = true)}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (balance >= 0) FinanceTheme.colors.income else FinanceTheme.colors.expense,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      ComparisonBarRow(
        label = "Tổng thu",
        amount = income,
        fraction = incomeFraction,
        barColor = FinanceTheme.colors.income,
      )
      ComparisonBarRow(
        label = "Tổng chi",
        amount = expense,
        fraction = expenseFraction,
        barColor = FinanceTheme.colors.expense,
      )
    }
  }
}

@Composable
private fun ComparisonBarRow(
  label: String,
  amount: Long,
  fraction: Float,
  barColor: Color,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = Formatters.formatVnd(amount),
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = barColor,
      )
    }
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(12.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(if (amount > 0L) fraction.coerceAtLeast(0.04f) else 0f)
          .height(12.dp)
          .clip(CircleShape)
          .background(barColor),
      )
    }
  }
}

@Composable
fun MonthlyComparisonBarChartCard(
  points: List<MonthlyComparisonPoint>,
  modifier: Modifier = Modifier,
) {
  val incomeColor = FinanceTheme.colors.income
  val expenseColor = FinanceTheme.colors.expense
  val gridColor = MaterialTheme.colorScheme.outlineVariant
  val maxValue = remember(points) {
    points.maxOfOrNull { max(it.income, it.expense) }?.coerceAtLeast(1L) ?: 1L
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
        .padding(18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "So sánh 6 tháng gần đây",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          LegendDot(color = incomeColor, label = "Thu")
          LegendDot(color = expenseColor, label = "Chi")
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "Mức cao nhất: ${Formatters.formatVnd(maxValue)}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(16.dp))

      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(168.dp),
      ) {
        val barAreaHeight = size.height - 6.dp.toPx()
        // Đường lưới ngang tinh tế
        listOf(0f, 0.5f, 1f).forEach { level ->
          val y = barAreaHeight * (1f - level)
          drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
          )
        }

        if (points.isNotEmpty()) {
          val groupWidth = size.width / points.size.toFloat()
          val barWidth = (groupWidth * 0.28f).coerceAtMost(18.dp.toPx())
          val gap = 4.dp.toPx()

          points.forEachIndexed { index, point ->
            val centerX = groupWidth * index + groupWidth / 2f
            val incomeH = (point.income.toFloat() / maxValue.toFloat()) * barAreaHeight
            val expenseH = (point.expense.toFloat() / maxValue.toFloat()) * barAreaHeight

            if (point.income > 0L) {
              val h = incomeH.coerceAtLeast(6.dp.toPx())
              drawRoundRect(
                color = incomeColor,
                topLeft = Offset(centerX - barWidth - gap / 2f, barAreaHeight - h),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
              )
            }
            if (point.expense > 0L) {
              val h = expenseH.coerceAtLeast(6.dp.toPx())
              drawRoundRect(
                color = expenseColor,
                topLeft = Offset(centerX + gap / 2f, barAreaHeight - h),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround,
      ) {
        points.forEach { point ->
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f),
          ) {
            Text(
              text = Formatters.formatMonthShort(point.yearMonth),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = Formatters.formatVndShort(point.expense),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(color),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
