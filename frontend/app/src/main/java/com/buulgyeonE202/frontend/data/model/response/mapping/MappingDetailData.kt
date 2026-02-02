package com.buulgyeonE202.frontend.data.model.response.mapping

import com.google.gson.annotations.SerializedName

data class MappingDetailData(
    @SerializedName("presetId") // 서버에서 presetId로 내려옴
    val mappingId: Int,
    val title: String,
    val category: String?,
    @SerializedName("items")
    val mappingItems: List<MappingDetailItem>
)