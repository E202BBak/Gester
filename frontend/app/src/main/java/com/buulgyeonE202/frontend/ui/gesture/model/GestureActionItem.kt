package com.buulgyeonE202.frontend.ui.gesture.model

data class GestureActionItem(
    val id: Int,
    val title: String,       // 예: 다음 페이지
    val description: String, // 예: PPT 슬라이드 쇼의 페이지를 다음으로 넘깁니다.
    val category: String     // 예: PPT, OBS
)