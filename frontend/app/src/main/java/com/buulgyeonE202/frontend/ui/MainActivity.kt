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
import com.buulgyeonE202.frontend.ui.camera.view.CameraPage
import com.buulgyeonE202.frontend.ui.settings.view.SettingsPage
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

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var hidControlManager: HidControlManager
    @Inject lateinit var bluetoothManager: BluetoothManager

    // ... (블루투스 권한 관련 코드는 기존과 동일하여 생략 가능하지만 유지)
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

                        // 1~5. 기본 화면들 (로그인, 회원가입, 홈, 카메라, 설정) - 기존 유지
                        composable("login") { LoginScreen(navController = navController) }
                        composable("signup") { SignupScreen(navController = navController) }
                        composable("gesture_home") { GestureHomeScreen(navController = navController) }
                        composable("camera") { CameraPage(navController = navController) }

                        composable("setting") {
                            SettingsPage(
                                email = "parksh@ssafy.com",
                                onPasswordChangeClick = { },
                                onLogoutClick = {
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onWithdrawClick = { },
                                gimbalStatusText = "연결됨",
                                pcStatusText = "미연결",
                                gimbalConnected = true,
                                pcConnected = false,
                                onGimbalClick = { },
                                onPcClick = { }
                            )
                        }

                        // 🔥 [수정 1] 프리셋 상세 화면 (ID 기반으로 변경)
                        // 기존: detail/{presetName} -> 변경: detail/{mappingId}
                        composable(
                            route = "gesture_detail/{mappingId}",
                            arguments = listOf(navArgument("mappingId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val mappingId = backStackEntry.arguments?.getInt("mappingId") ?: 0

                            // ⚠️ 주의: GestureDetailScreen도 mappingId를 받도록 수정되어야 합니다.
                            GestureDetailScreen(
                                navController = navController,
                                mappingId = mappingId // 여기 빨간줄 뜨면 DetailScreen 파라미터 수정 필요
                            )
                        }

                        // 🔥 [수정 2] 프리셋 이름 입력 화면
                        composable("gesture_name_input") {
                            GestureNameInputScreen(
                                onBackClick = { navController.popBackStack() },
                                // 여기서 뷰모델이 생성 성공 후 mappingId(Int)를 넘겨준다고 가정
                                onNextClick = { mappingId ->
                                    // 생성된 ID를 들고 상세 화면으로 이동
                                    navController.navigate("gesture_detail/$mappingId") {
                                        // 입력 화면은 백스택에서 제거 (뒤로가기 시 홈으로)
                                        popUpTo("gesture_home") { inclusive = false }
                                    }
                                }
                            )
                        }

                        // 🔥 [수정 3] 기능 선택 화면 (ID 전달 추가)
                        // 상세화면(Detail)에서 + 버튼 누를 때 mappingId를 넘겨줘야 함
                        composable(
                            route = "gesture_action_selection/{mappingId}",
                            arguments = listOf(navArgument("mappingId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val mappingId = backStackEntry.arguments?.getInt("mappingId") ?: 0

                            GestureActionSelectionScreen(
                                onBackClick = { navController.popBackStack() },
                                onActionSelected = { actionItem ->
                                    // 한글 인코딩
                                    val encodedTitle = URLEncoder.encode(actionItem.title, StandardCharsets.UTF_8.toString())
                                    val encodedDesc = URLEncoder.encode(actionItem.description, StandardCharsets.UTF_8.toString())

                                    // 🔥 mappingId와 actionId를 함께 전달
                                    navController.navigate("gesture_assignment/$mappingId/${actionItem.id}/$encodedTitle/$encodedDesc")
                                }
                            )
                        }

                        // 🔥 [수정 4] 제스처 할당 화면 (최종 매핑)
                        // mappingId, actionId, 텍스트들을 모두 받음
                        composable(
                            route = "gesture_assignment/{mappingId}/{actionId}/{actionTitle}/{actionDescription}",
                            arguments = listOf(
                                navArgument("mappingId") { type = NavType.IntType }, // 매핑 그룹 ID
                                navArgument("actionId") { type = NavType.IntType },  // 선택한 기능 ID
                                navArgument("actionTitle") { type = NavType.StringType },
                                navArgument("actionDescription") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val mappingId = backStackEntry.arguments?.getInt("mappingId") ?: 0
                            val actionId = backStackEntry.arguments?.getInt("actionId") ?: 0
                            val title = backStackEntry.arguments?.getString("actionTitle") ?: ""
                            val desc = backStackEntry.arguments?.getString("actionDescription") ?: ""

                            GestureAssignmentScreen(
                                mappingId = mappingId,
                                actionId = actionId,
                                actionTitle = title,
                                actionDescription = desc,
                                onBackClick = { navController.popBackStack() },
                                onSaveComplete = {
                                    // 저장이 완료되면 상세 페이지로 돌아가서 갱신된 목록 확인
                                    navController.popBackStack("gesture_detail/$mappingId", inclusive = false)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        hidControlManager.restoreName()
    }
}