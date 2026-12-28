package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "transactions",
  foreignKeys = [
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["user_id"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [
    Index(value = ["user_id"]),
    Index(value = ["user_id", "date_epoch_day"]),
  ],
)
data class TransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  @ColumnInfo(name = "user_id") val userId: Long,
  @ColumnInfo(name = "type") val type: String,
  @ColumnInfo(name = "amount") val amount: Long,
  @ColumnInfo(name = "category_id") val categoryId: String,
  @ColumnInfo(name = "date_epoch_day") val dateEpochDay: Long,
  @ColumnInfo(name = "note") val note: String,
  @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
  @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis(),
)
