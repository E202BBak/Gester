package com.buulgyeonE202.frontend.ui.auth.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
    secondsLeft: Int,

    // ✅ 추가: 에러 파라미터
    codeError: String? = null,

    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val texts = textsFor(flowType, AuthStep.CODE)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(horizontal = 20.dp)
    ) {
        AuthTopBar(
            title = "",
            progressText = "2/3",
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(24.dp))

        CodeStep(
            mainTitle = texts.mainTitle,
            code = code,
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

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun AuthCodePagePreview_Reset() {
    FrontendTheme {
        AuthCodePage(
            flowType = AuthFlowType.RESET_PASSWORD,
            code = "12",
            secondsLeft = 180,
            codeError = "인증번호가 올바르지 않습니다.",
            onBack = {},
            onNext = {}
        )
    }
}
