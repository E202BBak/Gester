package com.buulgyeonE202.frontend.ui.settings.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme

/**
 * ✅ SettingsMenuItemStep (통합 Row 컴포넌트)
 * - title만 있으면: 일반 메뉴 Row
 * - description이 있으면: 이메일처럼 2줄 정보 Row
 * - 바깥 Row: 터치 영역
 * - 안쪽 Row: 콘텐츠 컨테이너 (padding / 정렬선 관리)
 */
@Composable
fun SettingsMenuItemStep(
    title: String,
    description: String? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 22.dp
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(if (description == null) 56.dp else 72.dp)
            .let {
                // 🟢 클릭 시 리플 효과가 테마에 맞게 적용되도록 기본 clickable 사용
                if (onClick != null) it.clickable(onClick = onClick) else it
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (description == null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    // 🟢 onSurface가 카드 위 텍스트에 더 적합한 표준입니다.
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        // 🟢 수정: 하드코딩된 alpha 대신 onSurfaceVariant 사용
                        // 다크 모드에서 시스템이 권장하는 보조 텍스트 색상입니다.
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SettingsMenuItemStepPreview() {
    FrontendTheme {
        Column {
            SettingsMenuItemStep(
                title = "이메일",
                description = "abcd@naver.com"
            )
            SettingsMenuItemStep(title = "비밀번호 변경", onClick = {})
            SettingsMenuItemStep(title = "로그아웃", onClick = {})
            SettingsMenuItemStep(title = "회원탈퇴", onClick = {})

        }
    }
}
