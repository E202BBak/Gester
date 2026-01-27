package com.buulgyeonE202.frontend.ui.auth.model

// 화면이 지금 어느 단계인지 표시하는 값이야.
enum class AuthStep { EMAIL, CODE, PASSWORD }

// UI만 그릴 거라서, 화면에서 필요한 값만 들고 있는 상태야.
data class AuthFlowUiState(
    val step: AuthStep = AuthStep.EMAIL, // 현재 단계(처음은 이메일)
    val email: String = "",              // 이메일 입력값
    val code: String = "",               // 인증번호 입력값
    val codeLength: Int = 4,             // ✅ 인증번호 칸 개수(기본 4칸)
    val password: String = "",           // 비밀번호 입력값
    val passwordConfirm: String = "",    // 비밀번호 확인 입력값
    val secondsLeft: Int = 180,          // 타이머(초) - 뷰에 표시용

    // ✅ 추가: 에러 파라미터 (없으면 null)
    val codeError: String? = null,
    val passwordError: String? = null,
    val passwordConfirmError: String? = null
)

// ✅ 프리뷰/테스트용 더미 state 모음
object AuthFlowPreviewState {
    val Email = AuthFlowUiState(
        step = AuthStep.EMAIL,
        email = "example@example.com"
    )

    val Code = AuthFlowUiState(
        step = AuthStep.CODE,
        email = "example@example.com",
        code = "12",
        secondsLeft = 180,
        codeError = null
    )

    val Password = AuthFlowUiState(
        step = AuthStep.PASSWORD,
        password = "",
        passwordConfirm = "",
        passwordError = null,
        passwordConfirmError = null
    )
}
