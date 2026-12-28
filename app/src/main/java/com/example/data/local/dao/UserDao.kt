package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
  @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
  suspend fun findByEmail(email: String): UserEntity?

  @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
  suspend fun findById(id: Long): UserEntity?

  @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
  fun observeById(id: Long): Flow<UserEntity?>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insert(user: UserEntity): Long

  @Query(
    "UPDATE users SET password_hash = :hash, password_salt = :salt, password_iterations = :iterations WHERE id = :userId"
  )
  suspend fun updatePassword(
    userId: Long,
    hash: String,
    salt: String,
    iterations: Int,
  )

  @Query("UPDATE users SET full_name = :fullName WHERE id = :userId")
  suspend fun updateFullName(userId: Long, fullName: String)
}
