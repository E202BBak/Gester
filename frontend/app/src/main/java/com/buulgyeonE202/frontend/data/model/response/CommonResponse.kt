package com.buulgyeonE202.frontend.data.model.response

// 명세서 기준 응답 래퍼
data class CommonResponse<T>(
    val isSuccess: Boolean,
    val code: String,
    val message: String,
    val data: T?
)