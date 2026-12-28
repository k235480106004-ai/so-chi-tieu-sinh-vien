package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object BudgetNotifier {
  const val CHANNEL_ID = "budget_alerts"
  private const val NOTIFICATION_ID_80 = 1080
  private const val NOTIFICATION_ID_100 = 1100

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val name = context.getString(R.string.notification_channel_budget_name)
      val desc = context.getString(R.string.notification_channel_budget_desc)
      val channel = NotificationChannel(
        CHANNEL_ID,
        name,
        NotificationManager.IMPORTANCE_DEFAULT,
      ).apply {
        description = desc
      }
      val manager = context.getSystemService(NotificationManager::class.java)
      manager?.createNotificationChannel(channel)
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun notifyNearLimit(context: Context, yearMonth: String, spent: Long, limit: Long) {
    if (!hasNotificationPermission(context)) return
    ensureChannel(context)
    val percent = if (limit > 0) ((spent * 100) / limit).toInt() else 80
    val title = "Sắp chạm hạn mức ${Formatters.formatMonthYear(yearMonth)}"
    val body = "Bạn đã chi ${Formatters.formatVnd(spent)} ($percent% hạn mức ${Formatters.formatVnd(limit)}). Hãy cân nhắc chi tiêu nhé!"
    postNotification(context, NOTIFICATION_ID_80, title, body)
  }

  fun notifyExceededLimit(context: Context, yearMonth: String, spent: Long, limit: Long) {
    if (!hasNotificationPermission(context)) return
    ensureChannel(context)
    val over = spent - limit
    val title = "Đã vượt hạn mức ${Formatters.formatMonthYear(yearMonth)}"
    val body = "Chi tiêu đã vượt ${Formatters.formatVnd(over)} (Tổng chi: ${Formatters.formatVnd(spent)} / ${Formatters.formatVnd(limit)})."
    postNotification(context, NOTIFICATION_ID_100, title, body)
  }

  private fun postNotification(
    context: Context,
    notificationId: Int,
    title: String,
    body: String,
  ) {
    val intent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingIntent = PendingIntent.getActivity(
      context,
      notificationId,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_notification_wallet)
      .setContentTitle(title)
      .setContentText(body)
      .setStyle(NotificationCompat.BigTextStyle().bigText(body))
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .setContentIntent(pendingIntent)
      .setAutoCancel(true)
      .build()

    try {
      NotificationManagerCompat.from(context).notify(notificationId, notification)
    } catch (_: SecurityException) {
      // Quyền thông báo chưa được cấp
    }
  }
}
