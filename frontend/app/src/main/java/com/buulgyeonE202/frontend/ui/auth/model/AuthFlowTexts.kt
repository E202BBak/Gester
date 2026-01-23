package com.buulgyeonE202.frontend.ui.auth.model

// 화면에서 보여줄 문구들을 한 덩어리로 관리하는 클래스야.
data class AuthFlowTexts(
    val mainTitle: String,       // 큰 굵은 제목(예: "만나서 반가워요...")
    val buttonText: String       // 버튼 텍스트(다음/완료)
)

// (flowType + step)에 따라 문구가 달라지니까 함수로 뽑아둬.
fun textsFor(flowType: AuthFlowType, step: AuthStep): AuthFlowTexts {
    return when (flowType) { // 회원가입 / 비번재설정 큰 분기
        AuthFlowType.SIGN_UP -> when (step) { // 회원가입 단계별 문구
            AuthStep.EMAIL -> AuthFlowTexts(
                mainTitle = "만나서 반가워요.\n이메일을 입력해주세요!",
                buttonText = "다음"
            )
            AuthStep.CODE -> AuthFlowTexts(
                mainTitle = "안전한 사용을 위해\n이메일 인증을 해주세요.",
                buttonText = "다음"
            )
            AuthStep.PASSWORD -> AuthFlowTexts(
                mainTitle = "안전한 사용을 위해\n비밀번호를 입력해주세요.",
                buttonText = "완료"
            )
        }

        AuthFlowType.RESET_PASSWORD -> when (step) { // 비번재설정 단계별 문구
            AuthStep.EMAIL -> AuthFlowTexts(
                mainTitle = "비밀번호를 찾으실\n이메일을 입력해주세요.",
                buttonText = "다음"
            )
            AuthStep.CODE -> AuthFlowTexts(
                mainTitle = "입력하신 이메일로\n인증 문자를 전송했습니다.",
                buttonText = "다음"
            )
            AuthStep.PASSWORD -> AuthFlowTexts(
                mainTitle = " 새 비밀번호를 입력해주세요.",
                buttonText = "완료"
            )
        }
    }
}
