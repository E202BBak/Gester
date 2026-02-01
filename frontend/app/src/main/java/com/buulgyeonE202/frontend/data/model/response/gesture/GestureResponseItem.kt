package com.buulgyeonE202.frontend.data.model.response.gesture

data class GestureResponseItem(
    val gestureId: Int,
    val name: String,
    val description: String,
    val isUsed: Boolean = false,
    val actionId: Int? = null,
    val actionName: String? = null
)