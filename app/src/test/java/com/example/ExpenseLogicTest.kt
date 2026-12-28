package com.example

import com.example.data.local.entity.BudgetEntity
import com.example.data.model.BudgetAlertState
import com.example.data.model.computeBudgetStatus
import com.example.util.DateUtils
import com.example.util.Formatters
import com.example.util.Validation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseLogicTest {

  @Test
  fun `validate email accepts valid and rejects invalid`() {
    assertNull(Validation.validateEmail("minhanh@sv.edu.vn"))
    assertNotNull(Validation.validateEmail(""))
    assertNotNull(Validation.validateEmail("khongphaiemail"))
    assertNotNull(Validation.validateEmail("abc@"))
  }

  @Test
  fun `validate password length and confirmation`() {
    assertNotNull(Validation.validatePassword("12345"))
    assertNull(Validation.validatePassword("123456"))
    assertNotNull(Validation.validateConfirmPassword("123456", "654321"))
    assertNull(Validation.validateConfirmPassword("123456", "123456"))
  }

  @Test
  fun `validate amount requires positive value`() {
    assertNotNull(Validation.validateAmount(""))
    assertNotNull(Validation.validateAmount("0"))
    assertNull(Validation.validateAmount("50000"))
  }

  @Test
  fun `format vnd and date match vietnamese specification`() {
    assertEquals("1.250.000 đ", Formatters.formatVnd(1_250_000L))
    assertEquals("+500.000 đ", Formatters.formatVnd(500_000L, showPlusSign = true))
    assertEquals("-120.000 đ", Formatters.formatVnd(-120_000L))

    val epochDay = DateUtils.toEpochDay(2026, 12, 28)
    assertEquals("28/12/2026", Formatters.formatDate(epochDay))
    assertEquals("2026-12", DateUtils.epochDayToYearMonth(epochDay))
  }

  @Test
  fun `compute budget status triggers 80 and 100 thresholds`() {
    val budget = BudgetEntity(userId = 1L, yearMonth = "2026-12", limitAmount = 3_000_000L)

    val (_, remSafe, stateSafe) = computeBudgetStatus(1_500_000L, budget)
    assertEquals(1_500_000L, remSafe)
    assertEquals(BudgetAlertState.SAFE, stateSafe)

    val (_, remWarn, stateWarn) = computeBudgetStatus(2_400_000L, budget)
    assertEquals(600_000L, remWarn)
    assertEquals(BudgetAlertState.WARNING_80, stateWarn)

    val (_, remOver, stateOver) = computeBudgetStatus(3_250_000L, budget)
    assertEquals(-250_000L, remOver)
    assertEquals(BudgetAlertState.EXCEEDED_100, stateOver)

    val (_, remNone, stateNone) = computeBudgetStatus(100_000L, null)
    assertNull(remNone)
    assertEquals(BudgetAlertState.NONE, stateNone)
  }

  @Test
  fun `recentMonths returns chronological order`() {
    val months = DateUtils.recentMonths("2026-02", 4)
    assertEquals(listOf("2025-11", "2025-12", "2026-01", "2026-02"), months)
    assertTrue(DateUtils.monthEpochDayRange("2026-02").second - DateUtils.monthEpochDayRange("2026-02").first == 27L)
  }
}
