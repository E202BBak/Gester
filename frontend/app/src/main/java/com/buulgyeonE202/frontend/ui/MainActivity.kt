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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.buulgyeonE202.frontend.data.manager.BluetoothManager
import com.buulgyeonE202.frontend.data.manager.HidControlManager
import com.buulgyeonE202.frontend.ui.auth.view.LoginScreen
import com.buulgyeonE202.frontend.ui.auth.view.SignupScreen
import com.buulgyeonE202.frontend.ui.camera.view.CameraPage // 🔥 추가
import com.buulgyeonE202.frontend.ui.settings.view.SettingsPage // 🔥 추가
import com.buulgyeonE202.frontend.ui.gesture.view.GestureActionSelectionScreen
import com.buulgyeonE202.frontend.ui.gesture.view.GestureAssignmentScreen
import com.buulgyeonE202.frontend.ui.gesture.view.GestureDetailScreen
import com.buulgyeonE202.frontend.ui.gesture.view.GestureHomeScreen
import com.buulgyeonE202.frontend.ui.gesture.view.GestureNameInputScreen
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import dagger.hilt.android.AndroidEntryPoint
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import javax.inject.Inject

// 26.01.26 백수연(AI) 테스트용 CameraPage 임포트 추가
import com.buulgyeonE202.frontend.ui.camera.view.CameraPage

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var hidControlManager: HidControlManager
    @Inject lateinit var bluetoothManager: BluetoothManager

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
        if (permissions.values.all { it }) {
            try { hidControlManager.initialize() } catch (e: Exception) { e.printStackTrace() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestPermissionLauncher.launch(bluetoothPermissions)
        try { hidControlManager.initialize() } catch (e: Exception) { e.printStackTrace() }

        setContent {
            FrontendTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "login") {

                        // 1. 로그인 화면
                        composable("login") {
                            LoginScreen(navController = navController)
                        }

                        // 2. 회원가입 화면
                        composable("signup") {
                            SignupScreen(navController = navController)
                        }

                        // 3. 제스처 홈 (메인 리스트)
                        composable("gesture_home") {
                            GestureHomeScreen(navController = navController)
                        }

                        // 4. 카메라 페이지 (새로 추가됨)
                        composable("camera") {
                            CameraPage(navController = navController)
                        }

                        composable("setting") {
                            SettingsPage(
                                email = "parksh@ssafy.com", // 뷰모델의 이메일 데이터 연결
                                onPasswordChangeClick = { /* 비밀번호 변경 화면 이동 */ },
                                onLogoutClick = {
                                    // 로그아웃 로직 수행 후 로그인 화면으로 이동
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onWithdrawClick = { /* 회원 탈퇴 로직 */ },
                                gimbalStatusText = "연결됨", // 실제 뷰모델 상태값 연결
                                pcStatusText = "미연결",
                                gimbalConnected = true,
                                pcConnected = false,
                                onGimbalClick = { /* 짐벌 연결 설정 이동 */ },
                                onPcClick = { /* PC 연결 설정 이동 */ }
                            )
                        }
                        // 6. 프리셋 상세 화면
                        composable(
                            route = "detail/{presetName}",
                            arguments = listOf(navArgument("presetName") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val presetName = backStackEntry.arguments?.getString("presetName") ?: ""
                            GestureDetailScreen(
                                navController = navController,
                                presetName = presetName
                            )
                        }

                        // 7. 프리셋 이름 입력 화면
                        composable("gesture_name_input") {
                            GestureNameInputScreen(
                                onBackClick = { navController.popBackStack() },
                                onNextClick = { presetName ->
                                    val encodedName = URLEncoder.encode(presetName, StandardCharsets.UTF_8.toString())
                                    navController.navigate("gesture_action_selection/$encodedName")
                                }
                            )
                        }

                        // 8. 기능 선택 화면
                        composable(
                            route = "gesture_action_selection/{presetName}",
                            arguments = listOf(navArgument("presetName") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val presetName = backStackEntry.arguments?.getString("presetName") ?: ""

                            GestureActionSelectionScreen(
                                onBackClick = { navController.popBackStack() },
                                onActionSelected = { actionItem ->
                                    val encodedTitle = URLEncoder.encode(actionItem.title, StandardCharsets.UTF_8.toString())
                                    val encodedDesc = URLEncoder.encode(actionItem.description, StandardCharsets.UTF_8.toString())
                                    val encodedPresetName = URLEncoder.encode(presetName, StandardCharsets.UTF_8.toString())

                                    navController.navigate("gesture_assignment/$encodedPresetName/$encodedTitle/$encodedDesc")
                                }
                            )
                        }

                        // 9. 제스처 할당 화면
                        composable(
                            route = "gesture_assignment/{presetName}/{actionTitle}/{actionDescription}",
                            arguments = listOf(
                                navArgument("presetName") { type = NavType.StringType },
                                navArgument("actionTitle") { type = NavType.StringType },
                                navArgument("actionDescription") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val presetName = backStackEntry.arguments?.getString("presetName") ?: ""
                            val title = backStackEntry.arguments?.getString("actionTitle") ?: ""
                            val desc = backStackEntry.arguments?.getString("actionDescription") ?: ""

                            GestureAssignmentScreen(
                                presetName = presetName,
                                actionTitle = title,
                                actionDescription = desc,
                                onBackClick = { navController.popBackStack() },
                                onSaveClick = { _, _ ->
                                    navController.navigate("detail/$presetName") {
                                        popUpTo("gesture_home") { inclusive = false }
                                    }
                                }
                            )
                        }
                    }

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
//                    CameraPage()

                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        hidControlManager.restoreName()
    }
}