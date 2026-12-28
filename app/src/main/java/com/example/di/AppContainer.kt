package com.example.di

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.SessionPreferences
import com.example.data.repository.AuthRepository
import com.example.data.repository.ExpenseRepository
import com.example.util.BudgetNotifier

class AppContainer(context: Context) {
  private val appContext = context.applicationContext
  private val database: AppDatabase = AppDatabase.getInstance(appContext)

  val preferences: SessionPreferences = SessionPreferences(appContext)
  val authRepository: AuthRepository = AuthRepository(
    userDao = database.userDao(),
    preferences = preferences,
  )
  val expenseRepository: ExpenseRepository = ExpenseRepository(
    context = appContext,
    transactionDao = database.transactionDao(),
    budgetDao = database.budgetDao(),
    preferences = preferences,
  )

  init {
    BudgetNotifier.ensureChannel(appContext)
  }
}
