package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsPaused
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AppSettings
import com.example.data.local.entity.UserEntity
import com.example.data.repository.AuthResult
import com.example.ui.theme.FinanceTheme
import com.example.util.Formatters
import com.example.util.Validation
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
  user: UserEntity,
  totalTransactionCount: Int,
  settings: AppSettings,
  hasNotificationPermission: Boolean,
  onToggleDarkMode: (Boolean) -> Unit,
  onToggleNotifications: (Boolean) -> Unit,
  onToggleAlert80: (Boolean) -> Unit,
  onToggleAlert100: (Boolean) -> Unit,
  onRequestNotificationPermission: () -> Unit,
  onChangePassword: suspend (current: String, newPass: String) -> AuthResult<Unit>,
  onUpdateFullName: suspend (newName: String) -> AuthResult<Unit>,
  onLogout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scope = rememberCoroutineScope()
  var showChangePasswordDialog by remember { mutableStateOf(false) }
  var showEditNameDialog by remember { mutableStateOf(false) }
  var showLogoutConfirm by remember { mutableStateOf(false) }
  var feedbackBanner by remember { mutableStateOf<String?>(null) }

  val previewAvatar = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_student_avatar)
  } else {
    null
  }

  if (showEditNameDialog) {
    EditNameDialog(
      currentName = user.fullName,
      onSave = { newName ->
        val res = onUpdateFullName(newName)
        if (res is AuthResult.Success) {
          feedbackBanner = "Đã cập nhật tên hiển thị thành công."
        }
        res
      },
      onDismiss = { showEditNameDialog = false },
    )
  }

  if (showChangePasswordDialog) {
    ChangePasswordDialog(
      onSubmit = { oldPass, newPass ->
        val res = onChangePassword(oldPass, newPass)
        if (res is AuthResult.Success) {
          feedbackBanner = "Đổi mật khẩu thành công!"
        }
        res
      },
      onDismiss = { showChangePasswordDialog = false },
    )
  }

  if (showLogoutConfirm) {
    AlertDialog(
      onDismissRequest = { showLogoutConfirm = false },
      title = { Text("Đăng xuất tài khoản") },
      text = { Text("Bạn có chắc muốn đăng xuất? Dữ liệu chi tiêu của bạn vẫn được lưu an toàn trên thiết bị.") },
      confirmButton = {
        Button(
          onClick = {
            showLogoutConfirm = false
            onLogout()
          },
          colors = ButtonDefaults.buttonColors(containerColor = FinanceTheme.colors.expense),
          modifier = Modifier.testTag("confirm_logout_button"),
        ) {
          Text("Đăng xuất")
        }
      },
      dismissButton = {
        TextButton(onClick = { showLogoutConfirm = false }) {
          Text("Hủy")
        }
      },
    )
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Text(
        text = "Cá nhân",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    if (feedbackBanner != null) {
      item {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = FinanceTheme.colors.incomeContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = feedbackBanner.orEmpty(),
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = FinanceTheme.colors.income,
              modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { feedbackBanner = null }) {
              Text("Đóng")
            }
          }
        }
      }
    }

    // Thẻ thông tin sinh viên
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          AsyncImage(
            model = R.drawable.img_student_avatar,
            contentDescription = "Ảnh đại diện sinh viên",
            placeholder = previewAvatar,
            error = previewAvatar,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(68.dp)
              .clip(CircleShape),
          )
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = user.fullName,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = user.email,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
              ) {
                Text(
                  text = "$totalTransactionCount giao dịch",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
              ) {
                Text(
                  text = "Từ ${Formatters.formatTimestampDate(user.createdAt)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
          }
        }
      }
    }

    // Nhóm Tài khoản
    item {
      SettingsSectionCard(title = "Tài khoản") {
        SettingsActionRow(
          icon = Icons.Rounded.Badge,
          title = "Đổi tên hiển thị",
          subtitle = user.fullName,
          onClick = { showEditNameDialog = true },
          testTag = "profile_edit_name",
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingsActionRow(
          icon = Icons.Rounded.Key,
          title = "Đổi mật khẩu",
          subtitle = "Bảo mật PBKDF2 kèm salt ngẫu nhiên",
          onClick = { showChangePasswordDialog = true },
          testTag = "profile_change_password",
        )
      }
    }

    // Nhóm Cài đặt & Giao diện
    item {
      SettingsSectionCard(title = "Cài đặt & Thông báo") {
        SettingsSwitchRow(
          icon = Icons.Rounded.DarkMode,
          title = "Giao diện tối",
          subtitle = if (settings.darkMode) "Đang bật chế độ tối" else "Đang dùng chế độ sáng",
          checked = settings.darkMode,
          onCheckedChange = onToggleDarkMode,
          testTag = "switch_dark_mode",
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingsSwitchRow(
          icon = if (settings.notificationsEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsPaused,
          title = "Thông báo ngân sách",
          subtitle = if (hasNotificationPermission) {
            "Đã cấp quyền thông báo trên thiết bị"
          } else {
            "Cần cấp quyền thông báo (Android 13+)"
          },
          checked = settings.notificationsEnabled,
          onCheckedChange = { enabled ->
            onToggleNotifications(enabled)
            if (enabled && !hasNotificationPermission) {
              onRequestNotificationPermission()
            }
          },
          testTag = "switch_notifications",
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingsSwitchRow(
          icon = Icons.Rounded.WarningAmber,
          title = "Cảnh báo khi đạt 80%",
          subtitle = "Nhắc nhở sớm trước khi vượt hạn mức tháng",
          checked = settings.alert80Enabled,
          enabled = settings.notificationsEnabled,
          onCheckedChange = onToggleAlert80,
          testTag = "switch_alert_80",
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingsSwitchRow(
          icon = Icons.Rounded.WarningAmber,
          title = "Cảnh báo khi vượt hạn mức",
          subtitle = "Thông báo ngay khi chi tiêu đạt/vượt 100%",
          checked = settings.alert100Enabled,
          enabled = settings.notificationsEnabled,
          onCheckedChange = onToggleAlert100,
          testTag = "switch_alert_100",
        )
      }
    }

    // Bảo mật & Offline
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Sổ Chi Tiêu Sinh Viên v1.0 • Chạy hoàn toàn offline, không gửi dữ liệu ra ngoài. Mọi giao dịch được tách riêng theo tài khoản.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }
    }

    // Nút Đăng xuất
    item {
      OutlinedButton(
        onClick = { showLogoutConfirm = true },
        colors = ButtonDefaults.outlinedButtonColors(
          contentColor = FinanceTheme.colors.expense,
        ),
        border = BorderStroke(1.dp, FinanceTheme.colors.expense.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("profile_logout_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.Logout,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Đăng xuất",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        )
      }
    }
  }
}

@Composable
private fun SettingsSectionCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 4.dp),
    )
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column { content() }
    }
  }
}

