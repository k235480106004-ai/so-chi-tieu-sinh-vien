package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studentPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "student_expense_prefs"
)

data class AppSettings(
  val sessionUserId: Long = -1L,
  val rememberMe: Boolean = true,
  val darkMode: Boolean = false,
  val notificationsEnabled: Boolean = true,
  val alert80Enabled: Boolean = true,
  val alert100Enabled: Boolean = true,
)

class SessionPreferences(private val context: Context) {
  private object Keys {
    val SESSION_USER_ID = longPreferencesKey("session_user_id")
    val REMEMBER_ME = booleanPreferencesKey("remember_me")
    val DARK_MODE = booleanPreferencesKey("dark_mode")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val ALERT_80_ENABLED = booleanPreferencesKey("alert_80_enabled")
    val ALERT_100_ENABLED = booleanPreferencesKey("alert_100_enabled")
  }

  val settingsFlow: Flow<AppSettings> = context.studentPrefsDataStore.data.map { prefs ->
    AppSettings(
      sessionUserId = prefs[Keys.SESSION_USER_ID] ?: -1L,
      rememberMe = prefs[Keys.REMEMBER_ME] ?: true,
      darkMode = prefs[Keys.DARK_MODE] ?: false,
      notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
      alert80Enabled = prefs[Keys.ALERT_80_ENABLED] ?: true,
      alert100Enabled = prefs[Keys.ALERT_100_ENABLED] ?: true,
    )
  }

  suspend fun saveSession(userId: Long, rememberMe: Boolean) {
    context.studentPrefsDataStore.edit { prefs ->
      prefs[Keys.REMEMBER_ME] = rememberMe
      prefs[Keys.SESSION_USER_ID] = if (rememberMe) userId else -1L
    }
  }

  suspend fun clearSession() {
    context.studentPrefsDataStore.edit { prefs ->
      prefs[Keys.SESSION_USER_ID] = -1L
    }
  }

  suspend fun setDarkMode(enabled: Boolean) {
    context.studentPrefsDataStore.edit { prefs ->
      prefs[Keys.DARK_MODE] = enabled
    }
  }

  suspend fun setNotificationsEnabled(enabled: Boolean) {
    context.studentPrefsDataStore.edit { prefs ->
      prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
    }
  }

  suspend fun setAlert80Enabled(enabled: Boolean) {
    context.studentPrefsDataStore.edit { prefs ->
      prefs[Keys.ALERT_80_ENABLED] = enabled
    }
  }

  suspend fun setAlert100Enabled(enabled: Boolean) {
    context.studentPrefsDataStore.edit { prefs ->
      prefs[Keys.ALERT_100_ENABLED] = enabled
    }
  }
}
