package com.buulgyeonE202.frontend.ui.settings.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.settings.component.AccountInfoStep
import com.buulgyeonE202.frontend.ui.settings.component.ConnectionMenuItemStep
import com.buulgyeonE202.frontend.ui.settings.component.SettingsTitleStep
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import com.buulgyeonE202.frontend.ui.theme.LightGray
import com.buulgyeonE202.frontend.ui.theme.White

/**
 * SettingsPage
 * - 설정 타이틀
 * - 계정 정보 카드
 * - 네트워크 통신 연결 카드 (짐벌 / PC 상태 표시)
 *
 * ※ 실제 통신/블루투스 로직 없음 (UI 전용)
 */
@Composable
fun SettingsPage(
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
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(horizontal = 20.dp)
    ) {
        // 1) 설정 타이틀
        SettingsTitleStep(title = "설정")

        // 2) 계정 정보 섹션
        AccountInfoStep(
            email = email,
            onPasswordChangeClick = onPasswordChangeClick,
            onLogoutClick = onLogoutClick,
            onWithdrawClick = onWithdrawClick
        )

        Spacer(modifier = Modifier.height(28.dp))

        // 3) 네트워크 통신 연결 섹션 타이틀
        Text(
            text = "네트워크 통신 연결",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
        )

        // 4) 네트워크 통신 연결 카드
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = White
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

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun SettingsPagePreview() {
    FrontendTheme {
        SettingsPage(
            email = "test@example.com",
            onPasswordChangeClick = {},
            onLogoutClick = {},
            onWithdrawClick = {},
            gimbalStatusText = "연결됨",
            pcStatusText = "미연결",
            gimbalConnected = true,
            pcConnected = false,
            onGimbalClick = {},
            onPcClick = {}
        )
    }
}
