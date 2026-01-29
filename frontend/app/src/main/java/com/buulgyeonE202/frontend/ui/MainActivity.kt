package com.buulgyeonE202.frontend.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.navigation.navArgument

import com.buulgyeonE202.frontend.data.manager.BluetoothManager
import com.buulgyeonE202.frontend.data.manager.HidControlManager
import com.buulgyeonE202.frontend.data.manager.TokenManager

import com.buulgyeonE202.frontend.ui.auth.view.LoginScreen
import com.buulgyeonE202.frontend.ui.auth.view.SignupScreen
import com.buulgyeonE202.frontend.ui.auth.model.AuthFlowType
import com.buulgyeonE202.frontend.ui.auth.model.AuthStep
import com.buulgyeonE202.frontend.ui.auth.view.AuthCodePage
import com.buulgyeonE202.frontend.ui.auth.viewmodel.AuthFlowViewModel
import com.buulgyeonE202.frontend.ui.auth.viewmodel.AuthViewModel

import com.buulgyeonE202.frontend.ui.camera.view.CameraPage

import com.buulgyeonE202.frontend.ui.gesture.view.GestureActionSelectionScreen
import com.buulgyeonE202.frontend.ui.gesture.view.GestureAssignmentScreen
import com.buulgyeonE202.frontend.ui.gesture.view.GestureDetailScreen
import com.buulgyeonE202.frontend.ui.gesture.view.GestureHomeScreen
import com.buulgyeonE202.frontend.ui.gesture.view.GestureNameEditScreen

import com.buulgyeonE202.frontend.ui.settings.view.SettingsPage
import com.buulgyeonE202.frontend.ui.settings.view.PasswordChangePage
import com.buulgyeonE202.frontend.ui.settings.view.WithdrawPage
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme

