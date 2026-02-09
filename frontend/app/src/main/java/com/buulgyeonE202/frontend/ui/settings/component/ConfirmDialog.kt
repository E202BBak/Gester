package com.buulgyeonE202.frontend.ui.settings.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import com.buulgyeonE202.frontend.ui.theme.Primary500
import com.buulgyeonE202.frontend.ui.theme.White

/**
 * ✅ ConfirmDialog (비밀번호 변경 확인 팝업)
 * - 시안: 상단 보라색 헤더 + 본문 + 하단 2버튼
 * - ✅ 취소 버튼: 연보라 배경 + 흰 글씨
 * - ✅ 확인 버튼: 진보라 배경 + 흰 글씨
 */
@Composable
fun ConfirmDialog(
    title: String = "비밀번호 변경 확인",
    message: String = "비밀번호를 변경하시겠습니까?",
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(300.dp)
            .wrapContentHeight(),
        shape = RoundedCornerShape(16.dp),
        // 🟢 수정 1: 고정된 White 대신 테마의 surface 사용
        color = MaterialTheme.colorScheme.surface,

        shadowElevation = 8.dp // 팝업 느낌을 위해 그림자 유지
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // ✅ 헤더 (보라색 배경은 브랜드 컬러이므로 유지해도 좋으나 텍스트 가독성 체크)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(Primary500),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = androidx.compose.ui.graphics.Color.White, // 헤더 위는 흰색 유지
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            // ✅ 본문
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                // 🟢 수정 3: onBackground -> onSurface (Surface 위에 있으므로)
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)
            )

            // ✅ 하단 버튼
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                // 취소 (연보라)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        // 🟢 수정 4: 다크 모드에서는 Primary100 대신 surfaceVariant 계열이 더 눈이 편할 수 있음
                        // 여기서는 기존 스타일을 유지하되 가독성만 챙깁니다.
                        .background(Primary500.copy(alpha = 0.35f))
                        .clickable(onClick = onCancel),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "취소",
                        style = MaterialTheme.typography.bodyMedium,
                        // 🟢 수정 5: 연보라 배경 위에서도 잘 보이도록 텍스트 색상 조정
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // 확인 (진보라)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Primary500)
                        .clickable(onClick = onConfirm),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "확인",
                        style = MaterialTheme.typography.bodyMedium,
                        color = androidx.compose.ui.graphics.Color.White // 진보라 위엔 흰색 유지
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 360)
@Composable
private fun ConfirmDialogPreview() {
    FrontendTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            ConfirmDialog(
                onCancel = {},
                onConfirm = {}
            )
        }
    }
}
