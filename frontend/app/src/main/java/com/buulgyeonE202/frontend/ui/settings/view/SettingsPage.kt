package com.buulgyeonE202.frontend.ui.settings.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.buulgyeonE202.frontend.ui.component.MainBottomBar
import com.buulgyeonE202.frontend.ui.component.ScrollableScreenTemplate
import com.buulgyeonE202.frontend.ui.settings.component.AccountInfoStep
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import com.buulgyeonE202.frontend.ui.theme.LightGray

@Composable
fun SettingsPage(
    navController: NavController, // 🔥 NavController 추가
    email: String = "abcd@naver.com",
    onPasswordChangeClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onWithdrawClick: () -> Unit = {}
) {
    // 1. 템플릿 적용 (상단 타이틀 "설정" + 하단 바)
    ScrollableScreenTemplate(
        title = "설정",
        bottomBar = {
            // 🔥 2. 하단 탭 이동 로직 연결
            MainBottomBar(
                currentRoute = "setting", // 현재 탭을 setting으로 표시
                onNavigate = { route ->
                    if (route != "setting") {
                        navController.navigate(route) {
                            // 홈으로 돌아갈 때 스택 쌓임 방지
                            popUpTo("gesture_home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    ) { paddingValues ->

        // 3. 컨텐츠 영역
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(LightGray)
                .padding(horizontal = 20.dp)
        ) {
            // SettingsTitleStep(title = "설정") -> 템플릿의 title로 대체되어 제거

            // 계정 정보 컴포넌트
            AccountInfoStep(
                email = email,
                onPasswordChangeClick = onPasswordChangeClick,
                onLogoutClick = onLogoutClick,
                onWithdrawClick = onWithdrawClick
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 700)
@Composable
private fun SettingsPagePreview() {
    FrontendTheme {
        SettingsPage(navController = rememberNavController())
    }
}