import dagger.hilt.android.AndroidEntryPoint
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var hidControlManager: HidControlManager
    @Inject lateinit var bluetoothManager: BluetoothManager
    @Inject lateinit var tokenManager: TokenManager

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

        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            FrontendTheme {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val context = LocalContext.current
                    val navController = rememberNavController()
                    val authFlowViewModel: AuthFlowViewModel = hiltViewModel()

                    NavHost(navController = navController, startDestination = "login") {

                        // ==========================================
                        // 1. 기본 화면 (로그인, 회원가입, 홈, 카메라, 설정)
                        // ==========================================
                        composable("login") { LoginScreen(navController = navController) }
                        composable("signup") { SignupScreen(navController = navController) }
                        composable("gesture_home") { GestureHomeScreen(navController = navController) }
                        composable("camera") { CameraPage(navController = navController) }

                        composable("setting") {
                            val authViewModel: AuthViewModel = hiltViewModel()
                            val userEmail = remember { tokenManager.getUserEmail() }

                            SettingsPage(
                                navController = navController,
                                email = userEmail,
                                onPasswordChangeClick = {
                                    authFlowViewModel.initFlow(AuthFlowType.CHANGE_PASSWORD, email = userEmail)
                                    navController.navigate("password_verify")
                                },
                                onLogoutClick = {
                                    authViewModel.logout {
                                        navController.navigate("login") {
                                            popUpTo(0) { inclusive = true } // 스택 싹 비우기
                                        }
                                    }
                                },
                                onWithdrawClick = {
                                    navController.navigate("withdraw")
                                },
                                gimbalStatusText = "연결됨",
                                pcStatusText = "미연결",
                                gimbalConnected = true,
                                pcConnected = false,
                                onGimbalClick = { },
                                onPcClick = { }
                            )
                        }

                        // ==========================================
                        // 2. 설정 관련 신규 경로
                        // ==========================================

                        // 인증번호 입력 화면 (Password용)
                        composable("password_auth_code") {
                            // 실제 구현 시 AuthViewModel 등을 통해 code와 timer 상태를 관리해야 합니다.
                            AuthCodePage(
                                flowType = AuthFlowType.RESET_PASSWORD,
                                code = "", // ViewModel 상태 연결 필요
                                onCodeChange = { /* ViewModel 업데이트 */ },
                                secondsLeft = 180,
                                onBack = { navController.popBackStack() },
                                onNext = {
                                    // 인증 성공 시 서버에서 받은 verificationToken을 가지고 이동한다고 가정
                                    val dummyToken = "sample_token"
                                    navController.navigate("password_change/$dummyToken")
                                }
                            )
                        }

                        // 비밀번호 변경 입력 화면
                        composable(
                            route = "password_change/{token}",
                            arguments = listOf(navArgument("token") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val token = backStackEntry.arguments?.getString("token") ?: ""
                            PasswordChangePage(
                                onBack = { navController.popBackStack() },
                                onSubmit = { current, next, confirm ->
                                    // API 1.4 호출 로직 (token 포함)
                                    // 성공 시 다시 설정으로 이동하거나 홈으로 이동
                                    navController.popBackStack("setting", inclusive = false)
                                }
                            )
                        }

                        // 회원탈퇴 화면
                        composable("withdraw") {
                            WithdrawPage(
                                onStay = { navController.popBackStack() },
                                onWithdraw = {
                                    // API 1.6 회원탈퇴 호출 후 로그인 화면으로 이동
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // ==========================================
                        // 2. 프리셋 생성 및 수정 (이름 입력)
                        // ==========================================

                        // + 버튼 클릭 시 이동할 '생성' 경로 (ID가 없는 상태)
                        composable("gesture_name_input") {
                            GestureNameEditScreen(
                                mappingId = 0, // 생성 시에는 ID를 0이나 적절한 기본값으로 전달
                                currentName = "",
                                onBackClick = { navController.popBackStack() },
                                onSuccess = {
                                    // 생성 완료 후 홈으로 돌아와서 리스트가 갱신되도록 처리
                                    navController.popBackStack()
                                }
                            )
                        }

                        // 기존에 있던 '수정' 경로 (이미 ID가 있는 상태)
                        composable(
                            route = "gesture_name_edit/{mappingId}/{currentName}",
                            arguments = listOf(
                                navArgument("mappingId") { type = NavType.IntType },
                                navArgument("currentName") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val mappingId = backStackEntry.arguments?.getInt("mappingId") ?: 0
                            val currentName = java.net.URLDecoder.decode(
                                backStackEntry.arguments?.getString("currentName") ?: "",
                                "UTF-8"
                            )

                            GestureNameEditScreen(
                                mappingId = mappingId,
                                currentName = currentName,
                                onBackClick = { navController.popBackStack() },
                                onSuccess = { navController.popBackStack() }
                            )
                        }

                        // ==========================================
                        // 3. 프리셋 상세 화면 (GestureDetailScreen)
                        // ==========================================
                        composable(
                            route = "gesture_detail/{mappingId}/{presetTitle}", // 🔥 경로 수정
                            arguments = listOf(
                                navArgument("mappingId") { type = NavType.IntType },
                                navArgument("presetTitle") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val mappingId = backStackEntry.arguments?.getInt("mappingId") ?: 0
                            val presetTitle = backStackEntry.arguments?.getString("presetTitle") ?: ""

                            GestureDetailScreen(
                                navController = navController,
                                mappingId = mappingId,
                                initialTitle = presetTitle,
                                onAddClick = {
                                    navController.navigate("gesture_action_selection/$mappingId")
                                }
                            )
                        }

                        // ==========================================
                        // 4. 기능 선택 화면 (GestureActionSelectionScreen)
                        // ==========================================
                        composable(
                            route = "gesture_action_selection/{mappingId}",
                            arguments = listOf(navArgument("mappingId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val mappingId = backStackEntry.arguments?.getInt("mappingId") ?: 0

                            GestureActionSelectionScreen(
                                mappingId = mappingId,
                                onBackClick = { navController.popBackStack() },

                                onActionSelected = { actionItem ->
                                    // 한글/특수문자 깨짐 방지 인코딩
                                    val encodedTitle = URLEncoder.encode(actionItem.title, StandardCharsets.UTF_8.toString())
                                    val encodedDesc = URLEncoder.encode(actionItem.description ?: "", StandardCharsets.UTF_8.toString())

                                    // 경로 맨 끝에 '/-1' 추가
                                    // (새로 추가하는 것이므로 기존 제스처 ID가 없다는 뜻으로 -1을 보냄)
                                    navController.navigate("gesture_assignment/$mappingId/${actionItem.id}/$encodedTitle/$encodedDesc/-1")
                                }
                            )
                        }

                        // ==========================================
                        // 5. 제스처 할당 화면 (GestureAssignmentScreen)
                        // ==========================================
                        composable(
                            route = "gesture_assignment/{mappingId}/{actionId}/{actionTitle}/{actionDescription}/{currentGestureId}",
                            arguments = listOf(
                                navArgument("mappingId") { type = NavType.IntType },
                                navArgument("actionId") { type = NavType.IntType },
                                navArgument("actionTitle") { type = NavType.StringType },
                                navArgument("actionDescription") { type = NavType.StringType },
                                // 2. 파라미터 정의 추가
                                navArgument("currentGestureId") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val mappingId = backStackEntry.arguments?.getInt("mappingId") ?: 0
                            val actionId = backStackEntry.arguments?.getInt("actionId") ?: 0
                            val title = backStackEntry.arguments?.getString("actionTitle") ?: ""
                            val desc = backStackEntry.arguments?.getString("actionDescription") ?: ""

                            // 3. 넘어온 ID 꺼내기 (없으면 -1)
                            val currentGestureId = backStackEntry.arguments?.getInt("currentGestureId") ?: -1

                            GestureAssignmentScreen(
                                mappingId = mappingId,
                                actionId = actionId,
                                actionTitle = title,
                                actionDescription = desc,
                                currentGestureId = currentGestureId, // 4. 화면으로 전달 (이 파라미터가 빨간줄 뜨면 Screen 파일에 파라미터 추가 필요)
                                onBackClick = { navController.popBackStack() },
                                onSaveComplete = {
                                    navController.popBackStack("gesture_detail/{mappingId}/{presetTitle}", inclusive = false)
                                }
                            )
                        }

                        // 인증번호 입력 화면
                        composable("password_verify") {
                            val uiState by authFlowViewModel.uiState.collectAsState()

                            AuthCodePage(
                                flowType = uiState.flowType,
                                code = uiState.code,
                                onCodeChange = { authFlowViewModel.onCodeChange(it) },
                                secondsLeft = uiState.secondsLeft,
                                codeError = uiState.codeError,
                                onBack = { navController.popBackStack() },
                                onNext = {
                                    // 인증 성공 시 PASSWORD 단계로 넘어가므로 화면 이동 로직 작성
                                    authFlowViewModel.onPrimaryClick()
                                }
                            )

                            // 인증 성공하여 다음 단계(PASSWORD)가 되면 비번 입력 화면으로 이동
                            LaunchedEffect(uiState.step) {
                                if (uiState.step == AuthStep.PASSWORD) {
                                    navController.navigate("password_change_input")
                                }
                            }
                        }

                        // 비밀번호 입력 화면
                        composable("password_change_input") {
                            val uiState by authFlowViewModel.uiState.collectAsState()

                            PasswordChangePage(
                                onBack = { navController.popBackStack() },
                                onSubmit = { current, next, confirm ->
                                    // ViewModel 로직 호출
                                    authFlowViewModel.onCurrentPasswordChange(current)
                                    authFlowViewModel.onPasswordChange(next)
                                    authFlowViewModel.onPasswordConfirmChange(confirm)
                                    authFlowViewModel.onPrimaryClick()
                                }
                            )

                            // 최종 완료 시 설정창으로 복귀
                            LaunchedEffect(uiState.isComplete) {
                                if (uiState.isComplete) {
                                    Toast.makeText(context, "비밀번호가 변경되었습니다.", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack("setting", inclusive = false)
                                }
                            }
                        }

                        composable("withdraw") {
                            // AuthViewModel 가져오기
                            val authViewModel: AuthViewModel = hiltViewModel()
                            val isWithdrawn by authViewModel.isWithdrawn.collectAsState()
                            val context = LocalContext.current

                            WithdrawPage(
                                onStay = {
                                    navController.popBackStack()
                                },
                                onWithdraw = {
                                    // 실제 탈퇴 API 호출
                                    authViewModel.withdrawAccount()
                                }
                            )

                            // 탈퇴 처리가 완료되면 로그인 화면으로 이동
                            LaunchedEffect(isWithdrawn) {
                                if (isWithdrawn) {
                                    Toast.makeText(context, "탈퇴가 완료되었습니다.", Toast.LENGTH_SHORT).show()
                                    navController.navigate("login") {
                                        // 모든 백스택을 비우고 로그인 화면을 시작점으로 설정
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            }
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