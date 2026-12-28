package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

object Formatters {
  private val viSymbols = DecimalFormatSymbols(Locale.forLanguageTag("vi-VN")).apply {
    groupingSeparator = '.'
    decimalSeparator = ','
  }

  private val vndFormatter = DecimalFormat("#,###", viSymbols)
  private val shortFormatter = DecimalFormat("0.#", viSymbols)

  /** Định dạng tiền VNĐ đầy đủ, ví dụ: "1.250.000 đ" */
  fun formatVnd(amount: Long, showPlusSign: Boolean = false): String {
    val absValue = abs(amount)
    val prefix = when {
      amount < 0L -> "-"
      showPlusSign && amount > 0L -> "+"
      else -> ""
    }
    return "$prefix${vndFormatter.format(absValue)} đ"
  }

  /** Định dạng số tiền thuần có dấu chấm ngăn cách nghìn, ví dụ: "1.250.000" */
  fun formatAmountInput(digitsOnly: String): String {
    val clean = digitsOnly.filter { it.isDigit() }.trimStart('0')
    if (clean.isEmpty()) return ""
    val value = clean.toLongOrNull() ?: return clean
    return vndFormatter.format(value)
  }

  /** Định dạng ngắn gọn cho nhãn biểu đồ, ví dụ: "1,5tr", "500k", "0" */
  fun formatVndShort(amount: Long): String {
    val absValue = abs(amount)
    val sign = if (amount < 0L) "-" else ""
    return when {
      absValue >= 1_000_000_000L -> "${sign}${shortFormatter.format(absValue / 1_000_000_000.0)}tỷ"
      absValue >= 1_000_000L -> "${sign}${shortFormatter.format(absValue / 1_000_000.0)}tr"
      absValue >= 1_000L -> "${sign}${shortFormatter.format(absValue / 1_000.0)}k"
      else -> "${sign}$absValue"
    }
  }

  /** Định dạng ngày chuẩn dd/MM/yyyy */
  fun formatDate(epochDay: Long): String {
    val cal = DateUtils.epochDayToCalendar(epochDay)
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val month = cal.get(Calendar.MONTH) + 1
    val year = cal.get(Calendar.YEAR)
    return String.format(Locale.US, "%02d/%02d/%04d", day, month, year)
  }

  /** Nhãn ngày thân thiện kèm dd/MM/yyyy cho nhóm danh sách */
  fun formatDateGroupHeader(epochDay: Long): String {
    val today = DateUtils.todayEpochDay()
    val dateStr = formatDate(epochDay)
    return when (epochDay) {
      today -> "Hôm nay • $dateStr"
      today - 1L -> "Hôm qua • $dateStr"
      else -> "${DateUtils.dayOfWeekLabel(epochDay)} • $dateStr"
    }
  }

  /** Định dạng tháng năm đầy đủ, ví dụ: "Tháng 12/2026" */
  fun formatMonthYear(yearMonth: String): String {
    val (year, month) = DateUtils.parseYearMonth(yearMonth)
    return String.format(Locale.US, "Tháng %02d/%04d", month, year)
  }

  /** Định dạng tháng ngắn cho trục biểu đồ, ví dụ: "T12" */
  fun formatMonthShort(yearMonth: String): String {
    val (_, month) = DateUtils.parseYearMonth(yearMonth)
    return "T$month"
  }

  /** Định dạng timestamp sang dd/MM/yyyy */
  fun formatTimestampDate(timestampMillis: Long): String {
    val cal = Calendar.getInstance()
    cal.timeInMillis = timestampMillis
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val month = cal.get(Calendar.MONTH) + 1
    val year = cal.get(Calendar.YEAR)
    return String.format(Locale.US, "%02d/%02d/%04d", day, month, year)
  }
}
