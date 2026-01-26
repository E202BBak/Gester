package com.buulgyeonE202.frontend.ui.auth.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.auth.model.*
import com.buulgyeonE202.frontend.ui.auth.flow.component.AuthTopBar
import com.buulgyeonE202.frontend.ui.auth.flow.component.PasswordStep
import com.buulgyeonE202.frontend.ui.component.PrimaryButton
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import com.buulgyeonE202.frontend.ui.theme.LightGray

@Composable
fun AuthPasswordPage(
    flowType: AuthFlowType,
    password: String,
    passwordConfirm: String,
    onPasswordChange: (String) -> Unit,
    onPasswordConfirmChange: (String) -> Unit,

    // ✅ 추가: 에러 파라미터
    passwordError: String? = null,
    passwordConfirmError: String? = null,

    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val texts = textsFor(flowType, AuthStep.PASSWORD)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(horizontal = 20.dp)
    ) {
        AuthTopBar(
            title = "",
            progressText = "3/3",
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(24.dp))

        PasswordStep(
            mainTitle = texts.mainTitle,
            password = password,
            passwordConfirm = passwordConfirm,
            onPasswordChange = onPasswordChange,
            onPasswordConfirmChange = onPasswordConfirmChange,
            passwordError = passwordError,
            passwordConfirmError = passwordConfirmError
        )

        Spacer(modifier = Modifier.weight(1f))

        PrimaryButton(
            text = texts.buttonText,
            onClick = onDone
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp")
@Composable
private fun AuthPasswordPagePreview_SignUp() {
    FrontendTheme {
        AuthPasswordPage(
            flowType = AuthFlowType.SIGN_UP,
            password = "",
            passwordConfirm = "",
            onPasswordChange = {},
            onPasswordConfirmChange = {},
            passwordError = "비밀번호는 8자 이상이어야 합니다.",
            passwordConfirmError = "비밀번호가 일치하지 않습니다.",
            onBack = {},
            onDone = {}
        )
    }
}
