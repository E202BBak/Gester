package com.buulgyeonE202.frontend.data.model.response.mapping

import com.google.gson.annotations.SerializedName

// 백엔드에서 내려주는 매핑 정보 (JSON)
data class AppliedMappingItem(
    @SerializedName("gestureName")
    val gestureName: String, // 예: "Closed_Fist" (AI가 인식할 Key)

    @SerializedName("actionCode")
    val actionCode: String   // 예: "KEY_MUTE", "KEY_ENTER" (실행할 명령)
)