package com.buulgyeonE202.frontend.ui.auth.flow.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import com.buulgyeonE202.frontend.ui.theme.LightGray
import com.buulgyeonE202.frontend.ui.theme.Primary500
import com.buulgyeonE202.frontend.ui.theme.White
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun EmailStep(
    mainTitle: String,
    email: String,
    onEmailChange: (String) -> Unit,
    errorMessage: String? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // ✅ 하드코딩된 LightGray 대신 시스템 배경색 적용
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = mainTitle,
            style = MaterialTheme.typography.headlineSmall,
            // ✅ onBackground 토큰을 사용하여 배경색에 맞는 글자색 자동 적용
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            textAlign = TextAlign.Start
        )

        Spacer(modifier = Modifier.height(83.dp))

        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            // ✅ 이메일 입력에 최적화된 키보드 타입으로 변경
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            placeholder = {
                Text(
                    text = "example@example.com",
                    style = MaterialTheme.typography.bodyMedium,
                    // ✅ 보조 텍스트 컬러 토큰 사용
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            isError = errorMessage != null,
            colors = OutlinedTextFieldDefaults.colors(
                // ✅ 테마 시스템의 포인트 컬러 사용
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                // ✅ 테마 시스템의 surfaceVariant/surface를 활용하여 배경과 구분
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                // ✅ 에러 상태의 테마 컬러 적용
                errorBorderColor = MaterialTheme.colorScheme.error,
                errorContainerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                // ✅ 테마의 error 컬러 토큰 사용
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                textAlign = TextAlign.Start
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EmailStepPreview() {
    FrontendTheme {
        EmailStep(
            mainTitle = "만나서 반가워요.\n이메일을 입력해주세요!",
            email = "example@example.com",
            onEmailChange = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EmailStepPreview_Error() {
    FrontendTheme {
        EmailStep(
            mainTitle = "만나서 반가워요.\n이메일을 입력해주세요!",
            email = "abc",
            onEmailChange = {},
            errorMessage = "이메일 형식이 올바르지 않습니다."
        )
    }
}
