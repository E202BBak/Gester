package com.buulgyeonE202.frontend.ui.auth.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buulgyeonE202.frontend.ui.auth.model.*
import com.buulgyeonE202.frontend.ui.auth.flow.component.AuthTopBar
import com.buulgyeonE202.frontend.ui.auth.flow.component.EmailStep
import com.buulgyeonE202.frontend.ui.component.PrimaryButton
import com.buulgyeonE202.frontend.ui.theme.FrontendTheme
import com.buulgyeonE202.frontend.ui.theme.LightGray

@Composable
fun AuthEmailPage(
    flowType: AuthFlowType,
    email: String,
    onEmailChange: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val texts = textsFor(flowType, AuthStep.EMAIL)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
            .padding(horizontal = 20.dp)
    ) {
        AuthTopBar(
            title = "",
            progressText = "1/3",
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(24.dp))

        EmailStep(
            mainTitle = texts.mainTitle,   // ✅ 2번 방식: Step이 타이틀 그림
            email = email,
            onEmailChange = onEmailChange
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
private fun AuthEmailPagePreview_SignUp() {
    FrontendTheme {
        AuthEmailPage(
            flowType = AuthFlowType.SIGN_UP,
            email = "",
            onEmailChange = {},
            onBack = {},
            onNext = {}
        )
    }
}
