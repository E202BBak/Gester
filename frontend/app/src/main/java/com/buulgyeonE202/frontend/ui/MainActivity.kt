package com.buulgyeonE202.frontend.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.buulgyeonE202.frontend.ui.settings.flow.components.ConfirmDialog
import com.buulgyeonE202.frontend.ui.settings.pages.SettingsPage
import com.buulgyeonE202.frontend.ui.settings.pages.WithdrawPage
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private object Routes {
        const val SETTINGS = "settings"
        const val WITHDRAW = "withdraw"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            FrontendTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = Routes.SETTINGS
                ) {
                    composable(Routes.SETTINGS) {
                        SettingsPage(
                            email = "abcd@naver.com",
                            onPasswordChangeClick = {
                                // TODO: 비밀번호 변경 화면 연결 원하면 여기서 navigate 추가
                            },
                            onWithdrawClick = {
                                navController.navigate(Routes.WITHDRAW)
                            }
                        )
                    }

                    composable(Routes.WITHDRAW) {
                        // ✅ WithdrawPage 위에 ConfirmDialog를 띄우기 위한 상태
                        var showConfirm by remember { mutableStateOf(false) }

                        Box(modifier = Modifier.fillMaxSize()) {
                            WithdrawPage(
                                userName = "OOO",
                                onStay = { navController.popBackStack() },
                                onWithdraw = {
                                    // ✅ "탈퇴하기" 눌렀을 때 (체크되어 활성화된 경우에만 WithdrawPage에서 호출됨)
                                    showConfirm = true
                                }
                            )

                            // ✅ ConfirmDialog + 딤 처리
                            if (showConfirm) {
                                // 딤 배경 (바깥 누르면 닫힘)
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.25f))
                                        .clickable { showConfirm = false }
                                )

                                // 팝업 본체
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ConfirmDialog(
                                        title = "회원탈퇴 확인",
                                        message = "정말 탈퇴하시겠습니까?",
                                        onCancel = { showConfirm = false },
                                        onConfirm = {
                                            showConfirm = false
                                            // TODO: 여기서 실제 탈퇴 API 호출 or 다음 화면 이동
                                            // 예) navController.popBackStack(Routes.SETTINGS, inclusive = false)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
