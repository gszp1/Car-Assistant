package com.github.gszp1.carassistant.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

object NotificationsPermission : AppPermission {

    override val id = "notifications"
    override val title = "Notifications"
    override val rationale =
        "Required for showing car assistant notifications."

    override fun isGranted(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    override fun request(context: Context): PermissionRequest =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            PermissionRequest.RequestRuntimePermissions(
                listOf(Manifest.permission.POST_NOTIFICATIONS),
            )
        } else {
            PermissionRequest.OpenSettings(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
            )
        }
}
