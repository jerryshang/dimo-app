package com.wanontech.dimo.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.wanontech.dimo.shutdown

class UpdateReceiver : BroadcastReceiver() {
  override fun onReceive(
    context: Context,
    intent: Intent?,
  ) {
    if (intent?.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
      shutdown()
      // Restart the app after an update
      val packageManager = context.packageManager
      val launchIntent = packageManager.getLaunchIntentForPackage(context.packageName)
      launchIntent?.apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        // Ensure the intent is explicit for Android 12+ (API 31+)
        setPackage(context.packageName)
      }?.let { context.startActivity(it) }
    }
  }
}
