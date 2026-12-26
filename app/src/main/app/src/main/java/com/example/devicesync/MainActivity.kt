package com.example.devicesync

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        updateStatusAndStartService()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val model = "${Build.MANUFACTURER} ${Build.MODEL}".trim()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 80, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Device Sync"
            textSize = 24f
        }

        statusText = TextView(this).apply {
            text = "Model: $model\nChecking permissions..."
            textSize = 15f
            setPadding(0, 24, 0, 32)
        }

        val startBtn = Button(this).apply {
            text = "Grant Permissions & Start Sync"
            setOnClickListener { requestRequiredPermissions() }
        }

        root.addView(title)
        root.addView(statusText)
        root.addView(startBtn)
        setContentView(root)

        requestRequiredPermissions()
    }

    private fun requiredPermissions(): Array<String> {
        val list = mutableListOf(
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_SMS
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        return list.toTypedArray()
    }

    private fun hasAllPermissions(): Boolean {
        return requiredPermissions().all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestRequiredPermissions() {
        if (hasAllPermissions()) {
            updateStatusAndStartService()
        } else {
            permissionLauncher.launch(requiredPermissions())
        }
    }

    private fun updateStatusAndStartService() {
        val model = "${Build.MANUFACTURER} ${Build.MODEL}".trim()
        val intent = Intent(this, SyncForegroundService::class.java)
        ContextCompat.startForegroundService(this, intent)

        val granted = hasAllPermissions()
        statusText.text = if (granted) {
            "Model: $model\nStatus: Active (Foreground notification running)"
        } else {
            "Model: $model\nStatus: Service started, grant Call/SMS permissions in Settings if locked."
        }
    }
}
