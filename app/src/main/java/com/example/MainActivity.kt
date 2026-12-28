package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.StudentExpenseRoot
import com.example.ui.theme.SoChiTieuTheme
import com.example.ui.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val appContainer = (application as StudentExpenseApp).container

    setContent {
      val appViewModel: AppViewModel = viewModel(
        factory = AppViewModel.Factory(
          authRepository = appContainer.authRepository,
          preferences = appContainer.preferences,
        )
      )
      val settings by appViewModel.settings.collectAsStateWithLifecycle()

      SoChiTieuTheme(darkTheme = settings.darkMode) {
        StudentExpenseRoot(
          appViewModel = appViewModel,
          expenseRepository = appContainer.expenseRepository,
        )
      }
    }
  }
}