@Composable
private fun SettingsActionRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 14.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(22.dp),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Icon(
      imageVector = Icons.Rounded.ChevronRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun SettingsSwitchRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
  enabled: Boolean = true,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
      modifier = Modifier.size(22.dp),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      enabled = enabled,
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun EditNameDialog(
  currentName: String,
  onSave: suspend (String) -> AuthResult<Unit>,
  onDismiss: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  var name by remember { mutableStateOf(currentName) }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Đổi tên hiển thị") },
    text = {
      OutlinedTextField(
        value = name,
        onValueChange = {
          name = it
          error = null
        },
        label = { Text("Họ và tên") },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("edit_name_input"),
      )
    },
    confirmButton = {
      Button(
        onClick = {
          val err = Validation.validateFullName(name)
          if (err != null) {
            error = err
            return@Button
          }
          scope.launch {
            when (val res = onSave(name)) {
              is AuthResult.Success -> onDismiss()
              is AuthResult.Error -> error = res.message
            }
          }
        },
        modifier = Modifier.testTag("edit_name_save"),
      ) {
        Text("Lưu")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Hủy") }
    },
  )
}

@Composable
private fun ChangePasswordDialog(
  onSubmit: suspend (current: String, newPass: String) -> AuthResult<Unit>,
  onDismiss: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  var currentPassword by remember { mutableStateOf("") }
  var newPassword by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }
  var isLoading by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Đổi mật khẩu") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = currentPassword,
          onValueChange = {
            currentPassword = it
            error = null
          },
          label = { Text("Mật khẩu hiện tại") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("cp_current_input"),
        )
        OutlinedTextField(
          value = newPassword,
          onValueChange = {
            newPassword = it
            error = null
          },
          label = { Text("Mật khẩu mới (>= 6 ký tự)") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("cp_new_input"),
        )
        OutlinedTextField(
          value = confirmPassword,
          onValueChange = {
            confirmPassword = it
            error = null
          },
          label = { Text("Nhập lại mật khẩu mới") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("cp_confirm_input"),
        )
        if (error != null) {
          Text(
            text = error.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        enabled = !isLoading,
        onClick = {
          if (currentPassword.isEmpty()) {
            error = "Vui lòng nhập mật khẩu hiện tại."
            return@Button
          }
          val pErr = Validation.validatePassword(newPassword)
          if (pErr != null) {
            error = pErr
            return@Button
          }
          val cErr = Validation.validateConfirmPassword(newPassword, confirmPassword)
          if (cErr != null) {
            error = cErr
            return@Button
          }
          isLoading = true
          scope.launch {
            when (val res = onSubmit(currentPassword, newPassword)) {
              is AuthResult.Success -> onDismiss()
              is AuthResult.Error -> error = res.message
            }
            isLoading = false
          }
        },
        modifier = Modifier.testTag("cp_save_button"),
      ) {
        Text("Cập nhật")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Hủy") }
    },
  )
}
