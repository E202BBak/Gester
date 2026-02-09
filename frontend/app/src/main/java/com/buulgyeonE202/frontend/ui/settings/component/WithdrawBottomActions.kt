package com.buulgyeonE202.frontend.ui.settings.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import com.buulgyeonE202.frontend.ui.theme.Primary500

@Composable
fun WithdrawBottomActions(
    enabled: Boolean,
    onStay: () -> Unit,
    onWithdraw: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            // 🟢 배경과 구분하고 싶다면 여기에 테마 배경색이나 surface를 넣을 수 있습니다.
            // .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 24.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 남을게요
        Text(
            text = "남을게요",
            style = MaterialTheme.typography.titleMedium,
            // 🟢 Primary500 보다는 테마의 primary를 사용하는 것이 다크모드 대응에 유리합니다.
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onStay),
            textAlign = TextAlign.Center
        )

        // 탈퇴하기
        Text(
            text = "탈퇴하기",
            style = MaterialTheme.typography.titleMedium,
            color = if (enabled)
            // 🟢 하드코딩된 빨간색 대신 테마의 error 색상을 권장합니다.
                MaterialTheme.colorScheme.error
            else
            // 🟢 비활성화 시에도 테마의 투명도 규칙을 따릅니다.
                MaterialTheme.colorScheme.error.copy(alpha = 0.38f),
            modifier = Modifier
                .weight(1f)
                .clickable(enabled = enabled, onClick = onWithdraw),
            textAlign = TextAlign.Center
        )
    }
}


/* ===========================
   🔍 PREVIEW
   =========================== */

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun WithdrawBottomActionsEnabledPreview() {
    FrontendTheme {
        WithdrawBottomActions(
            enabled = true,
            onStay = {},
            onWithdraw = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun WithdrawBottomActionsDisabledPreview() {
    FrontendTheme {
        WithdrawBottomActions(
            enabled = false,
            onStay = {},
            onWithdraw = {}
        )
    }
}
