package com.jarvislock.app

import android.Manifest
import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var dpm: DevicePolicyManager
    private lateinit var adminComponent: ComponentName
    private lateinit var statusText: TextView
    private lateinit var adminStatus: TextView
    private lateinit var micStatus: TextView
    private lateinit var serviceStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dpm = getSystemService(DevicePolicyManager::class.java)
        adminComponent = ComponentName(this, JarvisDeviceAdminReceiver::class.java)

        statusText = findViewById(R.id.statusText)
        adminStatus = findViewById(R.id.adminStatus)
        micStatus = findViewById(R.id.micStatus)
        serviceStatus = findViewById(R.id.serviceStatus)

        findViewById<Button>(R.id.enableAdminButton).setOnClickListener {
            enableDeviceAdmin()
        }

        findViewById<Button>(R.id.micButton).setOnClickListener {
            requestMicrophone()
        }

        findViewById<Button>(R.id.startButton).setOnClickListener {
            startJarvis()
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun enableDeviceAdmin() {
        if (dpm.isAdminActive(adminComponent)) {
            toast("Lock permission is already enabled")
            refreshStatus()
            return
        }

        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Jarvis Lock needs this one-time authorization to lock your screen when you say the lock command."
            )
        }
        startActivity(intent)
    }

    private fun requestMicrophone() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQUEST_MIC)
            return
        }
        toast("Microphone is already allowed")
        refreshStatus()
    }

    private fun startJarvis() {
        if (!dpm.isAdminActive(adminComponent)) {
            toast("Enable Lock Permission first")
            enableDeviceAdmin()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
        ) {
            toast("Allow microphone first")
            requestMicrophone()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
            return
        }

        try {
            VoiceService.start(this)
            statusText.text = "Jarvis is active"
        } catch (e: Exception) {
            statusText.text = "Jarvis could not start — open the app and try again"
            toast("Android blocked the voice service. Try Start Jarvis again.")
        }
        refreshStatus()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_MIC) {
            if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
                toast("Microphone allowed")
            } else {
                toast("Microphone permission is required for Jarvis")
            }
            refreshStatus()
        } else if (requestCode == REQUEST_NOTIFICATIONS) {
            if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
                startJarvis()
            } else {
                toast("Notification permission is needed for the required foreground-service notification")
            }
            refreshStatus()
        }
    }

    private fun refreshStatus() {
        val admin = dpm.isAdminActive(adminComponent)
        val mic = Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
            checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val service = VoiceService.isRunning

        adminStatus.text = if (admin) "✓ Device Administrator: Enabled" else "Device Administrator: Not enabled"
        micStatus.text = if (mic) "✓ Microphone: Allowed" else "Microphone: Not allowed"
        serviceStatus.text = if (service) "✓ Jarvis Service: Active" else "Jarvis Service: Not active"

        statusText.text = if (admin && mic && service) "Jarvis is active" else "Jarvis is ready"
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val REQUEST_MIC = 1001
        private const val REQUEST_NOTIFICATIONS = 1002
    }
}
