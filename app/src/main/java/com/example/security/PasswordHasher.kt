package com.example.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Mã hóa mật khẩu cục bộ bằng PBKDF2WithHmacSHA256 kèm salt ngẫu nhiên 16 byte.
 * Sử dụng phép so sánh hằng thời gian để phòng chống tấn công phân tích thời gian.
 */
object PasswordHasher {
  private const val ALGORITHM = "PBKDF2WithHmacSHA256"
  private const val SALT_BYTES = 16
  private const val KEY_LENGTH_BITS = 256
  const val DEFAULT_ITERATIONS = 120_000

  data class HashedPassword(
    val hashBase64: String,
    val saltBase64: String,
    val iterations: Int,
  )

  fun hash(password: CharArray, iterations: Int = DEFAULT_ITERATIONS): HashedPassword {
    val salt = ByteArray(SALT_BYTES)
    SecureRandom().nextBytes(salt)
    val hashBytes = deriveKey(password, salt, iterations)
    password.fill('\u0000')
    return HashedPassword(
      hashBase64 = Base64.encodeToString(hashBytes, Base64.NO_WRAP),
      saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP),
      iterations = iterations,
    )
  }

  fun hash(password: String, iterations: Int = DEFAULT_ITERATIONS): HashedPassword =
    hash(password.toCharArray(), iterations)

  fun verify(
    password: String,
    expectedHashBase64: String,
    saltBase64: String,
    iterations: Int,
  ): Boolean {
    if (iterations <= 0) return false
    val chars = password.toCharArray()
    return try {
      val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
      val expectedHash = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
      val actualHash = deriveKey(chars, salt, iterations)
      MessageDigest.isEqual(actualHash, expectedHash)
    } catch (_: IllegalArgumentException) {
      false
    } finally {
      chars.fill('\u0000')
    }
  }

  private fun deriveKey(password: CharArray, salt: ByteArray, iterations: Int): ByteArray {
    val spec = PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS)
    return try {
      val factory = SecretKeyFactory.getInstance(ALGORITHM)
      factory.generateSecret(spec).encoded
    } finally {
      spec.clearPassword()
    }
  }
}
