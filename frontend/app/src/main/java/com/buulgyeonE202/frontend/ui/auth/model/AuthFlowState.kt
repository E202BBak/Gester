package com.buulgyeonE202.frontend.ui.auth.model

// 화면이 지금 어느 단계인지 표시하는 값
enum class AuthStep { EMAIL, CODE, PASSWORD }

// UI만 그릴 거라서, 화면에서 필요한 값만 들고 있는 상태
data class AuthFlowUiState(
    val step: AuthStep = AuthStep.EMAIL, // 현재 단계
    val email: String = "",              // 이메일 입력값

    // ✅ 여기에 emailError가 있어야 뷰모델에서 에러가 안 납니다!
    val emailError: String? = null,

    val code: String = "",               // 인증번호 입력값
    val codeLength: Int = 4,             // 인증번호 칸 개수
    val secondsLeft: Int = 180,          // 타이머
    val codeError: String? = null,       // 인증번호 에러 메시지

    // 서버에서 받은 인증 토큰을 임시 저장할 변수
    val verificationToken: String? = null,

    val password: String = "",           // 비밀번호 입력값
    val passwordConfirm: String = "",    // 비밀번호 확인 입력값
    val passwordError: String? = null,   // 비밀번호 에러 메시지
    val passwordConfirmError: String? = null,

    val navigateToHome: Boolean = false
)

// 프리뷰/테스트용 더미 state 모음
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