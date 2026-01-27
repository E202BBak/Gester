package com.buulgyeonE202.frontend.data.model.response

// 토큰 데이터
data class LoginResponse(
    val grantType: String,
    val accessToken: String,
    val refreshToken: String,
    val role: List<String>
)