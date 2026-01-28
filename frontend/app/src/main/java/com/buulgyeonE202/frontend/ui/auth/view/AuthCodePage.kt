package com.buulgyeonE202.frontend.ui.auth.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold // ✅ 추가
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.auth.model.*
import com.buulgyeonE202.frontend.ui.auth.flow.component.AuthTopBar
import com.buulgyeonE202.frontend.ui.auth.flow.component.CodeStep
import com.buulgyeonE202.frontend.ui.component.PrimaryButton
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import com.buulgyeonE202.frontend.ui.theme.LightGray

@Composable
fun AuthCodePage(
    flowType: AuthFlowType,
    code: String,
    onCodeChange: (String) -> Unit, // ✅ [중요] 입력값을 받아오는 함수 추가
    secondsLeft: Int,
    codeError: String? = null,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val texts = textsFor(flowType, AuthStep.CODE)

    // ✅ 1. Scaffold로 전체 감싸기
    Scaffold(
        containerColor = LightGray,
        topBar = {
            // ✅ 2. TopBar는 여기로 이동
            AuthTopBar(
                title = "",
                progressText = "2/3",
                onBack = onBack
            )
        }
    ) { innerPadding ->

        // ✅ 3. innerPadding 적용 (필수)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) // 상단바 영역만큼 띄워줌
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            CodeStep(
                mainTitle = texts.mainTitle,
                code = code,
                onCodeChange = onCodeChange, // ✅ 입력 연결
                codeLength = 4,
                secondsLeft = secondsLeft,
                errorMessage = codeError
            )

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = texts.buttonText,
                onClick = onNext
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun AuthCodePagePreview_Reset() {
    FrontendTheme {
        AuthCodePage(
            flowType = AuthFlowType.RESET_PASSWORD,
            code = "12",
            onCodeChange = {},
            secondsLeft = 180,
            codeError = "인증번호가 올바르지 않습니다.",
            onBack = {},
            onNext = {}
        )
    }
}