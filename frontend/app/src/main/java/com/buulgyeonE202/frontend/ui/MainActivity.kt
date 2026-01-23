package com.buulgyeonE202.frontend.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.buulgyeonE202.frontend.ui.remote.BluetoothTestScreen
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // 1. 요청할 권한 목록 정의
    private val bluetoothPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT
        )
    } else {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }

    // 2. 권한 요청 런처
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            // 권한 허용됨
        } else {
            // 권한 거부됨 (사용자에게 알림을 띄우거나 기능을 제한해야 함)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 3. 앱 시작 시 권한 요청 실행
        requestPermissionLauncher.launch(bluetoothPermissions)

        setContent {
            FrontendTheme {
                BluetoothTestScreen(
                    onBackClick = { finish() }
                )
            }
        }
    }
}