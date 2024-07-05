package com.wanontech.dimo

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.PendingIntent.FLAG_IMMUTABLE
import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService

class CoreService : LifecycleService() {
  companion object {
    private val LAUNCHER = ForegroundServiceLauncher(CoreService::class.java)

    @JvmStatic
    fun start(context: Context) = LAUNCHER.startService(context)

    @JvmStatic
    fun stop(context: Context) = LAUNCHER.stopService(context)
  }

  override fun onCreate() {
    super.onCreate()

    prepareNotification()

    startForeground(
      FGSERVICE_ID,
      buildNotification(
        getString(R.string.title_notification),
        getString(R.string.prompt_click_notification),
      ),
    )

    LAUNCHER.onServiceCreated(this)
  }

  override fun onStartCommand(
    intent: Intent?,
    flags: Int,
    startId: Int,
  ): Int {
    super.onStartCommand(intent, flags, startId)

    return START_STICKY
  }

  override fun onDestroy() {
    super.onDestroy()
    LAUNCHER.onServiceDestroyed()
  }

  private fun prepareNotification() {
    val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    // From Android O, it's necessary to create a notification channel first.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      try {
        with(
          NotificationChannel(
            MAIN_CHANNEL_ID,
            getString(R.string.name_notification_channel),
            NotificationManager.IMPORTANCE_DEFAULT,
          ),
        ) {
          enableLights(false)
          setShowBadge(false)
          enableVibration(false)
          setSound(null, null)
          lockscreenVisibility = Notification.VISIBILITY_PUBLIC
          manager.createNotificationChannel(this)
        }
      } catch (ignored: Exception) {
        ignored.printStackTrace()
        // Ignore exception.
      }
    }
  }

  private fun buildNotification(
    title: String,
    content: String,
  ): Notification =
    NotificationCompat
      .Builder(this, MAIN_CHANNEL_ID)
      .setContentIntent(
        PendingIntent.getActivity(
          applicationContext,
          codeMainIntent,
          Intent(applicationContext, MainActivity::class.java)
            .apply {
              putExtra("notification", true)
              flags = FLAG_ACTIVITY_SINGLE_TOP
            },
          FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE,
        ),
      ).setTicker(null)
      .setContentTitle(title)
      .setContentText(content)
      .setAutoCancel(false)
      .setOngoing(true)
      .setShowWhen(false)
      .setSmallIcon(R.drawable.wifi)
      .setPriority(NotificationManager.IMPORTANCE_HIGH)
      .build()
}
