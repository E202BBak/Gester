package com.buulgyeonE202.frontend.data.api

import com.buulgyeonE202.frontend.data.model.request.preset.AddPresetItemRequest
import com.buulgyeonE202.frontend.data.model.request.preset.CreatePresetRequest
import com.buulgyeonE202.frontend.data.model.response.CommonResponse
import com.buulgyeonE202.frontend.data.model.response.action.ActionItem
import com.buulgyeonE202.frontend.data.model.response.action.GestureResponseItem
import com.buulgyeonE202.frontend.data.model.response.mapping.MappingDetailData
import com.buulgyeonE202.frontend.data.model.response.preset.CreatePresetResponse
import com.buulgyeonE202.frontend.data.model.response.preset.PresetItem
import com.buulgyeonE202.frontend.data.model.response.preset.PresetResponse
import retrofit2.Response
import retrofit2.http.*

// ★ 추가된 Request DTO
data class MappingUpdateRequest(
    val actionId: Int,
    val gestureId: Int
)

interface GestureService {

    @GET("v1/presets")
    suspend fun getUserPresets(): Response<CommonResponse<List<PresetResponse>>>

    // 매핑(프리셋) 목록 조회
    @GET("v1/mappings/list")
    suspend fun getMappingList(): Response<CommonResponse<List<PresetItem>>>

    // 프리셋 생성 (이름 전송 -> ID 반환)
    @POST("v1/mappings/create")
    suspend fun createPreset(@Body request: CreatePresetRequest): Response<CreatePresetResponse>

    // 3.11 사용 가능한 액션(기능) 조회
    @GET("v1/mappings/meta/actions/{mappingId}")
    suspend fun getAvailableActions(
        @Path("mappingId") mappingId: Int
    ): Response<List<ActionItem>>

    // 3.10 사용 가능한 제스처 조회
    @GET("v1/mappings/active/gestures/{mappingId}")
    suspend fun getAvailableGestures(
        @Path("mappingId") mappingId: Int
    ): Response<List<GestureResponseItem>>

    // 3.2 매핑 아이템 추가
    @POST("v1/mappings/{mappingId}/add-item")
    suspend fun addMappingItem(
        @Path("mappingId") mappingId: Int,
        @Body request: AddPresetItemRequest
    ): Response<CommonResponse<Any>> // 응답 데이터(mappingItemId)를 안 쓸 거면 Any로 받아도 무방

    // 3.3 매핑셋 상세 조회
    @GET("v1/mappings/{mappingId}")
    suspend fun getMappingDetail(
        @Path("mappingId") mappingId: Int
    ): Response<CommonResponse<MappingDetailData>>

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