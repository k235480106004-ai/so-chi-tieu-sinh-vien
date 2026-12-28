package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "users",
  indices = [Index(value = ["email"], unique = true)],
)
data class UserEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  @ColumnInfo(name = "full_name") val fullName: String,
  @ColumnInfo(name = "email") val email: String,
  @ColumnInfo(name = "password_hash") val passwordHash: String,
  @ColumnInfo(name = "password_salt") val passwordSalt: String,
  @ColumnInfo(name = "password_iterations") val passwordIterations: Int,
  @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
)
