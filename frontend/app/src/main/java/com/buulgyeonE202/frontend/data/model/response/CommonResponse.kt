package com.buulgyeonE202.frontend.data.model.response

import com.google.gson.annotations.SerializedName

// <T> : 여기에 LoginResponse가 들어올 수도 있고, List<GestureActionItem>이 들어올 수도 있음!
data class CommonResponse<T>(
    val isSuccess: Boolean,
    val code: String,
    val message: String,

    // 데이터가 없을 수도 있으니 nullable (?)
    val result: T?
)