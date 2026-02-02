package com.buulgyeonE202.frontend.data.model.response.mapping

import com.google.gson.annotations.SerializedName

data class MappingDetailItem(
    @SerializedName("mappingId")
    val id: Int,
    val actionId: Int,
    val actionName: String,
    @SerializedName("actionDescription")
    val actionDescription: String,
    val category: String?,
    val gestureId: Int,
    val gestureName: String
)