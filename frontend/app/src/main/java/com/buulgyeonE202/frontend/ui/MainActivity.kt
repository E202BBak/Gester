package com.buulgyeonE202.frontend.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.buulgyeonE202.frontend.ui.auth.flow.AuthFlowScreen
import com.buulgyeonE202.frontend.ui.auth.flow.AuthFlowType
import com.buulgyeonE202.frontend.ui.auth.flow.AuthFlowUiState
import com.buulgyeonE202.frontend.ui.auth.flow.AuthStep
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            FrontendTheme {
                AuthFlowScreen(
                    flowType = AuthFlowType.SIGN_UP,   // 회원가입 플로우(원하면 RESET_PASSWORD로 바꿔도 됨)
                    state = AuthFlowUiState(
                        step = AuthStep.CODE,          // ✅ 인증번호 화면부터
                        code = "12",                   // ✅ 칸에 숫자 미리 보이게 (원하면 ""로)
                        secondsLeft = 180              // ✅ 3:00
                    ),
                    onBack = {},
                    onEmailChange = {},
                    onPasswordChange = {},
                    onPasswordConfirmChange = {},
                    onPrimaryClick = {}
                )
            }
        }
    }
}
