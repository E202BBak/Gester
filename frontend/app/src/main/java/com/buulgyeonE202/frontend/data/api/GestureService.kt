package com.buulgyeonE202.frontend.data.api

import com.buulgyeonE202.frontend.data.model.response.CommonResponse
import com.buulgyeonE202.frontend.data.model.response.preset.PresetResponse
import retrofit2.Response
import retrofit2.http.*

// ★ 추가된 Request DTO
data class MappingUpdateRequest(
    val actionId: Int,
    val gestureId: Int
)

// ★ 프리셋 생성 시 mappingId를 받기 위한 응답 모델
data class CreatePresetResponse(
    val mappingId: Int
)

interface GestureService {

    @GET("v1/presets")
    suspend fun getUserPresets(): Response<CommonResponse<List<PresetResponse>>>

    // 1. 프리셋 생성 시 제목만 보내고 mappingId를 받음
    @POST("v1/presets")
    suspend fun createPreset(
        @Body request: Map<String, String> // {"title": "새 이름"}
    ): Response<CommonResponse<CreatePresetResponse>>

    // 2. 제스처 매핑 등록/수정
    @PATCH("v1/presets/mappings/{mappingId}")
    suspend fun updateMapping(
        @Path("mappingId") mappingId: Int,
        @Body request: MappingUpdateRequest
    ): Response<CommonResponse<Unit>>

    @DELETE("v1/presets/{id}")
    suspend fun deletePreset(@Path("id") id: Long): Response<CommonResponse<Unit>>

    @PATCH("v1/presets/{id}/representative")
    suspend fun toggleRepresentative(@Path("id") id: String): Response<CommonResponse<Unit>>
}