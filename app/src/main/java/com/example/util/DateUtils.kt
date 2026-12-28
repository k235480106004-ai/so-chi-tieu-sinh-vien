package com.example.util

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Tiện ích ngày tháng tương thích API 24+ dựa trên Calendar (epochDay theo UTC).
 * Tất cả khóa tháng có định dạng chuẩn "YYYY-MM".
 */
object DateUtils {
  private const val MS_PER_DAY = 86_400_000L

  fun todayEpochDay(): Long {
    val local = Calendar.getInstance()
    return toEpochDay(
      local.get(Calendar.YEAR),
      local.get(Calendar.MONTH) + 1,
      local.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun toEpochDay(year: Int, month1Based: Int, day: Int): Long {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utc.clear()
    utc.set(year, month1Based - 1, day, 0, 0, 0)
    utc.set(Calendar.MILLISECOND, 0)
    return utc.timeInMillis / MS_PER_DAY
  }

  fun epochDayToMillisUtc(epochDay: Long): Long = epochDay * MS_PER_DAY

  fun millisUtcToEpochDay(millisUtc: Long): Long {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utc.timeInMillis = millisUtc
    return toEpochDay(
      utc.get(Calendar.YEAR),
      utc.get(Calendar.MONTH) + 1,
      utc.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun epochDayToCalendar(epochDay: Long): Calendar {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utc.clear()
    utc.timeInMillis = epochDay * MS_PER_DAY
    return utc
  }

  fun epochDayToYearMonth(epochDay: Long): String {
    val cal = epochDayToCalendar(epochDay)
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH) + 1
    return formatYearMonthKey(year, month)
  }

  fun currentYearMonth(): String {
    val local = Calendar.getInstance()
    return formatYearMonthKey(local.get(Calendar.YEAR), local.get(Calendar.MONTH) + 1)
  }

  fun formatYearMonthKey(year: Int, month1Based: Int): String =
    String.format(Locale.US, "%04d-%02d", year, month1Based)

  fun parseYearMonth(yearMonth: String): Pair<Int, Int> {
    val parts = yearMonth.split("-")
    if (parts.size != 2) {
      val local = Calendar.getInstance()
      return local.get(Calendar.YEAR) to (local.get(Calendar.MONTH) + 1)
    }
    val year = parts[0].toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
    val month = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12)
    return year to month
  }

  fun shiftYearMonth(yearMonth: String, deltaMonths: Int): String {
    val (year, month) = parseYearMonth(yearMonth)
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    cal.clear()
    cal.set(year, month - 1, 1)
    cal.add(Calendar.MONTH, deltaMonths)
    return formatYearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
  }

  /**
   * Trả về khoảng epochDay [startInclusive, endInclusive] của một tháng "YYYY-MM".
   */
  fun monthEpochDayRange(yearMonth: String): Pair<Long, Long> {
    val (year, month) = parseYearMonth(yearMonth)
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    cal.clear()
    cal.set(year, month - 1, 1)
    val lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    return toEpochDay(year, month, 1) to toEpochDay(year, month, lastDay)
  }

  /**
   * Trả về danh sách N tháng kết thúc ở [endYearMonth] theo thứ tự cũ -> mới.
   */
  fun recentMonths(endYearMonth: String, count: Int): List<String> =
    (count - 1 downTo 0).map { offset -> shiftYearMonth(endYearMonth, -offset) }

  fun dayOfWeekLabel(epochDay: Long): String {
    val cal = epochDayToCalendar(epochDay)
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
      Calendar.MONDAY -> "Thứ 2"
      Calendar.TUESDAY -> "Thứ 3"
      Calendar.WEDNESDAY -> "Thứ 4"
      Calendar.THURSDAY -> "Thứ 5"
      Calendar.FRIDAY -> "Thứ 6"
      Calendar.SATURDAY -> "Thứ 7"
      Calendar.SUNDAY -> "Chủ nhật"
      else -> ""
    }
  }
}
