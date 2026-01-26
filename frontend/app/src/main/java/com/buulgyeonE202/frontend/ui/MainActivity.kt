package com.buulgyeonE202.frontend.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.buulgyeonE202.frontend.data.manager.BluetoothManager
import com.buulgyeonE202.frontend.data.manager.HidControlManager
import com.buulgyeonE202.frontend.ui.camera.view.CameraPage
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

// 26.01.26 백수연(AI) 테스트용 CameraPage 임포트 추가
import com.buulgyeonE202.frontend.ui.camera.view.CameraPage

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var hidControlManager: HidControlManager
    @Inject lateinit var bluetoothManager: BluetoothManager

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.all { it }) {
            try { hidControlManager.initialize() } catch (e: Exception) { e.printStackTrace() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bluetoothPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_ADVERTISE)
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        requestPermissionLauncher.launch(bluetoothPermissions)
        try { hidControlManager.initialize() } catch (e: Exception) { e.printStackTrace() }

        setContent {
            FrontendTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()

<<<<<<< HEAD
                    // ✅ [테스트 설정] 카메라 페이지로 시작 고정
                    NavHost(navController = navController, startDestination = "camera") {
                        composable("camera") { CameraPage(navController = navController) }

                        // 🚨 [크래시 방지] 탭바 이동 시 앱 종료 방지용 빈 화면
                        composable("gesture_home") { }
                        composable("setting") { }
                        composable("login") { }
                    }
=======
//                    NavHost(
//                        navController = navController,
//                        startDestination = "debug_menu"
//                    ) {
//                        composable("debug_menu") {
//                            DebugMenu(onGo = { route -> navController.navigate(route) })
//                        }
//
//                        composable("universal_test") {
//                            UniversalTestScreen()
//                        }
//
//                        composable("debug_login_error") {
//                            DebugLoginErrorScreen()
//                        }
//
//                        composable("debug_email_format_error") {
//                            DebugEmailFormatErrorScreen()
//                        }
//
//                        composable("debug_code_error") {
//                            DebugCodeErrorScreen()
//                        }
//
//                        composable("debug_password_error") {
//                            DebugPasswordErrorScreen()
//                        }
//                    }
                    // 26.01.26 백수연(AI) 테스트용
                    // 테스트 안할 때는 주석처리 하고 위의 Nev 주석 다 풀 것
                    CameraPage()
>>>>>>> feature/AI-16-android-AI
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        hidControlManager.restoreName()
    }
}