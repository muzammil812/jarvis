package com.jarvislock.app

import android.content.BroadcastReceiver
import android.content.Context
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED -> {
                try {
                    val dpm = context.getSystemService(DevicePolicyManager::class.java)
                    val admin = ComponentName(context, JarvisDeviceAdminReceiver::class.java)
                    val micAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
                        context.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                    if (!dpm.isAdminActive(admin) || !micAllowed) return

                    // Android 12+/14+ may block starting a microphone FGS from boot/background.
                    // We deliberately do not bypass that restriction.
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(Intent(context, VoiceService::class.java))
                    } else {
                        context.startService(Intent(context, VoiceService::class.java))
                    }
                } catch (_: Exception) {
                    // User can open the app and press Start Jarvis when the OS blocks boot startup.
                }
            }
        }
    }
}
