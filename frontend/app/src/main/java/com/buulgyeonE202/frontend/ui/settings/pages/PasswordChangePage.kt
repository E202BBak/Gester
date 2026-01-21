package com.buulgyeonE202.frontend.ui.settings.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.buulgyeonE202.frontend.ui.auth.flow.components.PrimaryButton
import com.buulgyeonE202.frontend.ui.settings.flow.components.ConfirmDialog
import com.buulgyeonE202.frontend.ui.settings.flow.components.PasswordChangeStep
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import com.buulgyeonE202.frontend.ui.theme.LightGray

@Composable
fun PasswordChangePage(
    onBack: () -> Unit = {},
    onSubmit: (current: String, next: String, nextConfirm: String) -> Unit = { _, _, _ -> }
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var newPasswordConfirm by remember { mutableStateOf("") }

    var showConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // ✅ 타이틀 (가운데 정렬)
            Spacer(modifier = Modifier.height(72.dp))
            Text(
                text = "비밀번호 변경",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            // ✅ 입력 3개
            PasswordChangeStep(
                currentPassword = currentPassword,
                newPassword = newPassword,
                newPasswordConfirm = newPasswordConfirm,
                onCurrentPasswordChange = { currentPassword = it },
                onNewPasswordChange = { newPassword = it },
                onNewPasswordConfirmChange = { newPasswordConfirm = it }
            )

            Spacer(modifier = Modifier.weight(1f))

            // ✅ 하단 버튼 (auth PrimaryButton 재사용)
            PrimaryButton(
                text = "비밀번호 변경",
                onClick = { showConfirm = true }
            )

            Spacer(modifier = Modifier.height(28.dp))
        }

        // ✅ ConfirmDialog + 딤 처리
        if (showConfirm) {
            // 딤 배경 (바깥 클릭하면 닫힘)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
                    .clickable { showConfirm = false }
            )

            // 다이얼로그 본체 (가운데)
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                ConfirmDialog(
                    title = "비밀번호 변경 확인",
                    message = "비밀번호를 변경하시겠습니까?",
                    onCancel = { showConfirm = false },
                    onConfirm = {
                        showConfirm = false
                        onSubmit(currentPassword, newPassword, newPasswordConfirm)
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun PasswordChangePagePreview() {
    FrontendTheme {
        PasswordChangePage()
    }
}
