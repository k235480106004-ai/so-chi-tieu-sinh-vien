package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
  @Query("SELECT * FROM budgets WHERE user_id = :userId AND year_month = :yearMonth LIMIT 1")
  fun observeBudget(userId: Long, yearMonth: String): Flow<BudgetEntity?>

  @Query("SELECT * FROM budgets WHERE user_id = :userId AND year_month = :yearMonth LIMIT 1")
  suspend fun getBudget(userId: Long, yearMonth: String): BudgetEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(budget: BudgetEntity): Long

  @Query(
    """
    UPDATE budgets
    SET alert_80_notified = :alert80, alert_100_notified = :alert100
    WHERE user_id = :userId AND year_month = :yearMonth
    """
  )
  suspend fun updateAlertFlags(
    userId: Long,
    yearMonth: String,
    alert80: Boolean,
    alert100: Boolean,
  )
}
