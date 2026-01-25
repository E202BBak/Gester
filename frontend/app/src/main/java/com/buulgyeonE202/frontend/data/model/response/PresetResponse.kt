package com.buulgyeonE202.frontend.data.model.response

import com.google.gson.annotations.SerializedName

data class PresetResponse(
    val id: Long, // 서버 DB의 고유 ID
    val name: String,
    val gestureId: String?, // 아이콘 식별자 (null 가능성 대비)
    val actionTitle: String?,
    val actionDescription: String?,

    // JSON에서 "representative" 또는 "isRepresentative"로 올 수 있으므로 매핑
    @SerializedName("isRepresentative")
    val isRepresentative: Boolean
)