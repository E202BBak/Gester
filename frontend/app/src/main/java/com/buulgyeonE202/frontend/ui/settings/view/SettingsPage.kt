package com.buulgyeonE202.frontend.ui.settings.view

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.settings.component.AccountInfoStep
import com.buulgyeonE202.frontend.ui.settings.component.ConnectionMenuItemStep

@Composable
fun SettingsPage(
    navController: NavController,
    email: String,
    onPasswordChangeClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    gimbalStatusText: String,
    pcStatusText: String,
    gimbalConnected: Boolean,
    pcConnected: Boolean,
    onGimbalClick: () -> Unit,
    onPcClick: () -> Unit,
    isOfflineMode: Boolean, // 오프라인 여부 파라미터
    modifier: Modifier = Modifier
) {
    // 스크롤 상태 기억
    val scrollState = rememberScrollState()

    val backgroundColor = if (isSystemInDarkTheme()) {
        MaterialTheme.colorScheme.background // 🟢 surface에서 background로 변경하세요!
    } else {
        MaterialTheme.colorScheme.background
    }

    ScrollableScreenTemplate(
        title = "Settings",
        onBackClick = null,
        bottomBar = {
            MainBottomBar(
                currentRoute = "setting",
                onNavigate = { route ->
                    if (route != "setting") {
                        navController.navigate(route) {
                            popUpTo("gesture_home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(backgroundColor) // 배경색 설정
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // 오프라인이 아닐 때만 계정 정보 표시
            if (!isOfflineMode) {
                // 1) 계정 정보 섹션
                AccountInfoStep(
                    email = email,
                    onPasswordChangeClick = onPasswordChangeClick,
                    onLogoutClick = onLogoutClick,
                    onWithdrawClick = onWithdrawClick
                )

                Spacer(modifier = Modifier.height(28.dp))
            }

            // 2) 네트워크 통신 연결 섹션 (오프라인이어도 짐벌/PC 연결은 로컬이라 필요함)
            Text(
                text = "네트워크 통신 연결",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
            )

            // 3) 네트워크 통신 연결 카드
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ConnectionMenuItemStep(
                        title = "짐벌 연결",
                        statusText = gimbalStatusText,
                        isConnected = gimbalConnected,
                        onClick = onGimbalClick
                    )

                    ConnectionMenuItemStep(
                        title = "PC 연결",
                        statusText = pcStatusText,
                        isConnected = pcConnected,
                        onClick = onPcClick
                    )
                }
            }

            // 하단 여백
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
