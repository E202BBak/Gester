package com.buulgyeonE202.frontend.ui.settings.flow.components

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
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import com.buulgyeonE202.frontend.ui.theme.LightGray
import com.buulgyeonE202.frontend.ui.theme.White

private val CardHorizontalPadding = 22.dp

/**
 * ✅ AccountInfoStep (설정 화면 - 계정 정보 카드)
 * - 이메일 / 비밀번호 변경 / 로그아웃 / 회원탈퇴 메뉴 구성
 * - 카드 내부 모든 텍스트 시작선(세로 라인) 동일하게 맞춤
 * - 하단 여백으로 아래 모서리 둥글게 유지
 */
@Composable
fun AccountInfoStep(
    email: String,
    onPasswordChangeClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {

        // 카드 밖 타이틀
        Text(
            text = "계정 정보",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
        )

        // 카드
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = White
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {

                // 이메일 영역
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = CardHorizontalPadding,
                            end = CardHorizontalPadding,
                            top = 18.dp,
                            bottom = 12.dp
                        )
                ) {
                    Text(
                        text = "이메일",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f)
                    )
                }

                // 비밀번호 변경
                SettingsMenuItemStep(
                    text = "비밀번호 변경",
                    onClick = onPasswordChangeClick,
                    modifier = Modifier.padding(
                        start = CardHorizontalPadding,
                        end = CardHorizontalPadding
                    )
                )

                // 로그아웃
                SettingsMenuItemStep(
                    text = "로그아웃",
                    onClick = onLogoutClick,
                    modifier = Modifier.padding(
                        start = CardHorizontalPadding,
                        end = CardHorizontalPadding
                    )
                )

                // 회원탈퇴
                SettingsMenuItemStep(
                    text = "회원탈퇴",
                    onClick = onWithdrawClick,
                    modifier = Modifier.padding(
                        start = CardHorizontalPadding,
                        end = CardHorizontalPadding
                    )
                )

                // 하단 여백 (둥근 모서리 유지)
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 520)
@Composable
private fun AccountInfoStepPreview() {
    FrontendTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LightGray)
                .padding(20.dp)
        ) {
            AccountInfoStep(
                email = "abcd@naver.com",
                onPasswordChangeClick = {},
                onLogoutClick = {},
                onWithdrawClick = {}
            )
        }
    }
}
