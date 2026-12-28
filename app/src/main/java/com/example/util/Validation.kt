package com.example.util

import java.util.regex.Pattern

object Validation {
  private val EMAIL_PATTERN = Pattern.compile(
    "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
  )

  const val MIN_PASSWORD_LENGTH = 6
  const val MAX_AMOUNT_VND = 100_000_000_000L

  fun isValidEmail(email: String): Boolean {
    val trimmed = email.trim()
    return trimmed.isNotEmpty() && EMAIL_PATTERN.matcher(trimmed).matches()
  }

  fun validateFullName(name: String): String? {
    val trimmed = name.trim()
    return when {
      trimmed.isEmpty() -> "Vui lòng nhập họ và tên."
      trimmed.length < 2 -> "Họ và tên phải có ít nhất 2 ký tự."
      else -> null
    }
  }

  fun validateEmail(email: String): String? {
    val trimmed = email.trim()
    return when {
      trimmed.isEmpty() -> "Vui lòng nhập email."
      !isValidEmail(trimmed) -> "Email không đúng định dạng."
      else -> null
    }
  }

  fun validatePassword(password: String): String? =
    when {
      password.isEmpty() -> "Vui lòng nhập mật khẩu."
      password.length < MIN_PASSWORD_LENGTH -> "Mật khẩu phải có ít nhất $MIN_PASSWORD_LENGTH ký tự."
      else -> null
    }

  fun validateConfirmPassword(password: String, confirmPassword: String): String? =
    when {
      confirmPassword.isEmpty() -> "Vui lòng nhập lại mật khẩu."
      password != confirmPassword -> "Mật khẩu nhập lại không khớp."
      else -> null
    }

  fun parseAmountDigits(input: String): Long? {
    val digits = input.filter { it.isDigit() }
    if (digits.isEmpty()) return null
    return digits.toLongOrNull()
  }

  fun validateAmount(input: String): String? {
    val amount = parseAmountDigits(input)
    return when {
      amount == null || amount <= 0L -> "Số tiền phải lớn hơn 0 đ."
      amount > MAX_AMOUNT_VND -> "Số tiền quá lớn, vui lòng kiểm tra lại."
      else -> null
    }
  }
}
