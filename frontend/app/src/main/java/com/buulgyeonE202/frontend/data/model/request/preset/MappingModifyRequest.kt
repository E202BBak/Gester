package com.buulgyeonE202.frontend.data.model.request

data class MappingModifyRequest(
    val itemId: Int,      // 수정할 매핑 항목의 PK
    val mappingId: Int,
    val gestureId: Int,
    val actionId: Int
)