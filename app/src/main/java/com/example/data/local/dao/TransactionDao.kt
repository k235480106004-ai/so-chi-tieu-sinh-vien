package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
  @Query(
    "SELECT * FROM transactions WHERE user_id = :userId ORDER BY date_epoch_day DESC, created_at DESC"
  )
  fun observeAllForUser(userId: Long): Flow<List<TransactionEntity>>

  @Query(
    """
    SELECT * FROM transactions
    WHERE user_id = :userId AND date_epoch_day BETWEEN :startEpochDay AND :endEpochDay
    ORDER BY date_epoch_day DESC, created_at DESC
    """
  )
  fun observeByMonth(
    userId: Long,
    startEpochDay: Long,
    endEpochDay: Long,
  ): Flow<List<TransactionEntity>>

  @Query(
    """
    SELECT * FROM transactions
    WHERE user_id = :userId AND date_epoch_day BETWEEN :startEpochDay AND :endEpochDay
    ORDER BY date_epoch_day DESC, created_at DESC
    """
  )
  suspend fun getByDateRange(
    userId: Long,
    startEpochDay: Long,
    endEpochDay: Long,
  ): List<TransactionEntity>

  @Query("SELECT * FROM transactions WHERE id = :id AND user_id = :userId LIMIT 1")
  suspend fun getById(id: Long, userId: Long): TransactionEntity?

  @Query("SELECT COUNT(*) FROM transactions WHERE user_id = :userId")
  fun observeCountForUser(userId: Long): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(transaction: TransactionEntity): Long

  @Update
  suspend fun update(transaction: TransactionEntity): Int

  @Query("DELETE FROM transactions WHERE id = :id AND user_id = :userId")
  suspend fun deleteById(id: Long, userId: Long): Int
}
