package com.buulgyeonE202.frontend.ui.gesture.model

data class GestureDetailItem(
    val id: Int,          // 매핑 ID (mappingId)
    val actionId: Int,    // 기능 ID (화면 이동할 때 필요)
    val category: String,
    val actionName: String,
    val description: String,
    val gestureName: String,
    val iconRes: Int
)