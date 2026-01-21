package com.buulgyeonE202.frontend.ui.settings.flow.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme

/**
 * ✅ SettingsMenuItemStep (시안 버전)
 * - 카드 안에 들어가는 메뉴 텍스트 Row
 * - ✅ padding은 부모(AccountInfoStep)에서 관리
 * - 아이콘/Divider 없음
 */
@Composable
fun SettingsMenuItemStep(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SettingsMenuItemStepPreview() {
    FrontendTheme {
        Column(modifier = Modifier.padding(20.dp)) {
            SettingsMenuItemStep(text = "비밀번호 변경", onClick = {})
            SettingsMenuItemStep(text = "회원탈퇴", onClick = {})
        }
    }
}
