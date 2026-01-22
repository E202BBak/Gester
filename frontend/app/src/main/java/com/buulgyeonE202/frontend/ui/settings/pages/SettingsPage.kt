package com.buulgyeonE202.frontend.ui.settings.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.settings.flow.components.AccountInfoStep
import com.buulgyeonE202.frontend.ui.settings.flow.components.SettingsTitleStep
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import com.buulgyeonE202.frontend.ui.theme.LightGray

@Composable
fun SettingsPage(
    email: String = "abcd@naver.com",
    onPasswordChangeClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},          // ✅ 추가
    onWithdrawClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(horizontal = 20.dp)
    ) {
        SettingsTitleStep(title = "설정")

        AccountInfoStep(
            email = email,
            onPasswordChangeClick = onPasswordChangeClick,
            onLogoutClick = onLogoutClick,   // ✅ 전달
            onWithdrawClick = onWithdrawClick
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 700)
@Composable
private fun SettingsPagePreview() {
    FrontendTheme {
        SettingsPage()
    }
}
