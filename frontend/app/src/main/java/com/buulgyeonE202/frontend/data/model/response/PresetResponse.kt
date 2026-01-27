package com.buulgyeonE202.frontend.data.model.response

import com.google.gson.annotations.SerializedName


data class PresetResponse(
    // 🔥 [수정] 서버의 "presetId"를 id 필드에 매핑
    @SerializedName("presetId") val id: Long,
    // 🔥 [수정] 서버의 "title"을 title 필드에 매핑
    @SerializedName("title") val title: String?,
    @SerializedName("gestureId") val gestureId: String?,
    @SerializedName("actionTitle") val actionTitle: String?,
    @SerializedName("actionDescription") val actionDescription: String?,
    @SerializedName("isRepresentative") val isRepresentative: Boolean
)