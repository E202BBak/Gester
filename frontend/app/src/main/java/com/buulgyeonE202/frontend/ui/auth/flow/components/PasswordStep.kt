package com.buulgyeonE202.frontend.ui.auth.flow.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import com.buulgyeonE202.frontend.ui.theme.LightGray
import com.buulgyeonE202.frontend.ui.theme.Primary500
import com.buulgyeonE202.frontend.ui.theme.White

@Composable
fun PasswordStep(
    mainTitle: String,                 // ✅ 시안의 큰 제목(“비밀번호를 입력해주세요.”)
    password: String,
    passwordConfirm: String,
    onPasswordChange: (String) -> Unit,
    onPasswordConfirmChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(LightGray)
            .padding(horizontal = 20.dp) // ✅ 시안처럼 좌우 여백
    ) {
        // ✅ 시안의 큰 제목
        Text(
            text = mainTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(83.dp)) // ✅ 시안처럼 넉넉한 간격

        // ✅ 라벨 + 입력창(비밀번호)
        LabelText("비밀번호")
        Spacer(modifier = Modifier.height(10.dp))
        RoundInput(
            value = password,
            onValueChange = onPasswordChange,
            isPassword = true
        )

        Spacer(modifier = Modifier.height(26.dp)) // ✅ 시안처럼 입력창 사이 간격

        // ✅ 라벨 + 입력창(비밀번호 확인)
        LabelText("비밀번호 확인")
        Spacer(modifier = Modifier.height(10.dp))
        RoundInput(
            value = passwordConfirm,
            onValueChange = onPasswordConfirmChange,
            isPassword = true
        )
    }
}

@Composable
private fun LabelText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
        modifier = Modifier.padding(start = 6.dp) // ✅ 라벨이 살짝 안쪽
    )
}

@Composable
private fun RoundInput(
    value: String,
    onValueChange: (String) -> Unit,
    isPassword: Boolean
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),                 // ✅ 시안처럼 통통한 높이
        singleLine = true,
        shape = RoundedCornerShape(28.dp), // ✅ 시안처럼 큰 라운드
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = White,
            unfocusedContainerColor = White,
            disabledContainerColor = White,

            // ✅ 시안에서는 테두리 거의 안 보임(포커스만 살짝)
            unfocusedBorderColor = White,
            disabledBorderColor = White,
            focusedBorderColor = Primary500,

            cursorColor = Primary500
        )
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 520)
@Composable
fun PasswordStepPreview() {
    FrontendTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LightGray)

        ) {
            PasswordStep(
                mainTitle = "비밀번호를 입력해주세요.",
                password = "",
                passwordConfirm = "",
                onPasswordChange = {},
                onPasswordConfirmChange = {}
            )
        }
    }
}
