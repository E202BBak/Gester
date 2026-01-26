package com.buulgyeonE202.frontend.ui.auth.model

// 이 화면이 회원가입인지, 비밀번호 재설정인지 구분하기 위한 타입이야.
enum class AuthFlowType {
    SIGN_UP,         // 회원가입 플로우
    RESET_PASSWORD   // 비밀번호 찾기(재설정) 플로우
}
