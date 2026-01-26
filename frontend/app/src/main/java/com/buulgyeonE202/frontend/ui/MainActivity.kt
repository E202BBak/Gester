package com.buulgyeonE202.frontend.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.buulgyeonE202.frontend.data.manager.BluetoothManager
import com.buulgyeonE202.frontend.data.manager.HidControlManager
import com.buulgyeonE202.frontend.ui.auth.flow.component.CodeStep
import com.buulgyeonE202.frontend.ui.auth.flow.component.EmailStep
import com.buulgyeonE202.frontend.ui.auth.flow.component.PasswordStep
import com.buulgyeonE202.frontend.ui.auth.view.LoginContent
import com.buulgyeonE202.frontend.ui.remote.view.UniversalTestScreen
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import com.buulgyeonE202.frontend.ui.theme.LightGray
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

// 26.01.26 백수연(AI) 테스트용 CameraPage 임포트 추가
import com.buulgyeonE202.frontend.ui.camera.view.CameraPage

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var hidControlManager: HidControlManager
    @Inject lateinit var bluetoothManager: BluetoothManager

    // Android 12 이상 권한 요청 목록 (ADVERTISE 포함)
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
            hidControlManager.initialize()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1) 앱 켜지면 권한 팝업
        requestPermissionLauncher.launch(bluetoothPermissions)

        // 2) 이미 권한 있으면 초기화 시도
        try {
            hidControlManager.initialize()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        setContent {
            FrontendTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()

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
                }
            }
        }
    }

    // 앱 종료 시 이름 복구
    override fun onDestroy() {
        super.onDestroy()
        hidControlManager.restoreName()
    }
}

@Composable
private fun DebugMenu(
    onGo: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(20.dp)
    ) {
        Text(
            text = "✅ Debug Menu",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        DebugMenuItem(
            title = "0) 통합 테스트 화면",
            subtitle = "UniversalTestScreen 이동",
            onClick = { onGo("universal_test") }
        )

        DebugMenuItem(
            title = "1) 로그인 실패 에러 표시",
            subtitle = "“이메일 또는 비밀번호가 올바르지 않습니다.”",
            onClick = { onGo("debug_login_error") }
        )

        DebugMenuItem(
            title = "2) 이메일 형식 에러 표시",
            subtitle = "“이메일 형식이 올바르지 않습니다.”",
            onClick = { onGo("debug_email_format_error") }
        )

        DebugMenuItem(
            title = "3) 인증번호 틀림 에러 표시",
            subtitle = "“인증번호가 올바르지 않습니다.”",
            onClick = { onGo("debug_code_error") }
        )

        DebugMenuItem(
            title = "4) 비밀번호 에러 표시",
            subtitle = "“비밀번호는 8자 이상… / 비밀번호 불일치”",
            onClick = { onGo("debug_password_error") }
        )
    }
}

@Composable
private fun DebugMenuItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
        )
    }
}

/** 1) 로그인 실패 에러 표시 확인 */
@Composable
private fun DebugLoginErrorScreen() {
    LoginContent(
        onLoginClick = { _, _ -> /* no-op */ },
        onSignupClick = { /* no-op */ },
        isAutoLoginChecked = false,
        onAutoLoginChange = {},
        loginError = "이메일 또는 비밀번호가 올바르지 않습니다.",
        onInputChange = { /* no-op */ }
    )
}

/** 2) 이메일 형식 에러 표시 확인 */
@Composable
private fun DebugEmailFormatErrorScreen() {
    var email by remember { mutableStateOf("abc") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        EmailStep(
            mainTitle = "만나서 반가워요.\n이메일을 입력해주세요!",
            email = email,
            onEmailChange = { email = it },
            errorMessage = "이메일 형식이 올바르지 않습니다."
        )
    }
}

/** 3) 인증번호 틀림 에러 표시 확인 */
@Composable
private fun DebugCodeErrorScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        CodeStep(
            mainTitle = "입력하신 이메일로\n인증 문자를 전송했습니다.",
            code = "12",
            codeLength = 4,
            secondsLeft = 180,
            errorMessage = "인증번호가 올바르지 않습니다."
        )
    }
}

/** 4) 비밀번호 에러 표시 확인 */
@Composable
private fun DebugPasswordErrorScreen() {
    var pw by remember { mutableStateOf("123") }
    var pwConfirm by remember { mutableStateOf("1234") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        PasswordStep(
            mainTitle = "비밀번호를 입력해주세요.",
            password = pw,
            passwordConfirm = pwConfirm,
            onPasswordChange = { pw = it },
            onPasswordConfirmChange = { pwConfirm = it },
            passwordError = "비밀번호는 8자 이상이어야 합니다.",
            passwordConfirmError = "비밀번호가 일치하지 않습니다."
        )
    }
}
