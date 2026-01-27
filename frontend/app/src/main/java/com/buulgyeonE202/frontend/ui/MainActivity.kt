package com.buulgyeonE202.frontend.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.buulgyeonE202.frontend.data.manager.BluetoothManager
import com.buulgyeonE202.frontend.data.manager.HidControlManager
import com.buulgyeonE202.frontend.ui.remote.view.UniversalTestScreen
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var hidControlManager: HidControlManager
    @Inject lateinit var bluetoothManager: BluetoothManager

    // ★ Android 12 이상 권한 요청 목록 (ADVERTISE 필수)
    private val bluetoothPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_ADVERTISE
        )
    } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // 권한 허용되면 HID(키보드) 기능 켜기
        if (permissions.values.all { it }) {
            hidControlManager.initialize()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. 앱 켜지면 권한 팝업 띄우기
        requestPermissionLauncher.launch(bluetoothPermissions)

        // 2. 이미 권한 있으면 바로 HID 초기화
        try { hidControlManager.initialize() } catch (e: Exception) { e.printStackTrace() }

        setContent {
            FrontendTheme {
                // 통합 테스트 화면 표시
                UniversalTestScreen()
            }
        }
    }

    // ★ [추가] 앱 종료 시 이름 복구
    override fun onDestroy() {
        super.onDestroy()
        hidControlManager.restoreName()
    }
}