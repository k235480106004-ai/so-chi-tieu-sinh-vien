package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "budgets",
  foreignKeys = [
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["user_id"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [
    Index(value = ["user_id", "year_month"], unique = true),
  ],
)
data class BudgetEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  @ColumnInfo(name = "user_id") val userId: Long,
  @ColumnInfo(name = "year_month") val yearMonth: String,
  @ColumnInfo(name = "limit_amount") val limitAmount: Long,
  @ColumnInfo(name = "alert_80_notified") val alert80Notified: Boolean = false,
  @ColumnInfo(name = "alert_100_notified") val alert100Notified: Boolean = false,
)
