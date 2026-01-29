package com.buulgyeonE202.frontend.ui.auth.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.component.CenteredConfirmPopup
import com.buulgyeonE202.frontend.ui.component.PrimaryButton
import com.buulgyeonE202.frontend.ui.theme.LightGray

@Composable
fun PasswordResetPage(
    onBack: () -> Unit = {},
    onSubmit: (newPw: String, confirmPw: String) -> Unit
) {
    // 상태 관리
    var newPassword by remember { mutableStateOf("") }
    var newPasswordConfirm by remember { mutableStateOf("") }
    var showConfirm by remember { mutableStateOf(false) }

    // PasswordChangePage와 동일한 UI 규격 (높이, 너비 등)
    val componentModifier = Modifier
        .fillMaxWidth()
        .height(50.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray) // 동일한 배경색 적용
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // 1. 상단 타이틀 영역 (PasswordChangePage와 동일한 여백)
            Spacer(modifier = Modifier.height(72.dp))

            Text(
                text = "비밀번호 재설정",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            // 2. 입력 필드 영역 (현재 비밀번호 제외)

            // 새 비밀번호
            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                placeholder = { Text("새 비밀번호", color = Color.Gray) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = componentModifier,
                shape = RoundedCornerShape(30.dp), // 둥근 모서리 스타일 유지
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 새 비밀번호 확인
            OutlinedTextField(
                value = newPasswordConfirm,
                onValueChange = { newPasswordConfirm = it },
                placeholder = { Text("새 비밀번호 확인", color = Color.Gray) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = componentModifier,
                shape = RoundedCornerShape(30.dp), // 둥근 모서리 스타일 유지
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.weight(1f))

            // 3. 하단 버튼
            PrimaryButton(
                text = "변경하기",
                enabled = newPassword.isNotEmpty() && newPasswordConfirm.isNotEmpty(),
                onClick = { showConfirm = true }
            )

            Spacer(modifier = Modifier.height(28.dp))
        }

        // 4. 확인 팝업 (PasswordChangePage와 동일한 컴포넌트 사용)
        CenteredConfirmPopup(
            expanded = showConfirm,
            onDismissRequest = { showConfirm = false },
            title = "비밀번호 재설정",
            message = "비밀번호를 재설정하시겠습니까?",
            confirmText = "변경",
            onConfirm = {
                showConfirm = false
                onSubmit(newPassword, newPasswordConfirm)
            },
            onCancel = { showConfirm = false }
        )
    }
}