package com.example.data.repository

import com.example.data.local.SessionPreferences
import com.example.data.local.dao.UserDao
import com.example.data.local.entity.UserEntity
import com.example.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext

sealed interface AuthResult<out T> {
  data class Success<T>(val data: T) : AuthResult<T>
  data class Error(val message: String) : AuthResult<Nothing>
}

class AuthRepository(
  private val userDao: UserDao,
  private val preferences: SessionPreferences,
) {
  fun observeUser(userId: Long): Flow<UserEntity?> {
    if (userId <= 0L) return flowOf(null)
    return userDao.observeById(userId)
  }

  suspend fun register(
    fullName: String,
    email: String,
    password: String,
    rememberMe: Boolean = true,
  ): AuthResult<UserEntity> = withContext(Dispatchers.IO) {
    val cleanName = fullName.trim()
    val cleanEmail = email.trim().lowercase()

    val existing = userDao.findByEmail(cleanEmail)
    if (existing != null) {
      return@withContext AuthResult.Error("Email này đã được đăng ký. Vui lòng chọn email khác.")
    }

    val hashed = PasswordHasher.hash(password)
    val entity = UserEntity(
      fullName = cleanName,
      email = cleanEmail,
      passwordHash = hashed.hashBase64,
      passwordSalt = hashed.saltBase64,
      passwordIterations = hashed.iterations,
    )
    val newId = userDao.insert(entity)
    preferences.saveSession(newId, rememberMe)
    AuthResult.Success(entity.copy(id = newId))
  }

  suspend fun login(
    email: String,
    password: String,
    rememberMe: Boolean,
  ): AuthResult<UserEntity> = withContext(Dispatchers.IO) {
    val cleanEmail = email.trim().lowercase()
    val user = userDao.findByEmail(cleanEmail)
      ?: return@withContext AuthResult.Error("Email hoặc mật khẩu không chính xác.")

    val valid = PasswordHasher.verify(
      password = password,
      expectedHashBase64 = user.passwordHash,
      saltBase64 = user.passwordSalt,
      iterations = user.passwordIterations,
    )
    if (!valid) {
      return@withContext AuthResult.Error("Email hoặc mật khẩu không chính xác.")
    }

    preferences.saveSession(user.id, rememberMe)
    AuthResult.Success(user)
  }

  suspend fun changePassword(
    userId: Long,
    currentPassword: String,
    newPassword: String,
  ): AuthResult<Unit> = withContext(Dispatchers.IO) {
    val user = userDao.findById(userId)
      ?: return@withContext AuthResult.Error("Không tìm thấy tài khoản.")

    val currentValid = PasswordHasher.verify(
      password = currentPassword,
      expectedHashBase64 = user.passwordHash,
      saltBase64 = user.passwordSalt,
      iterations = user.passwordIterations,
    )
    if (!currentValid) {
      return@withContext AuthResult.Error("Mật khẩu hiện tại không đúng.")
    }

    if (currentPassword == newPassword) {
      return@withContext AuthResult.Error("Mật khẩu mới phải khác mật khẩu hiện tại.")
    }

    val hashed = PasswordHasher.hash(newPassword)
    userDao.updatePassword(
      userId = userId,
      hash = hashed.hashBase64,
      salt = hashed.saltBase64,
      iterations = hashed.iterations,
    )
    AuthResult.Success(Unit)
  }

  suspend fun updateFullName(userId: Long, newName: String): AuthResult<Unit> =
    withContext(Dispatchers.IO) {
      val trimmed = newName.trim()
      if (trimmed.length < 2) {
        return@withContext AuthResult.Error("Họ và tên phải có ít nhất 2 ký tự.")
      }
      userDao.updateFullName(userId, trimmed)
      AuthResult.Success(Unit)
    }

  suspend fun logout() {
    preferences.clearSession()
  }
}
