package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppSettings
import com.example.data.local.SessionPreferences
import com.example.data.local.entity.UserEntity
import com.example.data.repository.AuthRepository
import com.example.data.repository.AuthResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SessionState {
  data object Loading : SessionState
  data object Unauthenticated : SessionState
  data class Authenticated(val user: UserEntity) : SessionState
}

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
  private val authRepository: AuthRepository,
  private val preferences: SessionPreferences,
) : ViewModel() {

  private val inMemoryUserId = MutableStateFlow<Long?>(null)

  val settings: StateFlow<AppSettings> = preferences.settingsFlow
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = AppSettings(),
    )

  private val settingsLoaded = MutableStateFlow(false)

  init {
    viewModelScope.launch {
      preferences.settingsFlow.collect {
        settingsLoaded.value = true
      }
    }
  }

  val sessionState: StateFlow<SessionState> = combine(
    settingsLoaded,
    preferences.settingsFlow,
    inMemoryUserId,
  ) { loaded, appSettings, tempUserId ->
    if (!loaded) {
      null
    } else {
      val resolvedId = tempUserId ?: appSettings.sessionUserId
      resolvedId
    }
  }.flatMapLatest { resolvedId ->
    when {
      resolvedId == null -> flowOf(SessionState.Loading)
      resolvedId <= 0L -> flowOf(SessionState.Unauthenticated)
      else -> authRepository.observeUser(resolvedId).flatMapLatest { user ->
        if (user != null) {
          flowOf(SessionState.Authenticated(user))
        } else {
          preferences.clearSession()
          inMemoryUserId.value = null
          flowOf(SessionState.Unauthenticated)
        }
      }
    }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = SessionState.Loading,
  )

  suspend fun login(
    email: String,
    password: String,
    rememberMe: Boolean,
  ): AuthResult<UserEntity> {
    val result = authRepository.login(email, password, rememberMe)
    if (result is AuthResult.Success) {
      inMemoryUserId.value = result.data.id
    }
    return result
  }

  suspend fun register(
    fullName: String,
    email: String,
    password: String,
  ): AuthResult<UserEntity> {
    val result = authRepository.register(fullName, email, password, rememberMe = true)
    if (result is AuthResult.Success) {
      inMemoryUserId.value = result.data.id
    }
    return result
  }

  suspend fun changePassword(
    userId: Long,
    currentPassword: String,
    newPassword: String,
  ): AuthResult<Unit> = authRepository.changePassword(userId, currentPassword, newPassword)

  suspend fun updateFullName(userId: Long, fullName: String): AuthResult<Unit> =
    authRepository.updateFullName(userId, fullName)

  fun logout() {
    viewModelScope.launch {
      inMemoryUserId.value = -1L
      authRepository.logout()
    }
  }

  fun setDarkMode(enabled: Boolean) {
    viewModelScope.launch { preferences.setDarkMode(enabled) }
  }

  fun setNotificationsEnabled(enabled: Boolean) {
    viewModelScope.launch { preferences.setNotificationsEnabled(enabled) }
  }

  fun setAlert80Enabled(enabled: Boolean) {
    viewModelScope.launch { preferences.setAlert80Enabled(enabled) }
  }

  fun setAlert100Enabled(enabled: Boolean) {
    viewModelScope.launch { preferences.setAlert100Enabled(enabled) }
  }

  class Factory(
    private val authRepository: AuthRepository,
    private val preferences: SessionPreferences,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return AppViewModel(authRepository, preferences) as T
    }
  }
}
